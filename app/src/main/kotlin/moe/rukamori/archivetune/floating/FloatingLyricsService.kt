/*
 * Noctyra Music — System-Wide Floating Lyrics Window Service
 * Ported & adapted from realidkroo/Mochy-Music `floating/PillWindow.kt` (GPL-3.0)
 */

package moe.rukamori.archivetune.floating

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.constants.FloatingLyricsStyle

private const val PRIVATE_FLAG_NO_MOVE_ANIMATION = 0x00000040

class FloatingLyricsService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var windowManager: WindowManager? = null
    private var rootFrame: DraggableOverlayFrame? = null
    private var composeView: ComposeView? = null
    private var overlayOwner: OverlayTreeOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var attached = false

    private var dockEndState by mutableStateOf(true)
    private var isDraggingState by mutableStateOf(false)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!FloatingLyricsController.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        setupOverlayWindow()
        observeFloatingSnapshot()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!FloatingLyricsController.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!attached) {
            setupOverlayWindow()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        teardownOverlayWindow()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun screenDimensionsPx(): Pair<Int, Int> {
        val dm = resources.displayMetrics
        return dm.widthPixels.coerceAtLeast(320) to dm.heightPixels.coerceAtLeast(480)
    }

    private fun createOverlayWindowContext(): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val dm = getSystemService(android.hardware.display.DisplayManager::class.java)
            val display = dm?.getDisplay(android.view.Display.DEFAULT_DISPLAY)
            if (display != null) {
                return runCatching {
                    createDisplayContext(display).createWindowContext(
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        null,
                    )
                }.getOrDefault(this)
            }
        }
        return this
    }

    private fun setupOverlayWindow() {
        if (attached) return
        val uiContext = createOverlayWindowContext()
        val wm = uiContext.getSystemService(WindowManager::class.java)
            ?: getSystemService(WindowManager::class.java)
            ?: return
        windowManager = wm

        val (screenW, screenH) = screenDimensionsPx()
        val snap = FloatingLyricsController.snapshot.value
        val defaultX = (screenW * 0.52f).roundToInt()
        val defaultY = (screenH * 0.14f).roundToInt()
        val initialX = (snap.savedPosX ?: defaultX).coerceIn(0, (screenW - 140).coerceAtLeast(0))
        val initialY = (snap.savedPosY ?: defaultY).coerceIn(36, (screenH - 120).coerceAtLeast(36))
        dockEndState = initialX > screenW / 3

        val baseFlags =
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED

        val flags = if (snap.touchLocked) {
            baseFlags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        } else {
            baseFlags
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
            title = "Noctyra Floating Lyrics"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
            }
            disableMoveAnimation()
        }
        layoutParams = params

        val owner = OverlayTreeOwner()
        owner.onCreate()
        overlayOwner = owner

        val dragContainer = DraggableOverlayFrame(
            context = uiContext,
            onDragStarted = { isDraggingState = true },
            onDraggedBy = { dx, dy ->
                val lp = layoutParams ?: return@DraggableOverlayFrame
                val (sw, sh) = screenDimensionsPx()
                val viewW = rootFrame?.width?.takeIf { it > 0 } ?: 240
                val viewH = rootFrame?.height?.takeIf { it > 0 } ?: 80
                lp.x = (lp.x + dx).roundToInt().coerceIn(0, (sw - viewW).coerceAtLeast(0))
                lp.y = (lp.y + dy).roundToInt().coerceIn(24, (sh - viewH).coerceAtLeast(24))
                runCatching { wm.updateViewLayout(rootFrame, lp) }
            },
            onDragFinished = {
                isDraggingState = false
                val lp = layoutParams ?: return@DraggableOverlayFrame
                val (sw, sh) = screenDimensionsPx()
                val viewW = rootFrame?.width?.takeIf { it > 0 } ?: 240
                val viewH = rootFrame?.height?.takeIf { it > 0 } ?: 80
                // Mochy PillDropTargets: drag down into bottom 11% dismisses the overlay cleanly
                if (lp.y + viewH >= (sh * 0.89f).roundToInt()) {
                    FloatingLyricsController.setFloatingLyricsEnabled(this@FloatingLyricsService, false)
                    return@DraggableOverlayFrame
                }
                val edgeMargin = (10 * resources.displayMetrics.density).roundToInt()
                val centerX = lp.x + viewW / 2
                val snapRight = centerX >= sw / 2
                dockEndState = snapRight
                lp.x = if (snapRight) {
                    (sw - viewW - edgeMargin).coerceAtLeast(0)
                } else {
                    edgeMargin
                }
                lp.y = lp.y.coerceIn(24, (sh - viewH).coerceAtLeast(24))
                runCatching { wm.updateViewLayout(rootFrame, lp) }
                FloatingLyricsController.saveOverlayPosition(this@FloatingLyricsService, lp.x, lp.y)
            },
        )

        dragContainer.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            val newW = right - left
            val oldW = oldRight - oldLeft
            if (newW > 0 && newW != oldW && dockEndState && !isDraggingState && attached) {
                val lp = layoutParams ?: return@addOnLayoutChangeListener
                val (sw, _) = screenDimensionsPx()
                val edgeMargin = (10 * resources.displayMetrics.density).roundToInt()
                val targetX = (sw - newW - edgeMargin).coerceAtLeast(0)
                if (lp.x != targetX) {
                    lp.x = targetX
                    dragContainer.post {
                        if (attached && rootFrame != null) {
                            runCatching { wm.updateViewLayout(rootFrame, lp) }
                        }
                    }
                }
            }
        }

        dragContainer.setViewTreeLifecycleOwner(owner)
        dragContainer.setViewTreeViewModelStoreOwner(owner)
        dragContainer.setViewTreeSavedStateRegistryOwner(owner)

        val compose = ComposeView(uiContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                FloatingLyricsOverlayContent(
                    dockEnd = dockEndState,
                    isDragging = isDraggingState,
                    onCloseRequested = {
                        FloatingLyricsController.setFloatingLyricsEnabled(this@FloatingLyricsService, false)
                    },
                )
            }
        }
        composeView = compose
        dragContainer.addView(
            compose,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        rootFrame = dragContainer

        val added = runCatching { wm.addView(dragContainer, params) }.isSuccess
        if (added) {
            attached = true
            FloatingLyricsController.markServiceOverlayMounted(true)
            owner.onResume()
        } else {
            FloatingLyricsController.markServiceOverlayMounted(false)
            owner.onDestroy()
            stopSelf()
        }
    }

    private fun observeFloatingSnapshot() {
        serviceScope.launch {
            FloatingLyricsController.snapshot.collectLatest { snap ->
                if (!snap.enabled || !FloatingLyricsController.canDrawOverlays(this@FloatingLyricsService)) {
                    stopSelf()
                    return@collectLatest
                }
                val root = rootFrame ?: return@collectLatest
                val wm = windowManager ?: return@collectLatest
                val lp = layoutParams ?: return@collectLatest

                // Show immediately whenever Floating Lyrics is enabled (including ready preview before playback!)
                val shouldShow = snap.showInApp || !snap.appInForeground
                val targetVis = if (shouldShow) View.VISIBLE else View.GONE
                if (root.visibility != targetVis) {
                    root.visibility = targetVis
                }

                // Update touch pass-through lock flag dynamically
                val currentlyUntouchable = (lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0
                if (currentlyUntouchable != snap.touchLocked) {
                    lp.flags = if (snap.touchLocked) {
                        lp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    } else {
                        lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
                    }
                    if (attached) {
                        runCatching { wm.updateViewLayout(root, lp) }
                    }
                }
            }
        }
    }

    private fun teardownOverlayWindow() {
        FloatingLyricsController.markServiceOverlayMounted(false)
        if (!attached) {
            overlayOwner?.onDestroy()
            overlayOwner = null
            return
        }
        attached = false
        runCatching { composeView?.disposeComposition() }
        overlayOwner?.onDestroy()
        overlayOwner = null
        val root = rootFrame
        val wm = windowManager
        rootFrame = null
        composeView = null
        layoutParams = null
        if (root != null && wm != null) {
            runCatching { wm.removeViewImmediate(root) }
        }
    }
}

private fun WindowManager.LayoutParams.disableMoveAnimation() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        setCanPlayMoveAnimation(false)
    } else {
        runCatching {
            val field = WindowManager.LayoutParams::class.java.getDeclaredField("privateFlags")
            field.isAccessible = true
            field.setInt(this, field.getInt(this) or PRIVATE_FLAG_NO_MOVE_ANIMATION)
        }
    }
}

/**
 * Intercepts drag gestures past touch slop so any part of the Floating Lyrics pill can be dragged
 * smoothly across the screen while taps & slider scrubs inside Compose work naturally.
 */
@SuppressLint("ClickableViewAccessibility")
private class DraggableOverlayFrame(
    context: Context,
    private val onDragStarted: () -> Unit,
    private val onDraggedBy: (dx: Float, dy: Float) -> Unit,
    private val onDragFinished: () -> Unit,
) : FrameLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat() * 1.15f
    private var downRawX = 0f
    private var downRawY = 0f
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var dragging = false

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = ev.rawX
                downRawY = ev.rawY
                lastRawX = ev.rawX
                lastRawY = ev.rawY
                dragging = false
            }
            MotionEvent.ACTION_MOVE -> {
                val dist = hypot(ev.rawX - downRawX, ev.rawY - downRawY)
                if (!dragging && dist > touchSlop) {
                    dragging = true
                    lastRawX = ev.rawX
                    lastRawY = ev.rawY
                    onDragStarted()
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastRawX = event.rawX
                lastRawY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragging) {
                    val dist = hypot(event.rawX - downRawX, event.rawY - downRawY)
                    if (dist > touchSlop) {
                        dragging = true
                        onDragStarted()
                    }
                }
                if (dragging) {
                    val dx = event.rawX - lastRawX
                    val dy = event.rawY - lastRawY
                    lastRawX = event.rawX
                    lastRawY = event.rawY
                    onDraggedBy(dx, dy)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dragging) {
                    dragging = false
                    onDragFinished()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}

private class OverlayTreeOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    fun onResume() {
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    fun onDestroy() {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
    }
}
