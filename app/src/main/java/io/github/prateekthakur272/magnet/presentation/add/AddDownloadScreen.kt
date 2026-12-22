package io.github.prateekthakur272.magnet.presentation.add

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Link
import androidx.compose.material.icons.sharp.Title
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetChip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentOption
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentedControl
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption

@Composable
fun AddDownloadScreen(
    onNavigateBack: () -> Unit,
    onDownloadAdded: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddDownloadViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            MagnetTopBar(
                title = "Add Download",
                subtitle = "direct link, magnet, or video",
                onBackClick = onNavigateBack,
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                MagnetButton(
                    text = "Add to Queue",
                    onClick = { viewModel.enqueue(onDownloadAdded) },
                    enabled = uiState.url.isNotBlank(),
                    variant = MagnetButtonVariant.Primary,
                    fillWidth = true,
                    showTrailingArrow = true,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            MagnetTextField(
                value = uiState.url,
                onValueChange = viewModel::onUrlChange,
                label = "URL or Magnet Link",
                placeholder = "https://... or magnet:?xt=...",
                leadingIcon = Icons.Sharp.Link,
            )

            MagnetTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = "Title (Optional)",
                placeholder = "Leave blank to auto-detect",
                leadingIcon = Icons.Sharp.Title,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MagnetSectionHeader(
                    title = "Download Kind",
                    contentPadding = PaddingValues(0.dp),
                )
                MagnetSegmentedControl(
                    options = DownloadKind.entries.map { kind ->
                        MagnetSegmentOption(value = kind, label = kind.name)
                    },
                    selectedValue = uiState.kind,
                    onValueSelected = viewModel::onKindChange,
                )
            }

            if (uiState.kind == DownloadKind.VIDEO) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MagnetSectionHeader(
                        title = "Quality",
                        contentPadding = PaddingValues(0.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoFormatOption.entries.forEach { option ->
                            MagnetChip(
                                label = option.label,
                                selected = uiState.videoFormat == option,
                                onClick = { viewModel.onVideoFormatChange(option) },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
        }
    }
}
