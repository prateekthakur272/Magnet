package io.github.prateekthakur272.magnet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.FolderOpen
import androidx.compose.material.icons.sharp.Link
import androidx.compose.material.icons.sharp.Pause
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetTheme
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetAccentStrip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBanner
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBannerTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonPair
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonSize
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetChip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetDialog
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentOption
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentedControl
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSelectionRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSheet
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetToggle

class ComponentsCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            MagnetTheme(darkTheme = darkTheme) {
                ComponentsCatalogScreen(
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ComponentsCatalogScreen(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val palette = MagnetThemeTokens.colors
    var toggleOn by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("ACTIVE") }
    var selectedChipA by remember { mutableStateOf(true) }
    var selectedChipB by remember { mutableStateOf(false) }
    var rowSelected by remember { mutableStateOf(true) }
    var urlText by remember { mutableStateOf("https://example.com/archive.tar.gz") }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MAGNET UI",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = "component catalog v1.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
            }
            MagnetButton(
                text = if (darkTheme) "LIGHT" else "DARK",
                onClick = onToggleTheme,
                variant = MagnetButtonVariant.Secondary,
                size = MagnetButtonSize.Compact
            )
        }

        // Full-bleed accent strip
        MagnetAccentStrip(label = "NEW!", frames = 4)

        // Badges
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MagnetSectionHeader(title = "Badges", contentPadding = PaddingValues(0.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MagnetBadge("NEW!", tone = MagnetBadgeTone.Amber)
                MagnetBadge("ACTIVE", tone = MagnetBadgeTone.Green)
                MagnetBadge("HTTP", tone = MagnetBadgeTone.Blue)
                MagnetBadge("RSS", tone = MagnetBadgeTone.Lilac)
                MagnetBadge("LIMIT", tone = MagnetBadgeTone.Orange)
                MagnetBadge("FAILED", tone = MagnetBadgeTone.Red)
                MagnetBadge("QUEUED", tone = MagnetBadgeTone.Neutral)
            }
        }

        // Buttons
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MagnetSectionHeader(title = "Buttons", contentPadding = PaddingValues(0.dp))
            MagnetButton(
                text = "GET STARTED",
                onClick = { showSheet = true },
                variant = MagnetButtonVariant.Primary,
                fillWidth = true,
                showTrailingArrow = true
            )
            MagnetButtonPair(
                primaryText = "DIALOG",
                onPrimaryClick = { showDialog = true },
                secondaryText = "CANCEL",
                onSecondaryClick = {}
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MagnetButton(
                    text = "GHOST",
                    onClick = {},
                    variant = MagnetButtonVariant.Ghost,
                    size = MagnetButtonSize.Compact
                )
                MagnetButton(
                    text = "DELETE",
                    onClick = {},
                    variant = MagnetButtonVariant.Danger,
                    size = MagnetButtonSize.Compact
                )
                MagnetIconButton(
                    icon = Icons.Sharp.PlayArrow,
                    contentDescription = "Resume",
                    onClick = {},
                    outlined = true
                )
                MagnetIconButton(
                    icon = Icons.Sharp.Pause,
                    contentDescription = "Pause",
                    onClick = {},
                    containerColor = palette.highlightAmber
                )
            }
        }

        // Progress & Card
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MagnetSectionHeader(title = "Card & Progress", contentPadding = PaddingValues(0.dp))
            MagnetCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ubuntu-24.04-desktop.iso",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.inkPrimary
                        )
                        MagnetBadge("ACTIVE", tone = MagnetBadgeTone.Green)
                    }
                    MagnetProgressBar(progress = 0.64f, tone = MagnetProgressTone.Active)
                    Text(
                        text = "12.4 MB/s  •  64%  •  01:18 LEFT",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary
                    )
                }
            }
            MagnetProgressBar(progress = 0.38f, tone = MagnetProgressTone.Paused)
            MagnetProgressBar(progress = 0.85f, tone = MagnetProgressTone.Error)
        }

        // Controls
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MagnetSectionHeader(title = "Controls", contentPadding = PaddingValues(0.dp))
            MagnetSegmentedControl(
                options = listOf(
                    MagnetSegmentOption("ALL", "ALL"),
                    MagnetSegmentOption("ACTIVE", "ACTIVE"),
                    MagnetSegmentOption("DONE", "DONE")
                ),
                selectedValue = selectedFilter,
                onValueSelected = { selectedFilter = it }
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MagnetChip(
                    label = "WIFI ONLY",
                    selected = selectedChipA,
                    onClick = { selectedChipA = !selectedChipA }
                )
                MagnetChip(
                    label = "AUTO RESUME",
                    selected = selectedChipB,
                    onClick = { selectedChipB = !selectedChipB }
                )
            }
            MagnetTextField(
                value = urlText,
                onValueChange = { urlText = it },
                label = "Download URL",
                placeholder = "https://...",
                helperText = "Supports direct HTTP/HTTPS and magnet links",
                leadingIcon = Icons.Sharp.Link
            )
        }

        // Rows
        Column {
            MagnetSectionHeader(title = "Rows")
            HorizontalDivider(thickness = 1.dp, color = palette.inkRule)
            MagnetListRow(
                title = "Max Concurrent Downloads",
                subtitle = "Limit active HTTP streams",
                value = "4",
                leadingIcon = Icons.Sharp.Settings,
                showChevron = true,
                onClick = {}
            )
            MagnetListRow(
                title = "Resume Automatically",
                subtitle = "Continue when Wi-Fi reconnects",
                leadingIcon = Icons.Sharp.Download,
                trailing = {
                    MagnetToggle(
                        checked = toggleOn,
                        onCheckedChange = { toggleOn = it },
                        contentDescription = "Resume automatically"
                    )
                }
            )
            MagnetSelectionRow(
                title = "Select sample archive",
                subtitle = "2.4 GB • ISO image",
                selected = rowSelected,
                onToggle = { rowSelected = !rowSelected }
            )
        }

        // Banner
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            MagnetBanner(
                title = "Metered Connection",
                body = "Downloads are paused until Wi-Fi is available.",
                tone = MagnetBannerTone.Warning,
                actionLabel = "RESUME",
                onActionClick = {},
                actionBeside = true
            )
        }

        // Empty Block
        MagnetEmptyBlock(
            title = "No Active Transfers",
            message = "Paste a link or add a feed to start downloading.",
            icon = Icons.Sharp.FolderOpen,
            stickerColor = palette.stickerBlue,
            actionLabel = "ADD LINK",
            onActionClick = { showSheet = true }
        )

        Spacer(Modifier.height(24.dp))
    }

    if (showDialog) {
        MagnetDialog(
            title = "Clear Finished?",
            body = "Completed items will be removed from the list. Downloaded files stay on device.",
            confirmText = "CLEAR",
            onConfirm = { showDialog = false },
            onDismiss = { showDialog = false },
            confirmVariant = MagnetButtonVariant.Danger
        )
    }

    if (showSheet) {
        MagnetSheet(
            title = "Quick Actions",
            onDismissRequest = { showSheet = false }
        ) {
            MagnetListRow(
                title = "Paste URL from Clipboard",
                leadingIcon = Icons.Sharp.Link,
                onClick = { showSheet = false }
            )
            MagnetListRow(
                title = "Open Settings",
                leadingIcon = Icons.Sharp.Settings,
                showDivider = false,
                onClick = { showSheet = false }
            )
        }
    }
}
