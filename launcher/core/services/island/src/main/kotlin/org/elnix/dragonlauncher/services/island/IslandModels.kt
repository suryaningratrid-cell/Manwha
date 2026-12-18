package org.elnix.dragonlauncher.services.island

import android.os.SystemClock

enum class IslandCardKind {
	NOTIFICATION,
	MEDIA,
	CHARGING,
	TEST,
}

data class IslandButton(
	val label: String,
	val action: () -> Unit,
)

/**
 * Satu kartu yang tampil di island. Kartu dengan id sama akan diganti (upsert),
 * sehingga update musik/notifikasi tidak menumpuk.
 */
data class IslandCard(
	val id: String,
	val kind: IslandCardKind,
	val appName: String,
	val title: String,
	val subtitle: String = "",
	/** Progres 0..100, atau -1 jika tidak ada. */
	val progress: Int = -1,
	val buttons: List<IslandButton> = emptyList(),
	/** Kartu sticky (mis. musik yang sedang diputar) tidak auto-collapse. */
	val sticky: Boolean = false,
	val createdAt: Long = SystemClock.elapsedRealtime(),
)
