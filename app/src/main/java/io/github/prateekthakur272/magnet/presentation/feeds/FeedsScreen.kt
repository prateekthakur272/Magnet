package io.github.prateekthakur272.magnet.presentation.feeds

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Add
import androidx.compose.material.icons.sharp.Delete
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Refresh
import androidx.compose.material.icons.sharp.RssFeed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonPair
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSheet
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetToggle
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.FeedItem
import io.github.prateekthakur272.magnet.domain.model.FeedSource
import io.github.prateekthakur272.magnet.engine.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedsScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedsViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        val msg = uiState.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MagnetTopBar(
                title = "Feeds",
                subtitle = if (uiState.feeds.any { it.enabled }) {
                    "background sync every 6h"
                } else {
                    "rss subscriptions"
                },
                actions = {
                    MagnetIconButton(
                        icon = Icons.Sharp.Refresh,
                        contentDescription = "Refresh feeds",
                        onClick = viewModel::refreshAll,
                        enabled = !uiState.isRefreshing,
                        outlined = true,
                    )
                    MagnetIconButton(
                        icon = Icons.Sharp.Add,
                        contentDescription = "Add RSS feed",
                        onClick = { viewModel.setAddDialogVisible(true) },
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
            if (uiState.isRefreshing) {
                MagnetProgressBar(
                    progress = 0.55f,
                    tone = MagnetProgressTone.Active,
                    height = 6.dp,
                    outlined = false,
                )
            }

            if (uiState.feeds.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    MagnetEmptyBlock(
                        title = "No Feeds Yet",
                        message = "Subscribe to an RSS feed to track and auto-queue new releases.",
                        icon = Icons.Sharp.RssFeed,
                        stickerColor = palette.stickerLilac,
                        actionLabel = "Add Feed",
                        onActionClick = { viewModel.setAddDialogVisible(true) },
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        MagnetSectionHeader(
                            title = "Subscriptions (${uiState.feeds.size})",
                            contentPadding = PaddingValues(0.dp),
                        )
                    }
                    items(items = uiState.feeds, key = { "feed_${it.id}" }) { feed ->
                        FeedSourceCard(
                            feed = feed,
                            onToggle = { viewModel.toggleFeedEnabled(feed) },
                            onDelete = { viewModel.removeFeed(feed) },
                        )
                    }

                    if (uiState.items.isNotEmpty()) {
                        item {
                            MagnetSectionHeader(
                                title = "Latest Items (${uiState.items.size})",
                                contentPadding = PaddingValues(top = 8.dp),
                            )
                        }
                        items(items = uiState.items, key = { "item_${it.link}_${it.title}" }) { item ->
                            FeedItemCard(
                                item = item,
                                onDownload = { viewModel.downloadItem(item) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showAddDialog) {
        AddFeedSheet(
            onDismiss = { viewModel.setAddDialogVisible(false) },
            onAdd = viewModel::addFeed,
        )
    }
}

@Composable
private fun FeedSourceCard(
    feed: FeedSource,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = MagnetThemeTokens.colors
    MagnetCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = feed.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = feed.url,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            MagnetToggle(
                checked = feed.enabled,
                onCheckedChange = { onToggle() },
                contentDescription = "Toggle ${feed.title}",
            )
            MagnetIconButton(
                icon = Icons.Sharp.Delete,
                contentDescription = "Remove feed",
                onClick = onDelete,
                tint = palette.inkSecondary,
            )
        }
    }
}

@Composable
private fun FeedItemCard(
    item: FeedItem,
    onDownload: () -> Unit,
) {
    val palette = MagnetThemeTokens.colors
    MagnetCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MagnetBadge(label = item.feedTitle, tone = MagnetBadgeTone.Amber)
                    val subtitle = buildString {
                        item.sizeBytes?.takeIf { it > 0L }?.let {
                            append(FormatUtils.formatBytes(it))
                        }
                        item.publishedAt?.let {
                            if (isNotEmpty()) append(" · ")
                            append(it)
                        }
                    }
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            MagnetIconButton(
                icon = Icons.Sharp.Download,
                contentDescription = "Download",
                onClick = onDownload,
                outlined = true,
                containerColor = palette.actionGreen,
                tint = palette.onAccent,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFeedSheet(
    onDismiss: () -> Unit,
    onAdd: (url: String, title: String) -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }

    MagnetSheet(
        title = "Add RSS Feed",
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MagnetTextField(
                value = url,
                onValueChange = { url = it },
                label = "Feed URL",
                placeholder = "https://example.com/feed.xml",
            )
            MagnetTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title (Optional)",
                placeholder = "Custom feed name",
            )
            MagnetButtonPair(
                primaryText = "Add",
                onPrimaryClick = { onAdd(url, title) },
                primaryEnabled = url.isNotBlank(),
                secondaryText = "Cancel",
                onSecondaryClick = onDismiss,
            )
        }
    }
}
