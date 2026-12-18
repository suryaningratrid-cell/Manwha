package org.elnix.dragonlauncher.services.island

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager

internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

/**
 * Mengelola dua jendela overlay: pill (compact) dan kartu (expanded).
 * Keduanya TYPE_APPLICATION_OVERLAY — tidak butuh root.
 */
class IslandOverlayManager(private val appContext: Context) {
	private val wm = appContext.getSystemService(WindowManager::class.java)

	val pillView =
		PillView(appContext).apply {
			onTap = { IslandController.toggleExpanded() }
			onLongPress = { openSettings() }
		}

	val cardView =
		CardView(appContext).apply {
			onCollapse = { IslandController.collapse() }
		}

	private var pillShowing = false
	private var cardShowing = false
	private var cardGeneration = 0

	fun showPill(card: IslandCard?) {
		pillView.bind(card)
		if (!pillShowing) {
			try {
				wm.addView(pillView, windowParams(pillY()))
				pillShowing = true
			} catch (_: Exception) {
				// izin overlay dicabut — biarkan diam; settings menampilkan status izin
			}
		} else {
			try {
				wm.updateViewLayout(pillView, windowParams(pillY()))
			} catch (_: Exception) {
			}
		}
	}

	fun hidePill() {
		if (!pillShowing) return
		try {
			wm.removeView(pillView)
		} catch (_: Exception) {
		}
		pillShowing = false
	}

	fun showCard(card: IslandCard) {
		cardGeneration++
		// batalkan animasi keluar yang sedang berjalan agar kartu tidak terhapus
		cardView.animate().setListener(null)
		cardView.animate().cancel()
		cardView.alpha = 1f
		cardView.scaleX = 1f
		cardView.scaleY = 1f
		cardView.bind(card)
		if (!cardShowing) {
			try {
				wm.addView(cardView, windowParams(cardY()))
				cardShowing = true
				cardView.animateIn()
			} catch (_: Exception) {
			}
		} else {
			try {
				wm.updateViewLayout(cardView, windowParams(cardY()))
			} catch (_: Exception) {
			}
		}
	}

	fun hideCard() {
		if (!cardShowing) return
		val generation = ++cardGeneration
		cardView.animateOut {
			if (cardShowing && cardGeneration == generation) {
				try {
					wm.removeView(cardView)
				} catch (_: Exception) {
				}
				cardShowing = false
			}
		}
	}

	fun hideAll() {
		hideCard()
		hidePill()
	}

	fun refreshPositions() {
		if (pillShowing) {
			try {
				wm.updateViewLayout(pillView, windowParams(pillY()))
			} catch (_: Exception) {
			}
		}
		if (cardShowing) {
			try {
				wm.updateViewLayout(cardView, windowParams(cardY()))
			} catch (_: Exception) {
			}
		}
	}

	private fun pillY(): Int = appContext.dp(IslandPrefs.yOffsetDp(appContext))

	private fun cardY(): Int = pillY() + appContext.dp(PILL_HEIGHT_DP) + appContext.dp(4)

	private fun windowParams(y: Int): WindowManager.LayoutParams {
		val params =
			WindowManager.LayoutParams(
				WindowManager.LayoutParams.WRAP_CONTENT,
				WindowManager.LayoutParams.WRAP_CONTENT,
				WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
				WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
					WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
					WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
					WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
				PixelFormat.TRANSLUCENT,
			)
		params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
		params.y = y
		params.title = "ManwhaIsland"
		return params
	}

	private fun openSettings() {
		try {
			appContext.startActivity(
				Intent(appContext, IslandSettingsActivity::class.java).apply {
					addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				},
			)
		} catch (_: Exception) {
		}
	}

	companion object {
		const val PILL_HEIGHT_DP = 30
	}
}
