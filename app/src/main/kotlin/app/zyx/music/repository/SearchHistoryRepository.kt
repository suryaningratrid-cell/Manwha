/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import app.zyx.music.db.MusicDatabase
import app.zyx.music.db.entities.SearchHistory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepository @Inject constructor(
    private val database: MusicDatabase,
) {
    suspend fun insertSearchHistory(query: String) = withContext(Dispatchers.IO) {
        database.query {
            insert(SearchHistory(query = query))
        }
    }
}
