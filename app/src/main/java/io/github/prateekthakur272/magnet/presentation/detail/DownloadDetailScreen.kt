package io.github.prateekthakur272.magnet.presentation.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.FolderOpen
import androidx.compose.material.icons.sharp.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBanner
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBannerTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonPair
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetDialog
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.engine.util.FormatUtils
import java.io.File

@Composable
fun DownloadDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DownloadDetailViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val item by viewModel.download.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showRemoveDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(item?.mimeType ?: "*/*"),
    ) { destinationUri ->
        val current = item ?: return@rememberLauncherForActivityResult
        if (destinationUri != null) {
            exportDownloadedFile(context, current, destinationUri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            MagnetTopBar(
                title = "Details",
                subtitle = item?.title,
                onBackClick = onNavigateBack,
            )
        },
        bottomBar = {
            val current = item
            if (current != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (current.status == DownloadStatus.COMPLETED && !current.saveUri.isNullOrBlank()) {
                        MagnetButtonPair(
                            primaryText = "Open",
                            onPrimaryClick = { openDownloadedFile(context, current) },
                            secondaryText = "Share",
                            onSecondaryClick = { shareDownloadedFile(context, current) },
                            keepOrder = true,
                        )
                        MagnetButton(
                            text = "Save Copy To...",
                            onClick = { exportLauncher.launch(current.title) },
                            variant = MagnetButtonVariant.Secondary,
                            fillWidth = true,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (current.status == DownloadStatus.PAUSED || current.status == DownloadStatus.ERROR) {
                            MagnetButton(
                                text = "Resume",
                                onClick = viewModel::onResume,
                                variant = MagnetButtonVariant.Primary,
                                fillWidth = true,
                                modifier = Modifier.weight(1f),
                            )
                        } else if (current.status != DownloadStatus.COMPLETED) {
                            MagnetButton(
                                text = "Pause",
                                onClick = viewModel::onPause,
                                variant = MagnetButtonVariant.Secondary,
                                fillWidth = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        MagnetButton(
                            text = "Remove",
                            onClick = { showRemoveDialog = true },
                            variant = MagnetButtonVariant.Danger,
                            fillWidth = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val current = item
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                MagnetEmptyBlock(
                    title = "Not Found",
                    message = "This download may have been removed.",
                    icon = Icons.Sharp.FolderOpen,
                    stickerColor = palette.highlightAmber,
                    actionLabel = "Go Back",
                    onActionClick = onNavigateBack,
                )
            }
        } else {
            val badgeTone = when (current.status) {
                DownloadStatus.DOWNLOADING,
                DownloadStatus.COMPLETED -> MagnetBadgeTone.Green
                DownloadStatus.RESOLVING,
                DownloadStatus.VERIFYING -> MagnetBadgeTone.Blue
                DownloadStatus.PAUSED -> MagnetBadgeTone.Amber
                DownloadStatus.ERROR -> MagnetBadgeTone.Red
                DownloadStatus.QUEUED -> MagnetBadgeTone.Neutral
            }
            val progressTone = when (current.status) {
                DownloadStatus.COMPLETED -> MagnetProgressTone.Complete
                DownloadStatus.PAUSED -> MagnetProgressTone.Paused
                DownloadStatus.ERROR -> MagnetProgressTone.Error
                else -> MagnetProgressTone.Active
            }
            val percentText = current.progress?.let { "${(it * 100).toInt()}%" } ?: "--%"
            val totalText = current.totalBytes?.let { FormatUtils.formatBytes(it) } ?: "Unknown"
            val remaining = current.totalBytes?.let { it - current.bytesDownloaded } ?: 0L
            val eta = if (current.speedBytesPerSec > 0L) {
                FormatUtils.formatEta(remaining, current.speedBytesPerSec)
            } else {
                null
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Progress Card
                MagnetCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    borderColor = palette.inkPrimary,
                    borderWidth = 1.5.dp,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = percentText,
                            style = MaterialTheme.typography.displaySmall,
                            color = palette.inkPrimary,
                        )
                        MagnetBadge(
                            label = current.status.name,
                            tone = badgeTone,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    MagnetProgressBar(
                        progress = current.progress ?: if (current.status == DownloadStatus.COMPLETED) 1f else 0f,
                        tone = progressTone,
                        height = 12.dp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            append("${FormatUtils.formatBytes(current.bytesDownloaded)} / $totalText")
                            if (current.speedBytesPerSec > 0L) {
                                append(" · ${FormatUtils.formatSpeed(current.speedBytesPerSec)}")
                            }
                            if (eta != null) {
                                append(" · ETA $eta")
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                }

                current.errorMessage?.let { error ->
                    MagnetBanner(
                        title = "Error",
                        body = error,
                        tone = MagnetBannerTone.Error,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                MagnetSectionHeader(title = "Metadata")
                MagnetListRow(
                    title = "Kind",
                    value = current.kind.name,
                )
                MagnetListRow(
                    title = "Status",
                    value = current.status.name,
                )
                MagnetListRow(
                    title = "Downloaded",
                    value = "${FormatUtils.formatBytes(current.bytesDownloaded)} / $totalText",
                )
                if (current.pauseReason != null) {
                    MagnetListRow(
                        title = "Pause Reason",
                        value = current.pauseReason.name.replace('_', ' '),
                    )
                }
                MagnetListRow(
                    title = "Source URL",
                    subtitle = current.sourceUrl,
                    showDivider = false,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showRemoveDialog) {
        MagnetDialog(
            title = "Remove Download?",
            body = "This will remove the item and delete any downloaded file from disk.",
            confirmText = "Remove",
            onConfirm = {
                showRemoveDialog = false
                viewModel.onRemove(deleteFiles = true, onRemoved = onNavigateBack)
            },
            onDismiss = { showRemoveDialog = false },
            confirmVariant = MagnetButtonVariant.Danger,
        )
    }
}

private fun resolveContentUri(context: Context, item: DownloadItem): Uri? {
    val path = item.saveUri?.let { runCatching { Uri.parse(it).path }.getOrNull() } ?: return null
    val file = File(path)
    if (!file.exists() || !file.isFile) return null
    return runCatching {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull()
}

private fun openDownloadedFile(context: Context, item: DownloadItem) {
    val uri = resolveContentUri(context, item)
    if (uri == null) {
        Toast.makeText(context, "File not found on disk", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, item.mimeType ?: "*/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "No app available to open this file", Toast.LENGTH_SHORT).show()
    }
}

private fun shareDownloadedFile(context: Context, item: DownloadItem) {
    val uri = resolveContentUri(context, item)
    if (uri == null) {
        Toast.makeText(context, "File not found on disk", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = item.mimeType ?: "*/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share ${item.title}"))
}

private fun exportDownloadedFile(context: Context, item: DownloadItem, destinationUri: Uri) {
    val path = item.saveUri?.let { runCatching { Uri.parse(it).path }.getOrNull() }
    val sourceFile = path?.let(::File)
    if (sourceFile == null || !sourceFile.exists() || !sourceFile.isFile) {
        Toast.makeText(context, "Source file not found", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        context.contentResolver.openOutputStream(destinationUri)?.use { output ->
            sourceFile.inputStream().use { input -> input.copyTo(output) }
        } ?: error("Could not open destination")
    }.onSuccess {
        Toast.makeText(context, "Saved copy successfully", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
    }
}
