package org.elnix.dragonlauncher.services.island

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile: nyalakan/matikan Manwha Island. Tanpa root. */
class IslandTileService : TileService() {
	override fun onStartListening() {
		refresh()
	}

	override fun onClick() {
		val newState = !IslandPrefs.isEnabled(this)
		IslandPrefs.setEnabled(this, newState)
		if (newState) {
			IslandController.ensureStarted(this)
		}
		IslandController.notifyPrefsChanged()
		refresh()
	}

	private fun refresh() {
		qsTile?.apply {
			state = if (IslandPrefs.isEnabled(this@IslandTileService)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
			updateTile()
		}
	}
}
