package io.github.prateekthakur272.magnet.presentation.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.sharp.ArrowBack
import androidx.compose.material.icons.automirrored.sharp.ArrowForward
import androidx.compose.material.icons.sharp.Bookmark
import androidx.compose.material.icons.sharp.BookmarkBorder
import androidx.compose.material.icons.sharp.Bookmarks
import androidx.compose.material.icons.sharp.Delete
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.History
import androidx.compose.material.icons.sharp.Refresh
import androidx.compose.material.icons.sharp.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonSize
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSheet
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    modifier: Modifier = Modifier,
    viewModel: BrowserViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val isBookmarked = bookmarks.any { it.url == uiState.currentUrl }

    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(uiState.lastQueuedMessage) {
        val message = uiState.lastQueuedMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Address bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.canvas)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MagnetTextField(
                    value = uiState.addressInput,
                    onValueChange = viewModel::onAddressInputChange,
                    placeholder = "Search or enter URL",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            val target = viewModel.normalizeAndGetUrl(uiState.addressInput)
                            webViewRef?.loadUrl(target)
                            focusManager.clearFocus()
                        },
                    ),
                    modifier = Modifier.weight(1f),
                )
                Box {
                    MagnetIconButton(
                        icon = Icons.Sharp.Shield,
                        contentDescription = "Ad blocker",
                        onClick = viewModel::toggleAdBlock,
                        outlined = true,
                        containerColor = if (uiState.adBlockEnabled) palette.actionGreen else palette.surfaceRecessed,
                        tint = if (uiState.adBlockEnabled) palette.onAccent else palette.inkSecondary,
                    )
                    if (uiState.adBlockEnabled && uiState.blockedCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .background(palette.highlightAmber)
                                .border(BorderStroke(1.dp, palette.inkPrimary), RoundedCornerShape(1.dp))
                                .padding(horizontal = 3.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = uiState.blockedCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onAccent,
                            )
                        }
                    }
                }
            }

            // Navigation toolbar
            HorizontalDivider(thickness = 1.dp, color = palette.inkRule)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.canvas)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MagnetIconButton(
                    icon = Icons.AutoMirrored.Sharp.ArrowBack,
                    contentDescription = "Back",
                    onClick = { webViewRef?.goBack() },
                    enabled = uiState.canGoBack,
                )
                MagnetIconButton(
                    icon = Icons.AutoMirrored.Sharp.ArrowForward,
                    contentDescription = "Forward",
                    onClick = { webViewRef?.goForward() },
                    enabled = uiState.canGoForward,
                )
                MagnetIconButton(
                    icon = Icons.Sharp.Refresh,
                    contentDescription = "Reload",
                    onClick = { webViewRef?.reload() },
                )
                MagnetIconButton(
                    icon = if (isBookmarked) Icons.Sharp.Bookmark else Icons.Sharp.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark",
                    onClick = viewModel::toggleBookmark,
                    tint = if (isBookmarked) palette.actionGreenPressed else palette.inkPrimary,
                )
                MagnetIconButton(
                    icon = Icons.Sharp.Bookmarks,
                    contentDescription = "Saved bookmarks",
                    onClick = { viewModel.setBookmarksSheetVisible(true) },
                )
                MagnetIconButton(
                    icon = Icons.Sharp.History,
                    contentDescription = "Browsing history",
                    onClick = { viewModel.setHistorySheetVisible(true) },
                )
            }
            HorizontalDivider(thickness = 1.5.dp, color = palette.inkPrimary)

            if (uiState.isLoading) {
                MagnetProgressBar(
                    progress = (uiState.progress / 100f).coerceIn(0f, 1f),
                    tone = MagnetProgressTone.Active,
                    height = 5.dp,
                    outlined = false,
                )
            }

            // Detected media bar
            if (uiState.detectedMedia.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.highlightAmber)
                        .border(BorderStroke(1.dp, palette.inkPrimary))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${uiState.detectedMedia.size} MEDIA DETECTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAccent,
                    )
                    MagnetButton(
                        text = "VIEW",
                        onClick = { viewModel.setMediaSheetVisible(true) },
                        variant = MagnetButtonVariant.Secondary,
                        size = MagnetButtonSize.Compact,
                        leadingIcon = Icons.Sharp.Download,
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = true
                            setDownloadListener { url, _, _, mimeType, _ ->
                                viewModel.onDownloadRequested(url, mimeType)
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    viewModel.onProgressChanged(newProgress)
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    if (!url.isNullOrBlank()) viewModel.onPageStarted(url)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    if (!url.isNullOrBlank()) {
                                        viewModel.onPageFinished(
                                            url = url,
                                            title = view?.title.orEmpty(),
                                            canGoBack = view?.canGoBack() == true,
                                            canGoForward = view?.canGoForward() == true,
                                        )
                                    }
                                }

                                override fun doUpdateVisitedHistory(
                                    view: WebView?,
                                    url: String?,
                                    isReload: Boolean,
                                ) {
                                    viewModel.onNavigationStateChanged(
                                        canGoBack = view?.canGoBack() == true,
                                        canGoForward = view?.canGoForward() == true,
                                    )
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): WebResourceResponse? = viewModel.interceptRequest(request?.url)
                            }
                            loadUrl(uiState.currentUrl)
                            webViewRef = this
                        }
                    },
                )
            }
        }
    }

    if (uiState.showMediaSheet) {
        MagnetSheet(
            title = "Detected Media (${uiState.detectedMedia.size})",
            onDismissRequest = { viewModel.setMediaSheetVisible(false) },
        ) {
            LazyColumn {
                items(items = uiState.detectedMedia, key = { it.url }) { media ->
                    MagnetListRow(
                        title = media.fileName,
                        subtitle = media.kind.name,
                        trailing = {
                            MagnetButton(
                                text = "Save",
                                onClick = { viewModel.enqueueMedia(media) },
                                variant = MagnetButtonVariant.Primary,
                                size = MagnetButtonSize.Compact,
                            )
                        },
                    )
                }
            }
        }
    }

    if (uiState.showBookmarksSheet) {
        MagnetSheet(
            title = "Bookmarks (${bookmarks.size})",
            onDismissRequest = { viewModel.setBookmarksSheetVisible(false) },
        ) {
            if (bookmarks.isEmpty()) {
                Text(
                    text = "No bookmarks saved yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(20.dp),
                )
            } else {
                LazyColumn {
                    items(items = bookmarks, key = { it.id }) { bookmark ->
                        MagnetListRow(
                            title = bookmark.title,
                            subtitle = bookmark.url,
                            onClick = {
                                viewModel.setBookmarksSheetVisible(false)
                                webViewRef?.loadUrl(bookmark.url)
                            },
                            trailing = {
                                MagnetIconButton(
                                    icon = Icons.Sharp.Delete,
                                    contentDescription = "Remove bookmark",
                                    onClick = { viewModel.removeBookmark(bookmark.id) },
                                    tint = palette.inkSecondary,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    if (uiState.showHistorySheet) {
        MagnetSheet(
            title = "History (${history.size})",
            onDismissRequest = { viewModel.setHistorySheetVisible(false) },
        ) {
            if (history.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    MagnetButton(
                        text = "Clear History",
                        onClick = viewModel::clearHistory,
                        variant = MagnetButtonVariant.Secondary,
                        size = MagnetButtonSize.Compact,
                    )
                }
            }
            if (history.isEmpty()) {
                Text(
                    text = "No browsing history yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(20.dp),
                )
            } else {
                LazyColumn {
                    items(items = history, key = { it.id }) { entry ->
                        MagnetListRow(
                            title = entry.title,
                            subtitle = entry.url,
                            onClick = {
                                viewModel.setHistorySheetVisible(false)
                                webViewRef?.loadUrl(entry.url)
                            },
                        )
                    }
                }
            }
        }
    }
}
