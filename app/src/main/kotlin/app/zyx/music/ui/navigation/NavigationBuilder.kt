/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.getValue
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import app.zyx.music.constants.SpotifySpDcKey
import app.zyx.music.constants.UseSpotifyHomeKey
import app.zyx.music.musicrecognition.MusicRecognitionRoute
import app.zyx.music.ui.screens.Screens
import app.zyx.music.ui.screens.account.AccountScreen
import app.zyx.music.ui.screens.browse.BrowseScreen
import app.zyx.music.ui.screens.charts.ChartsScreen
import app.zyx.music.ui.screens.history.HistoryScreen
import app.zyx.music.ui.screens.home.HomeScreen
import app.zyx.music.ui.screens.library.LibraryScreen
import app.zyx.music.ui.screens.library.LocalSongScreen
import app.zyx.music.ui.screens.moodandgenres.MoodAndGenresScreen
import app.zyx.music.ui.screens.musicrecognition.MusicRecognitionScreen
import app.zyx.music.ui.screens.newrelease.NewReleaseScreen
import app.zyx.music.ui.screens.news.NewsScreen
import app.zyx.music.ui.screens.news.ViewNewsScreen
import app.zyx.music.ui.screens.search.OnlineSearchResult
import app.zyx.music.ui.screens.search.OnlineSearchResultArgument
import app.zyx.music.ui.screens.search.OnlineSearchResultRoute
import app.zyx.music.ui.screens.search.SearchScreen
import app.zyx.music.ui.screens.spotifyhome.SpotifyHomeScreen
import app.zyx.music.ui.screens.stats.route.StatsScreen
import app.zyx.music.ui.screens.recap.RecapRoute
import app.zyx.music.ui.state.UpdateState
import app.zyx.music.utils.rememberPreference


@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.navigationBuilder(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
    updateState: UpdateState,
    disableAnimations: Boolean = false,
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
) {
    yumaComposable(Screens.Home.route) {
        val useSpotify by rememberPreference(UseSpotifyHomeKey, defaultValue = false)
        val spDc by rememberPreference(SpotifySpDcKey, defaultValue = "")
        if (useSpotify && spDc.isNotBlank()) {
            SpotifyHomeScreen(navController, headerScrollConnection = homeScrollConnection)
        } else {
            HomeScreen(navController, headerScrollConnection = homeScrollConnection)
        }
    }

    yumaComposable(Screens.Library.route) {
        LibraryScreen(navController, scrollBehavior = scrollBehavior)
    }
    yumaComposable(Screens.Search.route) {
        SearchScreen(
            navController = navController,
            onSearchClick = {
                navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("openSearch", true)
            },
            headerScrollConnection = searchScrollConnection,
        )
    }
    yumaComposable("local_songs") {
        LocalSongScreen(navController)
    }
    yumaComposable("history") {
        HistoryScreen(navController)
    }
    yumaComposable("stats") {
        StatsScreen(navController)
    }
    yumaComposable("zyx_wrapped") {
        app.zyx.music.zyx.ZyxWrappedRoute(navController = navController)
    }
    yumaComposable("zyx_settings") {
        app.zyx.music.zyx.ZyxSettingsScreen(navController = navController)
    }
    yumaComposable("news") {
        NewsScreen(navController)
    }
    yumaComposable(
        route = "view_news/{newsId}",
        arguments =
            listOf(
                navArgument("newsId") { type = NavType.StringType },
            ),
    ) {
        ViewNewsScreen(navController)
    }
    yumaComposable(
        route = "year_in_music?year={year}",
        arguments =
            listOf(
                navArgument("year") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
    ) { backStackEntry ->
        val selectedYear = backStackEntry.arguments?.getInt("year")?.takeIf { it > 0 }
        RecapRoute(
            navController = navController,
            initialYear = selectedYear,
        )
    }
    yumaComposable(MusicRecognitionRoute) {
        MusicRecognitionScreen(navController)
    }
    yumaComposable(Screens.MoodAndGenres.route) {
        MoodAndGenresScreen(navController)
    }
    yumaComposable("account") {
        AccountScreen(navController, scrollBehavior)
    }
    yumaComposable("new_release") {
        NewReleaseScreen(navController)
    }
    yumaComposable("charts_screen") {
        ChartsScreen(navController)
    }
    yumaComposable(
        route = "browse/{browseId}?params={params}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        BrowseScreen(
            navController,
            scrollBehavior,
            it.arguments?.getString("browseId"),
        )
    }
    yumaComposable(
        route = OnlineSearchResultRoute,
        arguments =
            listOf(
                navArgument(OnlineSearchResultArgument) {
                    type = NavType.StringType
                },
            ),
    ) {
        OnlineSearchResult(navController)
    }

    mediaNavigationRoutes(navController, scrollBehavior)
    settingsNavigationRoutes(navController, updateState)
}
