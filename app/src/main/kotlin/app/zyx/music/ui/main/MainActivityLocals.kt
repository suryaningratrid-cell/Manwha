package app.zyx.music.ui.main

import androidx.compose.runtime.staticCompositionLocalOf
import app.zyx.music.db.MusicDatabase
import app.zyx.music.download.DownloadUtil
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.utils.SyncUtils

const val ACTION_SEARCH = "app.zyx.music.action.SEARCH"
const val ACTION_LIBRARY = "app.zyx.music.action.LIBRARY"

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalPlayerConnection =
    staticCompositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }
