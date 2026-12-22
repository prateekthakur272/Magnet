package io.github.prateekthakur272.magnet.data.repository

import io.github.prateekthakur272.magnet.data.local.db.dao.FeedDao
import io.github.prateekthakur272.magnet.data.local.db.entity.FeedEntity
import io.github.prateekthakur272.magnet.domain.model.FeedSource
import io.github.prateekthakur272.magnet.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomFeedRepository @Inject constructor(
    private val feedDao: FeedDao,
) : FeedRepository {

    override fun observeFeeds(): Flow<List<FeedSource>> =
        feedDao.observeFeeds().map { list ->
            list.map {
                FeedSource(
                    id = it.id,
                    url = it.url,
                    title = it.title,
                    enabled = it.enabled,
                    lastCheckedEpochMs = it.lastCheckedEpochMs,
                )
            }
        }

    override suspend fun addFeed(url: String, title: String?) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        val resolvedTitle = title?.trim()?.ifBlank { null }
            ?: cleanUrl.substringAfter("://").substringBefore('/')
        feedDao.upsertFeed(
            FeedEntity(
                url = cleanUrl,
                title = resolvedTitle,
            ),
        )
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        feedDao.setEnabled(id, enabled)
    }

    override suspend fun markChecked(id: Long, checkedAtEpochMs: Long) {
        feedDao.markChecked(id, checkedAtEpochMs)
    }

    override suspend fun removeFeed(id: Long) {
        feedDao.deleteFeed(id)
    }
}
