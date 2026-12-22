package io.github.prateekthakur272.magnet.service

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.magnet.domain.repository.FeedRepository
import io.github.prateekthakur272.magnet.engine.feeds.FeedFetcher
import kotlinx.coroutines.flow.first

class FeedSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private companion object {
        const val PREFS_NAME = "magnet_feed_seen"
        const val KEY_SEEN_LINKS = "seen_links"
        const val MAX_SEEN_LINKS = 500
        const val NEW_ITEMS_NOTIFICATION_ID = 2001
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface FeedSyncEntryPoint {
        fun feedRepository(): FeedRepository
        fun feedFetcher(): FeedFetcher
        fun notificationHelper(): DownloadNotificationHelper
    }

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            FeedSyncEntryPoint::class.java,
        )
        val feedRepository = entryPoint.feedRepository()
        val feedFetcher = entryPoint.feedFetcher()
        val notificationHelper = entryPoint.notificationHelper()

        val enabledFeeds = feedRepository.observeFeeds().first().filter { it.enabled }
        if (enabledFeeds.isEmpty()) return Result.success()

        val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val seen = prefs.getStringSet(KEY_SEEN_LINKS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val isFirstRun = seen.isEmpty()

        var anyFailure = false
        var newItemsCount = 0

        enabledFeeds.forEach { feed ->
            feedFetcher.fetch(feed)
                .onSuccess { items ->
                    feedRepository.markChecked(feed.id)
                    items.forEach { item ->
                        if (seen.add(item.link) && !isFirstRun) {
                            newItemsCount++
                        }
                    }
                }
                .onFailure {
                    anyFailure = true
                }
        }

        val trimmed = if (seen.size > MAX_SEEN_LINKS) {
            seen.toList().takeLast(MAX_SEEN_LINKS).toSet()
        } else {
            seen
        }
        prefs.edit().putStringSet(KEY_SEEN_LINKS, trimmed).apply()

        if (newItemsCount > 0) {
            notificationHelper.ensureChannels()
            val notification = NotificationCompat.Builder(
                applicationContext,
                DownloadNotificationHelper.CHANNEL_COMPLETED,
            )
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle("New RSS items")
                .setContentText("$newItemsCount new item(s) found in your feeds")
                .setAutoCancel(true)
                .build()
            notificationHelper.notify(NEW_ITEMS_NOTIFICATION_ID, notification)
        }

        return if (anyFailure && runAttemptCount < 2) Result.retry() else Result.success()
    }
}
