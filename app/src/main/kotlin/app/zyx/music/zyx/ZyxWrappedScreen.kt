/*
 * ZYX Music Player (2026)
 * Wrapped route: wraps the story renderer with the real ViewModel data and the active theme.
 */

package app.zyx.music.zyx

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.zyx.music.zyx.wrapped.ZyxWrappedEmpty
import app.zyx.music.zyx.wrapped.ZyxWrappedLook
import app.zyx.music.zyx.wrapped.ZyxWrappedPrismStory
import app.zyx.music.zyx.wrapped.ZyxWrappedStory

@Composable
fun ZyxWrappedRoute(
    navController: NavController,
    viewModel: ZyxWrappedViewModel = hiltViewModel(),
) {
    val data by viewModel.wrapped.collectAsStateWithLifecycle()
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    if (data.totalPlays == 0L && data.topTracks.isEmpty()) {
        ZyxWrappedEmpty(accent = accent, modifier = Modifier.fillMaxSize())
        return
    }
    when (rememberZyxWrappedLook()) {
        ZyxWrappedLook.Prism -> ZyxWrappedPrismStory(
            data = data,
            accent = accent,
            secondary = secondary,
            appName = "ZYX",
            onClose = { navController.navigateUp() },
            modifier = Modifier.fillMaxSize(),
        )

        ZyxWrappedLook.Classic -> ZyxWrappedStory(
            data = data,
            accent = accent,
            secondary = secondary,
            appName = "ZYX",
            onClose = { navController.navigateUp() },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
