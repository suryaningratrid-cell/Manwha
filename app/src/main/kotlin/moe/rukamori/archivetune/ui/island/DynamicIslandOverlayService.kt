/*
 * Noctyra Music (2026)
 * System-wide WindowManager service for the Liquid Glass Dynamic Island (mode "Everywhere").
 * Ported from Noctyra 1.17.0 (BitChord Dynamic Island overlay) and re-wired onto
 * [NoctyraIslandBridge] so the island stays alive, draggable, lyric-synced, video-playing and able
 * to control playback (⏮ ⏯ ⏭) over the home screen and other apps.
 * Credits: BitChord (Kushagra Singh), 1812z/HyperIsland, sampple-korea/dynamicisland.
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.constants.NoctyraIslandMode
import moe.rukamori.archivetune.constants.NoctyraIslandModeKey
import moe.rukamori.archivetune.utils.PreferenceStore
import moe.rukamori.archivetune.utils.dataStore

private const val ISLAND_PRIVATE_FLAG_NO_MOVE_ANIMATION = 0x00000040
private const val ISLAND_POS_PREFS = "noctyra_island_overlay"
private const val ISLAND_POS_X = "x"
private const val ISLAND_POS_Y = "y"

class DynamicIslandOverlayService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var windowManager: WindowManager? = null
    private var rootFrame: IslandDraggableFrame? = null
    private var composeView: ComposeView? = null
    private var overlayOwner: IslandServiceTreeOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var attached = false
    private var isDragging = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!NoctyraIslandBridge.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        setupOverlayWindow()
        observeSource()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!NoctyraIslandBridge.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!attached) setupOverlayWindow()
        return START_NOT_STICKY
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

    private fun savedPosition(): Pair<Int, Int>? {
        val prefs = getSharedPreferences(ISLAND_POS_PREFS, MODE_PRIVATE)
        if (!prefs.contains(ISLAND_POS_X) || !prefs.contains(ISLAND_POS_Y)) return null
        return prefs.getInt(ISLAND_POS_X, 0) to prefs.getInt(ISLAND_POS_Y, 0)
    }

    private fun savePosition(x: Int, y: Int) {
        getSharedPreferences(ISLAND_POS_PREFS, MODE_PRIVATE).edit()
            .putInt(ISLAND_POS_X, x)
            .putInt(ISLAND_POS_Y, y)
            .apply()
    }

    private fun setupOverlayWindow() {
        if (attached) return
        val uiContext = createOverlayWindowContext()
        val wm = uiContext.getSystemService(WindowManager::class.java)
            ?: getSystemService(WindowManager::class.java)
            ?: return
        windowManager = wm

        val (screenW, screenH) = screenDimensionsPx()
        val density = resources.displayMetrics.density
        val estWidthPx = (300 * density).roundToInt()
        val saved = savedPosition()
        val initialX = saved?.first?.coerceIn(0, (screenW - 140).coerceAtLeast(0))
            ?: ((screenW - estWidthPx) / 2).coerceAtLeast(0)
        val initialY = saved?.second?.coerceIn(4, (screenH - 100).coerceAtLeast(4))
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
            onDragStarted = { isDragging = true },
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
                isDragging = false
                val lp = layoutParams ?: return@IslandDraggableFrame
                val (sw, sh) = screenDimensionsPx()
                val viewW = rootFrame?.width?.takeIf { it > 0 } ?: estWidthPx
                val viewH = rootFrame?.height?.takeIf { it > 0 } ?: 64
                // Drag into the bottom 9% of the screen → send the island back inside the app.
                if (lp.y + viewH >= (sh * 0.91f).roundToInt()) {
                    PreferenceStore.launchEdit(applicationContext.dataStore) {
                        this[NoctyraIslandModeKey] = NoctyraIslandMode.IN_APP.name
                    }
                    getSharedPreferences(ISLAND_POS_PREFS, MODE_PRIVATE).edit().clear().apply()
                    stopSelf()
                    return@IslandDraggableFrame
                }
                lp.x = lp.x.coerceIn(0, (sw - viewW).coerceAtLeast(0))
                lp.y = lp.y.coerceIn(4, (sh - viewH).coerceAtLeast(4))
                runCatching { wm.updateViewLayout(rootFrame, lp) }
                savePosition(lp.x, lp.y)
            },
        )

        // Keep the island centred while it morphs between collapsed / expanded widths,
        // unless the user has placed it somewhere explicitly.
        dragFrame.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            val newW = right - left
            val oldW = oldRight - oldLeft
            if (newW > 0 && newW != oldW && !isDragging && attached) {
                val lp = layoutParams ?: return@addOnLayoutChangeListener
                val (sw, _) = screenDimensionsPx()
                val targetX = if (savedPosition() == null) {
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
                val source by NoctyraIslandBridge.source.collectAsState()
                val current = source
                if (current != null) {
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        NoctyraDynamicIsland(
                            source = current,
                            isSystemOverlay = true,
                            onOpenFullPlayer = {
                                NoctyraIslandBridge.openMainApp(this@DynamicIslandOverlayService)
                                NoctyraIslandBridge.requestExpandFullPlayer()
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
            NoctyraIslandBridge.markOverlayMounted(true)
            owner.onResume()
        } else {
            NoctyraIslandBridge.markOverlayMounted(false)
            owner.onDestroy()
            stopSelf()
        }
    }

    /** Hide the window when there's nothing playing / no activity-scoped source available. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSource() {
        serviceScope.launch {
            NoctyraIslandBridge.source
                .flatMapLatest { src -> src?.metadata?.map { it != null } ?: flowOf(false) }
                .collectLatest { hasTrack ->
                    val root = rootFrame ?: return@collectLatest
                    val targetVis = if (hasTrack) View.VISIBLE else View.GONE
                    if (root.visibility != targetVis) root.visibility = targetVis
                }
        }
    }

    private fun teardownOverlayWindow() {
        NoctyraIslandBridge.markOverlayMounted(false)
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
