package io.github.prateekthakur272.magnet.domain.repository

import io.github.prateekthakur272.magnet.domain.model.FeedSource
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun observeFeeds(): Flow<List<FeedSource>>
    suspend fun addFeed(url: String, title: String?)
    suspend fun setEnabled(id: Long, enabled: Boolean)
    suspend fun markChecked(id: Long, checkedAtEpochMs: Long = System.currentTimeMillis())
    suspend fun removeFeed(id: Long)
}
