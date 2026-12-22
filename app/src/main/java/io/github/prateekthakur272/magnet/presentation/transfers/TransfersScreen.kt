package io.github.prateekthakur272.magnet.presentation.transfers

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Add
import androidx.compose.material.icons.sharp.Close
import androidx.compose.material.icons.sharp.Delete
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Pause
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBanner
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBannerTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetChip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.engine.share.ShareLinkParser
import io.github.prateekthakur272.magnet.engine.util.FormatUtils

@Composable
fun TransfersScreen(
    onAddClick: () -> Unit,
    onAddLinkClick: (String) -> Unit,
    onDownloadClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransfersViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var clipboardLink by remember { mutableStateOf<String?>(null) }
    var dismissedLink by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val text = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
        val found = ShareLinkParser.extractFromText(text)
        if (found != null && found != dismissedLink) {
            clipboardLink = found
        }
    }

    val headerSubtitle = when {
        uiState.activeCount > 0 -> {
            val speedText = if (uiState.totalSpeedBytesPerSec > 0L) {
                " · ${FormatUtils.formatSpeed(uiState.totalSpeedBytesPerSec)}"
            } else {
                ""
            }
            "${uiState.activeCount} active$speedText"
        }
        uiState.downloads.isNotEmpty() -> "${uiState.downloads.size} total"
        else -> "queue ready"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            MagnetTopBar(
                title = "Transfers",
                subtitle = headerSubtitle,
                actions = {
                    if (uiState.activeCount > 0) {
                        MagnetIconButton(
                            icon = Icons.Sharp.Pause,
                            contentDescription = "Pause all",
                            onClick = viewModel::onPauseAll,
                            outlined = true,
                        )
                    } else if (uiState.pausedCount > 0 && uiState.blockingReason == null) {
                        MagnetIconButton(
                            icon = Icons.Sharp.PlayArrow,
                            contentDescription = "Resume all",
                            onClick = viewModel::onResumeAll,
                            outlined = true,
                        )
                    }
                    MagnetIconButton(
                        icon = Icons.Sharp.Add,
                        contentDescription = "Add download",
                        onClick = onAddClick,
                        outlined = true,
                        containerColor = palette.actionGreen,
                        tint = palette.onAccent,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Compact live amber strip when downloads are active
            if (uiState.activeCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.highlightAmber)
                        .border(BorderStroke(1.dp, palette.inkPrimary))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${uiState.activeCount} ACTIVE TRANSFER${if (uiState.activeCount == 1) "" else "S"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAccent,
                    )
                    Text(
                        text = FormatUtils.formatSpeed(uiState.totalSpeedBytesPerSec).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAccent,
                    )
                }
            }

            uiState.blockingReason?.let { reason ->
                MagnetBanner(
                    title = "Transfers Held",
                    body = blockingMessage(reason),
                    tone = MagnetBannerTone.Warning,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            clipboardLink?.let { link ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MagnetBanner(
                        title = "Copied Link",
                        body = link,
                        tone = MagnetBannerTone.Info,
                        actionLabel = "ADD",
                        onActionClick = {
                            dismissedLink = link
                            clipboardLink = null
                            onAddLinkClick(link)
                        },
                        actionBeside = true,
                        modifier = Modifier.weight(1f),
                    )
                    MagnetIconButton(
                        icon = Icons.Sharp.Close,
                        contentDescription = "Dismiss copied link",
                        onClick = {
                            dismissedLink = link
                            clipboardLink = null
                        },
                        outlined = true,
                    )
                }
            }

            // Filter rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TransferFilter.entries.forEach { filter ->
                    MagnetChip(
                        label = filter.label,
                        selected = uiState.selectedFilter == filter,
                        onClick = { viewModel.onFilterSelected(filter) },
                    )
                }
            }

            val itemsToShow = uiState.filteredDownloads
            if (itemsToShow.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.downloads.isEmpty()) {
                        MagnetEmptyBlock(
                            title = "No Transfers Yet",
                            message = "Paste a direct link or magnet URI to start downloading.",
                            icon = Icons.Sharp.Download,
                            stickerColor = palette.stickerBlue,
                            actionLabel = "Add Link",
                            onActionClick = onAddClick,
                        )
                    } else {
                        MagnetEmptyBlock(
                            title = "No Matches",
                            message = "Nothing in \"${uiState.selectedFilter.label}\" right now.",
                            icon = Icons.Sharp.Download,
                            stickerColor = palette.highlightAmber,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = itemsToShow, key = { it.id }) { item ->
                        TransferItemCard(
                            item = item,
                            onClick = { onDownloadClick(item.id) },
                            onTogglePause = {
                                if (item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.ERROR) {
                                    viewModel.onResume(item.id)
                                } else {
                                    viewModel.onPause(item.id)
                                }
                            },
                            onRemove = { viewModel.onRemove(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferItemCard(
    item: DownloadItem,
    onClick: () -> Unit,
    onTogglePause: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = MagnetThemeTokens.colors
    val isActive = item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.RESOLVING
    val (badgeLabel, badgeTone) = when (item.status) {
        DownloadStatus.DOWNLOADING -> "ACTIVE" to MagnetBadgeTone.Green
        DownloadStatus.RESOLVING -> "RESOLVING" to MagnetBadgeTone.Blue
        DownloadStatus.VERIFYING -> "VERIFYING" to MagnetBadgeTone.Blue
        DownloadStatus.QUEUED -> "QUEUED" to MagnetBadgeTone.Neutral
        DownloadStatus.PAUSED -> "PAUSED" to MagnetBadgeTone.Amber
        DownloadStatus.COMPLETED -> "DONE" to MagnetBadgeTone.Green
        DownloadStatus.ERROR -> "ERROR" to MagnetBadgeTone.Red
    }
    val progressTone = when (item.status) {
        DownloadStatus.COMPLETED -> MagnetProgressTone.Complete
        DownloadStatus.PAUSED -> MagnetProgressTone.Paused
        DownloadStatus.ERROR -> MagnetProgressTone.Error
        else -> MagnetProgressTone.Active
    }

    MagnetCard(
        borderColor = if (isActive) palette.inkPrimary else palette.inkRule,
        borderWidth = if (isActive) 1.5.dp else 1.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    MagnetBadge(label = badgeLabel, tone = badgeTone)
                }

                Text(
                    text = buildSubtitle(item),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.status == DownloadStatus.ERROR) palette.alertRed else palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(4.dp))

            if (item.status != DownloadStatus.COMPLETED) {
                val showPlay = item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.ERROR
                MagnetIconButton(
                    icon = if (showPlay) Icons.Sharp.PlayArrow else Icons.Sharp.Pause,
                    contentDescription = if (showPlay) "Resume" else "Pause",
                    onClick = onTogglePause,
                )
            }
            MagnetIconButton(
                icon = Icons.Sharp.Delete,
                contentDescription = "Remove",
                onClick = onRemove,
                tint = palette.inkSecondary,
            )
        }

        if (isActive || item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.ERROR) {
            Spacer(modifier = Modifier.height(10.dp))
            val progress = item.progress ?: if (isActive) 0.35f else 0f
            MagnetProgressBar(
                progress = progress,
                tone = progressTone,
                height = 8.dp,
            )
        }
    }
}

private fun blockingMessage(reason: PauseReason): String = when (reason) {
    PauseReason.OFFLINE -> "Offline — downloads will resume when back online."
    PauseReason.WIFI_ONLY -> "Waiting for Wi-Fi to resume downloads."
    PauseReason.CHARGING_ONLY -> "Waiting for charger to resume downloads."
    PauseReason.BATTERY_LOW -> "Paused due to low battery."
    PauseReason.SCHEDULE -> "Paused by schedule."
    PauseReason.STORAGE_FULL -> "Paused — storage is full."
    PauseReason.USER -> "Paused."
}

private fun buildSubtitle(item: DownloadItem): String = buildString {
    val sizeText = when (val total = item.totalBytes) {
        null -> if (item.bytesDownloaded > 0L) FormatUtils.formatBytes(item.bytesDownloaded) else null
        else -> "${FormatUtils.formatBytes(item.bytesDownloaded)} / ${FormatUtils.formatBytes(total)}"
    }

    sizeText?.let { append(it) } ?: append(item.kind.name)

    if (item.status == DownloadStatus.DOWNLOADING && item.speedBytesPerSec > 0L) {
        append(" · ${FormatUtils.formatSpeed(item.speedBytesPerSec)}")
        val remaining = item.totalBytes?.let { it - item.bytesDownloaded } ?: 0L
        FormatUtils.formatEta(remaining, item.speedBytesPerSec)?.let { append(" · $it") }
    }

    item.progress?.let { append(" · ${(it * 100).toInt()}%") }

    if (item.status == DownloadStatus.PAUSED && item.pauseReason != null && item.pauseReason != PauseReason.USER) {
        append(" · ${item.pauseReason.name.lowercase().replace('_', ' ')}")
    }

    if (item.status == DownloadStatus.ERROR && !item.errorMessage.isNullOrBlank()) {
        append(" · ${item.errorMessage}")
    }
}
