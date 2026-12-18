package org.elnix.dragonlauncher.services.island

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/**
 * Memantau sesi media aktif (musik/podcast) dan menerjemahkannya menjadi kartu
 * musik di island: judul, artis, progress, dan tombol kontrol.
 * MediaSessionManager.getActiveSessions butuh notification access — sudah dipenuhi
 * listener island. Tanpa root.
 */
object MediaSessionWatcher {
	const val MEDIA_ID = "media"

	private var started = false
	private val handler = Handler(Looper.getMainLooper())
	private var activeController: MediaController? = null
	private var appContext: Context? = null

	private val tickRunnable =
		object : Runnable {
			override fun run() {
				pushMediaCard()
				handler.postDelayed(this, 1000L)
			}
		}

	private val controllerCallback =
		object : MediaController.Callback() {
			override fun onPlaybackStateChanged(state: PlaybackState?) {
				pushMediaCard()
			}

			override fun onMetadataChanged(metadata: MediaMetadata?) {
				pushMediaCard()
			}

			override fun onSessionDestroyed() {
				activeController = null
				handler.removeCallbacks(tickRunnable)
				IslandController.removeCard(MEDIA_ID)
			}
		}

	private val sessionsListener =
		MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
			pickController(controllers)
		}

	fun start(context: Context) {
		val app = context.applicationContext
		appContext = app
		if (started) return
		started = true
		try {
			val msm = app.getSystemService(MediaSessionManager::class.java) ?: return
			val component = ComponentName(app, IslandNotificationListener::class.java)
			msm.addOnActiveSessionsChangedListener(sessionsListener, component)
			pickController(msm.getActiveSessions(component))
		} catch (_: SecurityException) {
			// akses notifikasi belum diberikan — coba lagi saat listener terhubung
		} catch (_: Exception) {
		}
	}

	private fun pickController(controllers: List<MediaController>?) {
		val old = activeController
		val playing =
			controllers?.firstOrNull {
				it.playbackState?.state == PlaybackState.STATE_PLAYING
			} ?: controllers?.firstOrNull()
		if (old != playing) {
			try {
				old?.unregisterCallback(controllerCallback)
			} catch (_: Exception) {
			}
			activeController = playing
			try {
				playing?.registerCallback(controllerCallback, handler)
			} catch (_: Exception) {
			}
		}
		if (playing == null) {
			handler.removeCallbacks(tickRunnable)
			IslandController.removeCard(MEDIA_ID)
		} else {
			handler.removeCallbacks(tickRunnable)
			handler.post(tickRunnable)
		}
	}

	private fun pushMediaCard() {
		val controller = activeController ?: return
		val ctx = appContext ?: return
		val metadata = controller.metadata ?: return
		val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)?.take(120) ?: return
		val artist =
			(
				metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
					?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
					?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM)
					?: ""
			).take(120)

		val state = controller.playbackState
		val playing = state?.state == PlaybackState.STATE_PLAYING

		val durationMs = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)
		var positionMs = 0L
		if (state != null) {
			positionMs = state.position
			if (playing && state.lastPositionUpdateTime > 0) {
				val speed = state.playbackSpeed
				val delta = (SystemClock.elapsedRealtime() - state.lastPositionUpdateTime) * (if (speed > 0f) speed else 1f)
				positionMs += delta.toLong()
			}
		}
		val progress =
			if (durationMs > 0) {
				((positionMs.coerceIn(0L, durationMs)) * 100 / durationMs).toInt()
			} else {
				-1
			}

		val playPauseLabel = if (playing) "⏸" else "▶"
		val card =
			IslandCard(
				id = MEDIA_ID,
				kind = IslandCardKind.MEDIA,
				appName = ctx.getString(R.string.island_card_media),
				title = title,
				subtitle = artist,
				progress = progress,
				sticky = playing,
				buttons =
					listOf(
						IslandButton("⏮") {
							try {
								activeController?.transportControls?.skipToPrevious()
							} catch (_: Exception) {
							}
						},
						IslandButton(playPauseLabel) {
							try {
								val tc = activeController?.transportControls ?: return@IslandButton
								if (playing) tc.pause() else tc.play()
							} catch (_: Exception) {
							}
							handler.postDelayed({ pushMediaCard() }, 300L)
						},
						IslandButton("⏭") {
							try {
								activeController?.transportControls?.skipToNext()
							} catch (_: Exception) {
							}
						},
					),
			)
		IslandController.upsert(card)
	}
}
