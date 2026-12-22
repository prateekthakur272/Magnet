package io.github.prateekthakur272.magnet.data.repository

import io.github.prateekthakur272.magnet.data.local.db.dao.BrowserDao
import io.github.prateekthakur272.magnet.data.local.db.entity.BookmarkEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.BrowserHistoryEntity
import io.github.prateekthakur272.magnet.domain.model.Bookmark
import io.github.prateekthakur272.magnet.domain.model.HistoryEntry
import io.github.prateekthakur272.magnet.domain.repository.BrowserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBrowserRepository @Inject constructor(
    private val browserDao: BrowserDao,
) : BrowserRepository {

    override fun observeHistory(limit: Int): Flow<List<HistoryEntry>> =
        browserDao.observeHistory(limit).map { list ->
            list.map {
                HistoryEntry(
                    id = it.id,
                    url = it.url,
                    title = it.title,
                    visitedAtEpochMs = it.visitedAtEpochMs,
                )
            }
        }

    override suspend fun recordHistory(url: String, title: String) {
        if (url.isBlank() || url == "about:blank") return
        browserDao.insertHistory(
            BrowserHistoryEntity(
                url = url,
                title = title.ifBlank { url },
            ),
        )
    }

    override suspend fun clearHistory() {
        browserDao.clearHistory()
    }

    override fun observeBookmarks(): Flow<List<Bookmark>> =
        browserDao.observeBookmarks().map { list ->
            list.map {
                Bookmark(
                    id = it.id,
                    url = it.url,
                    title = it.title,
                    createdAtEpochMs = it.createdAtEpochMs,
                )
            }
        }

    override suspend fun addBookmark(url: String, title: String) {
        if (url.isBlank()) return
        browserDao.upsertBookmark(
            BookmarkEntity(
                url = url,
                title = title.ifBlank { url },
            ),
        )
    }

    override suspend fun removeBookmark(id: Long) {
        browserDao.deleteBookmark(id)
    }
}
