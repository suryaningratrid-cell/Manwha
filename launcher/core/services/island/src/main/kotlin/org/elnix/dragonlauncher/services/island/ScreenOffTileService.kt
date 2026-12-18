package org.elnix.dragonlauncher.services.island

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile: aktifkan/matikan Layar Mati Palsu. Tanpa root. */
class ScreenOffTileService : TileService() {
	override fun onStartListening() {
		refresh()
	}

	override fun onClick() {
		unlockAndRun {
			ScreenOffController.toggle(this)
			refresh()
		}
	}

	private fun refresh() {
		qsTile?.apply {
			state = if (ScreenOffController.isShowing()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
			updateTile()
		}
	}
}
