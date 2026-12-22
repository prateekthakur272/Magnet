package io.github.prateekthakur272.magnet.domain.repository

import io.github.prateekthakur272.magnet.domain.model.Bookmark
import io.github.prateekthakur272.magnet.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface BrowserRepository {
    fun observeHistory(limit: Int = 200): Flow<List<HistoryEntry>>
    suspend fun recordHistory(url: String, title: String)
    suspend fun clearHistory()

    fun observeBookmarks(): Flow<List<Bookmark>>
    suspend fun addBookmark(url: String, title: String)
    suspend fun removeBookmark(id: Long)
}
