package org.elnix.dragonlauncher.services.island

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * State machine Manwha Island: antrean kartu, expand/collapse, visibilitas.
 * Semua interaksi UI terjadi di main thread.
 */
object IslandController {
	const val CHARGING_ID = "charging"

	private val mainHandler = Handler(Looper.getMainLooper())
	private val cards = ArrayDeque<IslandCard>()
	private var overlay: IslandOverlayManager? = null
	private var appContext: Context? = null
	private var started = false
	private var batteryReceiverRegistered = false

	@Volatile
	private var expanded = false

	private val collapseRunnable = Runnable { collapse() }

	fun ensureStarted(context: Context) {
		val app = context.applicationContext
		if (Looper.myLooper() != Looper.getMainLooper()) {
			mainHandler.post { ensureStarted(app) }
			return
		}
		appContext = app
		if (!started) {
			started = true
			overlay = IslandOverlayManager(app)
			registerBatteryReceiver(app)
		}
		refreshVisibility()
	}

	fun current(): IslandCard? = cards.firstOrNull()

	fun isExpanded(): Boolean = expanded

	fun upsert(card: IslandCard) {
		mainHandler.post {
			ensureStartedInternal()
			val existing = cards.indexOfFirst { it.id == card.id }
			if (existing >= 0) {
				cards.removeAt(existing)
			}
			cards.addFirst(card)
			while (cards.size > 5) {
				cards.removeLast()
			}
			if (existing < 0 && card.kind != IslandCardKind.MEDIA) {
				vibrate()
			}
			refreshVisibility()
			scheduleAutoCollapse(card)
		}
	}

	fun removeCard(id: String) {
		mainHandler.post {
			val removed = cards.removeAll { it.id == id }
			if (removed) {
				if (cards.isEmpty()) {
					collapse()
				}
				refreshVisibility()
			}
		}
	}

	fun toggleExpanded() {
		if (expanded) collapse() else expand()
	}

	fun expand() {
		mainHandler.post {
			ensureStartedInternal()
			val card = current() ?: return@post
			expanded = true
			mainHandler.removeCallbacks(collapseRunnable)
			overlay?.showCard(card)
		}
	}

	fun collapse() {
		mainHandler.post {
			expanded = false
			mainHandler.removeCallbacks(collapseRunnable)
			overlay?.hideCard()
			refreshVisibility()
		}
	}

	/** Dipanggil saat preferensi berubah (settings activity / tile). */
	fun notifyPrefsChanged() {
		mainHandler.post {
			ensureStartedInternal()
			if (!IslandPrefs.isEnabled(appContext ?: return@post)) {
				expanded = false
				overlay?.hideAll()
			} else {
				refreshVisibility()
			}
			overlay?.refreshPositions()
		}
	}

	private fun ensureStartedInternal() {
		appContext?.let { ensureStarted(it) }
	}

	private fun refreshVisibility() {
		val ctx = appContext ?: return
		if (!IslandPrefs.isEnabled(ctx)) {
			overlay?.hideAll()
			return
		}
		val card = current()
		val showPill = card != null || IslandPrefs.showIdlePill(ctx)
		if (showPill) {
			overlay?.showPill(card)
		} else {
			overlay?.hidePill()
		}
		if (expanded && card != null) {
			overlay?.showCard(card)
		} else if (expanded && card == null) {
			expanded = false
			overlay?.hideCard()
		}
	}

	private fun scheduleAutoCollapse(card: IslandCard) {
		mainHandler.removeCallbacks(collapseRunnable)
		if (card.sticky) return
		val sec = appContext?.let { IslandPrefs.autoCollapseSec(it) } ?: 4
		if (sec > 0) {
			mainHandler.postDelayed(collapseRunnable, sec * 1000L)
		}
	}

	private fun vibrate() {
		val ctx = appContext ?: return
		try {
			val vibrator = ctx.getSystemService(Vibrator::class.java) ?: return
			if (vibrator.hasVibrator()) {
				vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
			}
		} catch (_: Exception) {
			// getaran tidak wajib
		}
	}

	private fun registerBatteryReceiver(context: Context) {
		if (batteryReceiverRegistered) return
		batteryReceiverRegistered = true
		val filter = IntentFilter().apply {
			addAction(Intent.ACTION_POWER_CONNECTED)
			addAction(Intent.ACTION_POWER_DISCONNECTED)
		}
		context.registerReceiver(object : BroadcastReceiver() {
			override fun onReceive(ctx: Context, intent: Intent) {
				when (intent.action) {
					Intent.ACTION_POWER_CONNECTED -> {
						val pct = batteryPercent(ctx)
						upsert(
							IslandCard(
								id = CHARGING_ID,
								kind = IslandCardKind.CHARGING,
								appName = "System",
								title = ctx.getString(R.string.island_card_charging),
								subtitle = if (pct >= 0) "$pct%" else "",
								progress = pct,
							),
						)
					}
					Intent.ACTION_POWER_DISCONNECTED -> removeCard(CHARGING_ID)
				}
			}
		}, filter)
	}

	fun batteryPercent(context: Context): Int =
		try {
			val sticky =
				context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
			val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
			val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
			if (level >= 0 && scale > 0) (level * 100f / scale).toInt() else -1
		} catch (_: Exception) {
			-1
		}
}
