package io.github.prateekthakur272.magnet.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.MainActivity
import io.github.prateekthakur272.magnet.R
import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.engine.util.FormatUtils
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadNotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    companion object {
        const val CHANNEL_PROGRESS = "magnet_downloads_progress"
        const val CHANNEL_COMPLETED = "magnet_downloads_completed"
        const val PROGRESS_NOTIFICATION_ID = 1001
        const val ACTION_PAUSE_ALL = "io.github.prateekthakur272.magnet.ACTION_PAUSE_ALL"
        const val ACTION_RESUME_ALL = "io.github.prateekthakur272.magnet.ACTION_RESUME_ALL"
        const val ACTION_STOP = "io.github.prateekthakur272.magnet.ACTION_STOP"
        const val EXTRA_OPEN_DOWNLOAD_ID = "io.github.prateekthakur272.magnet.EXTRA_OPEN_DOWNLOAD_ID"

        private const val ACCENT_ACTIVE = 0xFF22C55E.toInt()
        private const val ACCENT_PAUSED = 0xFFF59E0B.toInt()
        private const val MAX_EXPANDED_ROWS = 4
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val progressChannel = NotificationChannel(
                CHANNEL_PROGRESS,
                "Active Downloads",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Ongoing download progress"
                setShowBadge(false)
            }
            val completedChannel = NotificationChannel(
                CHANNEL_COMPLETED,
                "Completed Downloads",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Notifications when downloads finish"
            }
            notificationManager.createNotificationChannels(listOf(progressChannel, completedChannel))
        }
    }

    fun buildSummaryNotification(downloads: List<DownloadItem>): Notification {
        ensureChannels()

        val active = downloads.filter {
            it.status == DownloadStatus.DOWNLOADING ||
                it.status == DownloadStatus.RESOLVING ||
                it.status == DownloadStatus.QUEUED
        }
        val paused = downloads.filter { it.status == DownloadStatus.PAUSED }
        val totalSpeed = active.sumOf { it.speedBytesPerSec }

        val badgeText = when {
            active.size == 1 -> active.first().kind.name
            active.size > 1 -> "${active.size} ACTIVE"
            paused.isNotEmpty() -> "PAUSED"
            else -> "MAGNET"
        }

        val title = when {
            active.size == 1 -> active.first().title
            active.size > 1 -> buildString {
                append("${active.size} on the way")
                if (totalSpeed > 0L) append(" · ${FormatUtils.formatSpeed(totalSpeed)}")
            }
            paused.isNotEmpty() -> "${paused.size} paused"
            else -> "Magnet"
        }

        val metaText = when {
            active.size == 1 -> formatSingleMeta(active.first())
            active.size > 1 -> {
                val knownTotal = active.mapNotNull { it.totalBytes }.sum()
                val done = active.sumOf { it.bytesDownloaded }
                val remaining = if (knownTotal > 0L) (knownTotal - done).coerceAtLeast(0L) else 0L
                val eta = FormatUtils.formatEta(remaining, totalSpeed)?.let { " · $it left" }.orEmpty()
                "${FormatUtils.formatBytes(done)}${if (knownTotal > 0L) " / ${FormatUtils.formatBytes(knownTotal)}" else ""}$eta"
            }
            paused.isNotEmpty() -> paused.first().pauseReason?.name?.lowercase()?.replace('_', ' ')
                ?.let { "held: $it" } ?: "paused"
            else -> "ready"
        }

        val progressPercent: Int? = when {
            active.size == 1 -> active.first().progress?.let { (it * 100).toInt().coerceIn(0, 100) }
            active.size > 1 -> {
                val knownTotal = active.mapNotNull { it.totalBytes }.sum()
                val done = active.sumOf { it.bytesDownloaded }
                if (knownTotal > 0L) ((done * 100) / knownTotal).toInt().coerceIn(0, 100) else null
            }
            paused.size == 1 -> paused.first().progress?.let { (it * 100).toInt().coerceIn(0, 100) }
            else -> null
        }

        val percentLabel = when {
            progressPercent != null -> "$progressPercent%"
            active.isNotEmpty() -> "..."
            else -> ""
        }

        val expandedLines = if (active.size > 1) {
            buildString {
                active.take(MAX_EXPANDED_ROWS).forEachIndexed { index, item ->
                    if (index > 0) append('\n')
                    val pct = item.progress?.let { "${(it * 100).toInt()}%" }
                        ?: item.status.name.lowercase()
                    val spd = if (item.speedBytesPerSec > 0L) " · ${FormatUtils.formatSpeed(item.speedBytesPerSec)}" else ""
                    append("▸ ${item.title} — $pct$spd")
                }
                val overflow = active.size - MAX_EXPANDED_ROWS
                if (overflow > 0) {
                    append("\n+$overflow more")
                }
            }
        } else {
            null
        }

        val collapsedView = buildRemoteView(
            layoutRes = R.layout.notification_download_collapsed,
            badge = badgeText,
            title = title,
            percent = percentLabel,
            meta = metaText,
            progressPercent = progressPercent,
            indeterminate = active.isNotEmpty() && progressPercent == null,
            showProgress = active.isNotEmpty() || paused.isNotEmpty(),
            extraLines = null,
        )

        val expandedView = buildRemoteView(
            layoutRes = R.layout.notification_download_expanded,
            badge = badgeText,
            title = title,
            percent = percentLabel,
            meta = metaText,
            progressPercent = progressPercent,
            indeterminate = active.isNotEmpty() && progressPercent == null,
            showProgress = active.isNotEmpty() || paused.isNotEmpty(),
            extraLines = expandedLines,
        ).apply {
            setViewVisibility(R.id.notif_actions_row, View.VISIBLE)
            when {
                active.isNotEmpty() -> {
                    setTextViewText(R.id.notif_btn_primary, "PAUSE ALL")
                    setInt(R.id.notif_btn_primary, "setBackgroundResource", R.drawable.bg_notif_btn_amber)
                    setOnClickPendingIntent(R.id.notif_btn_primary, servicePendingIntent(ACTION_PAUSE_ALL, 1))
                    setViewVisibility(R.id.notif_btn_primary, View.VISIBLE)
                }
                paused.isNotEmpty() -> {
                    setTextViewText(R.id.notif_btn_primary, "RESUME ALL")
                    setInt(R.id.notif_btn_primary, "setBackgroundResource", R.drawable.bg_notif_btn_green)
                    setOnClickPendingIntent(R.id.notif_btn_primary, servicePendingIntent(ACTION_RESUME_ALL, 2))
                    setViewVisibility(R.id.notif_btn_primary, View.VISIBLE)
                }
                else -> {
                    setViewVisibility(R.id.notif_btn_primary, View.GONE)
                }
            }
            setViewVisibility(R.id.notif_btn_stop, View.VISIBLE)
            setOnClickPendingIntent(R.id.notif_btn_stop, servicePendingIntent(ACTION_STOP, 3))
        }

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (active.size == 1) {
                    putExtra(EXTRA_OPEN_DOWNLOAD_ID, active.first().id)
                }
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val accentColor = if (active.isNotEmpty()) ACCENT_ACTIVE else ACCENT_PAUSED

        val publicVersion = NotificationCompat.Builder(context, CHANNEL_PROGRESS)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Magnet")
            .setContentText(
                when {
                    active.isNotEmpty() -> "${active.size} download(s) in progress"
                    paused.isNotEmpty() -> "${paused.size} download(s) paused"
                    else -> "Idle"
                },
            )
            .setColor(accentColor)
            .build()

        val builder = NotificationCompat.Builder(context, CHANNEL_PROGRESS)
            .setSmallIcon(
                if (active.isNotEmpty()) android.R.drawable.stat_sys_download else android.R.drawable.ic_media_pause,
            )
            .setColor(accentColor)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setContentIntent(openIntent)
            .setOngoing(active.isNotEmpty())
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)

        return builder.build()
    }

    fun notify(id: Int, notification: Notification) {
        runCatching { notificationManager.notify(id, notification) }
    }

    fun notifyCompleted(item: DownloadItem) {
        ensureChannels()
        val sizeText = (item.totalBytes ?: item.bytesDownloaded).takeIf { it > 0L }
            ?.let { FormatUtils.formatBytes(it) } ?: "saved"

        val collapsedView = buildRemoteView(
            layoutRes = R.layout.notification_download_collapsed,
            badge = "SAVED",
            title = item.title,
            percent = "100%",
            meta = "${item.kind.name} · $sizeText",
            progressPercent = 100,
            indeterminate = false,
            showProgress = true,
            extraLines = null,
        )

        val openIntent = PendingIntent.getActivity(
            context,
            item.id.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_DOWNLOAD_ID, item.id)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val expandedCompletedView = buildRemoteView(
            layoutRes = R.layout.notification_download_expanded,
            badge = "SAVED",
            title = item.title,
            percent = "100%",
            meta = "${item.kind.name} · $sizeText",
            progressPercent = 100,
            indeterminate = false,
            showProgress = true,
            extraLines = null,
        ).apply {
            setViewVisibility(R.id.notif_actions_row, View.VISIBLE)
            setTextViewText(R.id.notif_btn_primary, "OPEN →")
            setInt(R.id.notif_btn_primary, "setBackgroundResource", R.drawable.bg_notif_btn_green)
            setOnClickPendingIntent(R.id.notif_btn_primary, openIntent)
            setViewVisibility(R.id.notif_btn_stop, View.GONE)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_COMPLETED)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setColor(ACCENT_ACTIVE)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedCompletedView)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(
                NotificationCompat.Builder(context, CHANNEL_COMPLETED)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("Magnet")
                    .setContentText("Download complete")
                    .setColor(ACCENT_ACTIVE)
                    .build(),
            )
            .build()
        notify(item.id.hashCode(), notification)
    }

    private fun buildRemoteView(
        layoutRes: Int,
        badge: String,
        title: String,
        percent: String,
        meta: String,
        progressPercent: Int?,
        indeterminate: Boolean,
        showProgress: Boolean,
        extraLines: String?,
    ): RemoteViews = RemoteViews(context.packageName, layoutRes).apply {
        setTextViewText(R.id.notif_badge, badge)
        setTextViewText(R.id.notif_title, title)
        setTextViewText(R.id.notif_percent, percent)
        setTextViewText(R.id.notif_meta, meta)

        if (showProgress) {
            setViewVisibility(R.id.notif_progress, View.VISIBLE)
            setProgressBar(R.id.notif_progress, 100, progressPercent ?: 0, indeterminate)
        } else {
            setViewVisibility(R.id.notif_progress, View.GONE)
        }

        if (layoutRes == R.layout.notification_download_expanded) {
            if (!extraLines.isNullOrBlank()) {
                setViewVisibility(R.id.notif_lines, View.VISIBLE)
                setTextViewText(R.id.notif_lines, extraLines)
            } else {
                setViewVisibility(R.id.notif_lines, View.GONE)
            }
        }
    }

    private fun formatSingleMeta(item: DownloadItem): String = buildString {
        if (item.speedBytesPerSec > 0L) {
            append(FormatUtils.formatSpeed(item.speedBytesPerSec))
            val remaining = item.totalBytes?.let { it - item.bytesDownloaded } ?: 0L
            FormatUtils.formatEta(remaining, item.speedBytesPerSec)?.let { append(" · $it left") }
        }
        if (item.bytesDownloaded > 0L) {
            if (isNotEmpty()) append(" · ")
            append(FormatUtils.formatBytes(item.bytesDownloaded))
            item.totalBytes?.let { append(" / ${FormatUtils.formatBytes(it)}") }
        }
        if (isEmpty()) {
            append(item.status.name.lowercase())
        }
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, DownloadService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
