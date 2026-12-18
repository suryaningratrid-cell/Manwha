package org.elnix.dragonlauncher.services.island

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.lang.ref.WeakReference

/**
 * NotificationListener kedua dalam APK yang sama (selain NotificationService bawaan
 * launcher). Satu toggle "notification access" di Android mengaktifkan keduanya.
 * Tidak butuh root.
 */
class IslandNotificationListener : NotificationListenerService() {

	override fun onListenerConnected() {
		super.onListenerConnected()
		instance = WeakReference(this)
		MediaSessionWatcher.start(this)

		// kartu untuk notifikasi yang sudah ada
		try {
			activeNotifications?.forEach { handlePosted(it, vibrate = false) }
		} catch (_: SecurityException) {
		}
	}

	override fun onNotificationPosted(sbn: StatusBarNotification) {
		super.onNotificationPosted(sbn)
		handlePosted(sbn, vibrate = true)
	}

	override fun onNotificationRemoved(sbn: StatusBarNotification) {
		super.onNotificationRemoved(sbn)
		synchronized(activeSbns) {
			activeSbns.remove(sbn.key)
		}
		IslandController.removeCard(cardId(sbn.key))
	}

	private fun handlePosted(sbn: StatusBarNotification, vibrate: Boolean) {
		if (sbn.packageName == packageName) return
		if (sbn.isGroup && (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

		val isOngoing =
			(sbn.notification.flags and (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_FOREGROUND_SERVICE)) != 0
		val ctx = this
		if (IslandPrefs.ongoingOnly(ctx) && !isOngoing) return
		if (IslandPrefs.blockedPackages(ctx).contains(sbn.packageName)) return

		val extras = sbn.notification.extras
		val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.take(120) ?: return
		val text =
			(
				extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
					?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
					?: ""
			).take(240)

		val appName =
			try {
				val info = packageManager.getApplicationInfo(sbn.packageName, 0)
				packageManager.getApplicationLabel(info).toString()
			} catch (_: Exception) {
				sbn.packageName
			}

		synchronized(activeSbns) {
			activeSbns[sbn.key] = sbn
		}

		val contentIntent: PendingIntent? = sbn.notification.contentIntent
		val card =
			IslandCard(
				id = cardId(sbn.key),
				kind = IslandCardKind.NOTIFICATION,
				appName = appName,
				title = title,
				subtitle = text,
				buttons =
					buildList {
						if (contentIntent != null) {
							add(
								IslandButton(getString(R.string.island_card_open)) {
									try {
										contentIntent.send()
									} catch (_: Exception) {
									}
									IslandController.collapse()
								},
							)
						}
						add(
							IslandButton(getString(R.string.island_card_dismiss)) {
								cancelCard(sbn.key)
								IslandController.collapse()
							},
						)
					},
			)

		IslandController.ensureStarted(this)
		IslandController.upsert(card)
	}

	private fun cancelCard(key: String) {
		val sbn =
			synchronized(activeSbns) {
				activeSbns.remove(key)
			} ?: return
		try {
			cancelNotification(sbn.key)
		} catch (_: Exception) {
		}
		IslandController.removeCard(cardId(key))
	}

	companion object {
		private var instance: WeakReference<IslandNotificationListener>? = null

		private val activeSbns = HashMap<String, StatusBarNotification>()

		private fun cardId(key: String): String = "n:$key"

		fun getInstance(): IslandNotificationListener? = instance?.get()
	}
}
