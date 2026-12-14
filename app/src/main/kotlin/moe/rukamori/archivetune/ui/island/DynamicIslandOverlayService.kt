/*
 * Noctyra Music (2026)
 * Dedicated System-Wide WindowManager Service for Liquid Glass Dynamic Island (`SYSTEM_WIDE`).
 * Runs independently of `MainActivity` so the Dynamic Island stays 100% alive, draggable anywhere,
 * lyric-synced, and able to switch tracks (`⏮`, `⏯`, `⏭`) over Home Screen, WhatsApp, Games, etc.
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.island

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.IBinder
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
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
import moe.rukamori.archivetune.constants.BitChordDynamicIslandKaraokeKey
import moe.rukamori.archivetune.constants.BitChordDynamicIslandMode
import moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle
import moe.rukamori.archivetune.constants.BitChordDynamicIslandStyleKey
import moe.rukamori.archivetune.constants.BitChordDynamicIslandVinylSpinKey
import moe.rukamori.archivetune.constants.DynamicIslandCustomHueKey
import moe.rukamori.archivetune.constants.DynamicIslandGlassTint
import moe.rukamori.archivetune.constants.DynamicIslandGlassTintKey
import moe.rukamori.archivetune.floating.FloatingLyricsController
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private const val ISLAND_PRIVATE_FLAG_NO_MOVE_ANIMATION = 0x00000040

class DynamicIslandOverlayService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var windowManager: WindowManager? = null
    private var rootFrame: IslandDraggableFrame? = null
    private var composeView: ComposeView? = null
    private var overlayOwner: IslandServiceTreeOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var attached = false
    private var isDraggingState by mutableStateOf(false)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!FloatingLyricsController.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        setupOverlayWindow()
        observeSnapshot()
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

    private fun defaultTopY(): Int = (8f * resources.displayMetrics.density).roundToInt()

    private fun createOverlayWindowContext(): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val dm = getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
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

    private fun snapToTopCenter() {
        val lp = layoutParams ?: return
        val wm = windowManager ?: return
        val root = rootFrame ?: return
        val (sw, _) = screenDimensionsPx()
        val viewW = root.width.takeIf { it > 0 } ?: (280 * resources.displayMetrics.density).roundToInt()
        lp.x = ((sw - viewW) / 2).coerceAtLeast(0)
        lp.y = defaultTopY()
        if (attached) {
            runCatching { wm.updateViewLayout(root, lp) }
        }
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
        val estWidthPx = (280 * resources.displayMetrics.density).roundToInt()
        val initialX = snap.islandSavedPosX?.coerceIn(0, (screenW - 140).coerceAtLeast(0))
            ?: ((screenW - estWidthPx) / 2).coerceAtLeast(0)
        val initialY = snap.islandSavedPosY?.coerceIn(4, (screenH - 100).coerceAtLeast(4))
            ?: defaultTopY()

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val flags =
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            flags,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
            title = "Noctyra Liquid Glass Island"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
            }
            disableMoveAnimation()
        }
        layoutParams = params

        val owner = IslandServiceTreeOwner().apply { onCreate() }
        overlayOwner = owner

        val dragFrame = IslandDraggableFrame(
            context = uiContext,
            onDragStarted = { isDraggingState = true },
            onDraggedBy = { dx, dy ->
                val lp = layoutParams ?: return@IslandDraggableFrame
                val (sw, sh) = screenDimensionsPx()
                val viewW = rootFrame?.width?.takeIf { it > 0 } ?: estWidthPx
                val viewH = rootFrame?.height?.takeIf { it > 0 } ?: 64
                lp.x = (lp.x + dx).roundToInt().coerceIn(0, (sw - viewW).coerceAtLeast(0))
                lp.y = (lp.y + dy).roundToInt().coerceIn(4, (sh - viewH).coerceAtLeast(4))
                runCatching { wm.updateViewLayout(rootFrame, lp) }
            },
            onDragFinished = {
                isDraggingState = false
                val lp = layoutParams ?: return@IslandDraggableFrame
                val (sw, sh) = screenDimensionsPx()
                val viewW = rootFrame?.width?.takeIf { it > 0 } ?: estWidthPx
                val viewH = rootFrame?.height?.takeIf { it > 0 } ?: 64
                // Drag down to bottom 9% dismisses Dynamic Island cleanly
                if (lp.y + viewH >= (sh * 0.91f).roundToInt()) {
                    FloatingLyricsController.setDynamicIslandMode(
                        this@DynamicIslandOverlayService,
                        BitChordDynamicIslandMode.OFF,
                    )
                    return@IslandDraggableFrame
                }
                lp.x = lp.x.coerceIn(0, (sw - viewW).coerceAtLeast(0))
                lp.y = lp.y.coerceIn(4, (sh - viewH).coerceAtLeast(4))
                runCatching { wm.updateViewLayout(rootFrame, lp) }
                FloatingLyricsController.saveIslandOverlayPosition(
                    this@DynamicIslandOverlayService,
                    lp.x,
                    lp.y,
                )
            },
        )

        dragFrame.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            val newW = right - left
            val oldW = oldRight - oldLeft
            if (newW > 0 && newW != oldW && !isDraggingState && attached) {
                val lp = layoutParams ?: return@addOnLayoutChangeListener
                val (sw, _) = screenDimensionsPx()
                val savedX = FloatingLyricsController.snapshot.value.islandSavedPosX
                val targetX = if (savedX == null) {
                    ((sw - newW) / 2).coerceAtLeast(0)
                } else {
                    lp.x.coerceIn(0, (sw - newW).coerceAtLeast(0))
                }
                if (lp.x != targetX) {
                    lp.x = targetX
                    dragFrame.post {
                        if (attached && rootFrame != null) {
                            runCatching { wm.updateViewLayout(rootFrame, lp) }
                        }
                    }
                }
            }
        }

        dragFrame.setViewTreeLifecycleOwner(owner)
        dragFrame.setViewTreeViewModelStoreOwner(owner)
        dragFrame.setViewTreeSavedStateRegistryOwner(owner)

        val compose = ComposeView(uiContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                val liveSnap by FloatingLyricsController.snapshot.collectAsState()
                val (style, onStyle) = rememberEnumPreference(
                    BitChordDynamicIslandStyleKey,
                    defaultValue = BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS,
                )
                val (tint, onTint) = rememberEnumPreference(
                    DynamicIslandGlassTintKey,
                    defaultValue = DynamicIslandGlassTint.ICE_CYAN,
                )
                val (hue, onHue) = rememberPreference(
                    DynamicIslandCustomHueKey,
                    defaultValue = 195f,
                )
                val (karaoke) = rememberPreference(BitChordDynamicIslandKaraokeKey, defaultValue = true)
                val (spin) = rememberPreference(BitChordDynamicIslandVinylSpinKey, defaultValue = true)

                if (liveSnap.hasTrack && liveSnap.islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE) {
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        BitChordDynamicIslandCapsule(
                            snapshot = liveSnap,
                            islandMode = liveSnap.islandMode,
                            onIslandModeChange = { nextMode ->
                                FloatingLyricsController.setDynamicIslandMode(
                                    this@DynamicIslandOverlayService,
                                    nextMode,
                                )
                            },
                            islandStyle = style,
                            onIslandStyleChange = onStyle,
                            glassTint = tint,
                            onGlassTintChange = onTint,
                            customHue = hue,
                            onCustomHueChange = onHue,
                            karaokeSweep = karaoke,
                            vinylSpin = spin,
                            compactWhenPlayerOpen = false,
                            isSystemOverlayWindow = true,
                            onResetOverlayPosition = {
                                FloatingLyricsController.resetIslandOverlayPosition(this@DynamicIslandOverlayService)
                                snapToTopCenter()
                            },
                            onOpenFullPlayer = {
                                FloatingLyricsController.openMainApp(this@DynamicIslandOverlayService)
                                BitChordIslandEvents.requestExpandFullPlayer()
                            },
                        )
                    }
                }
            }
        }

        composeView = compose
        dragFrame.addView(
            compose,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        rootFrame = dragFrame

        val added = runCatching { wm.addView(dragFrame, params) }.isSuccess
        if (added) {
            attached = true
            FloatingLyricsController.markIslandOverlayMounted(true)
            owner.onResume()
        } else {
            FloatingLyricsController.markIslandOverlayMounted(false)
            owner.onDestroy()
            stopSelf()
        }
    }

    private fun observeSnapshot() {
        serviceScope.launch {
            FloatingLyricsController.snapshot.collectLatest { snap ->
                val shouldStayRunning = snap.islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE &&
                    FloatingLyricsController.canDrawOverlays(this@DynamicIslandOverlayService)
                if (!shouldStayRunning) {
                    stopSelf()
                    return@collectLatest
                }
                val root = rootFrame ?: return@collectLatest
                val targetVis = if (snap.hasTrack) View.VISIBLE else View.GONE
                if (root.visibility != targetVis) {
                    root.visibility = targetVis
                }
            }
        }
    }

    private fun teardownOverlayWindow() {
        FloatingLyricsController.markIslandOverlayMounted(false)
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
            field.setInt(this, field.getInt(this) or ISLAND_PRIVATE_FLAG_NO_MOVE_ANIMATION)
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
private class IslandDraggableFrame(
    context: Context,
    private val onDragStarted: () -> Unit,
    private val onDraggedBy: (dx: Float, dy: Float) -> Unit,
    private val onDragFinished: () -> Unit,
) : FrameLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat() * 1.4f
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

private class IslandServiceTreeOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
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
