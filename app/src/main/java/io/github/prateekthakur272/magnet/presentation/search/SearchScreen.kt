package io.github.prateekthakur272.magnet.presentation.search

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.SearchResult
import io.github.prateekthakur272.magnet.engine.util.FormatUtils

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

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
                title = "Search",
                subtitle = if (uiState.providerNames.isNotEmpty()) {
                    "sources: ${uiState.providerNames.joinToString()}"
                } else {
                    "across providers"
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MagnetTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = "Search across providers...",
                    leadingIcon = Icons.Sharp.Search,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            viewModel.search()
                        },
                    ),
                    modifier = Modifier.weight(1f),
                )
                MagnetIconButton(
                    icon = Icons.Sharp.Search,
                    contentDescription = "Search",
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.search()
                    },
                    outlined = true,
                    containerColor = palette.actionGreen,
                    tint = palette.onAccent,
                )
            }

            if (uiState.isSearching) {
                MagnetProgressBar(
                    progress = 0.6f,
                    tone = MagnetProgressTone.Active,
                    height = 6.dp,
                    outlined = false,
                )
            }

            if (uiState.results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    MagnetEmptyBlock(
                        title = if (uiState.hasSearched && !uiState.isSearching) {
                            "No Results"
                        } else {
                            "Search Providers"
                        },
                        message = if (uiState.hasSearched && !uiState.isSearching) {
                            "Try a different query or keyword."
                        } else {
                            "Enter a query above to search across configured sources."
                        },
                        icon = Icons.Sharp.Search,
                        stickerColor = palette.highlightAmber,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = uiState.results, key = { it.id }) { result ->
                        SearchResultCard(
                            result = result,
                            onDownload = { viewModel.downloadResult(result) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: SearchResult,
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
                    text = result.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MagnetBadge(label = result.sourceName, tone = MagnetBadgeTone.Lilac)
                    val meta = buildString {
                        result.sizeBytes?.let { append(FormatUtils.formatBytes(it)) }
                        result.seeders?.let {
                            if (isNotEmpty()) append(" · ")
                            append("$it seeds")
                        }
                    }
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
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
