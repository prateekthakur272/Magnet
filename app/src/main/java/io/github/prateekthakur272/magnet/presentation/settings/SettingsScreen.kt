package io.github.prateekthakur272.magnet.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonPair
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetChip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetToggle
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.engine.util.FormatUtils
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    onOpenLicenses: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val palette = MagnetThemeTokens.colors
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val governance by viewModel.governanceState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    LaunchedEffect(message) {
        val msg = message ?: return@LaunchedEffect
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
                title = "Settings",
                subtitle = "governance, backup, browser",
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Status & Stats Cards
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MagnetCard(
                    borderColor = palette.inkPrimary,
                    borderWidth = 1.5.dp,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "DEVICE STATUS",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary,
                        )
                        val (netLabel, netTone) = when {
                            !governance.isOnline -> "OFFLINE" to MagnetBadgeTone.Red
                            governance.isWifi -> "WI-FI" to MagnetBadgeTone.Green
                            else -> "CELLULAR" to MagnetBadgeTone.Amber
                        }
                        MagnetBadge(label = netLabel, tone = netTone)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Charging: ${if (governance.isCharging) "Yes" else "No"} · Free: ${FormatUtils.formatBytes(governance.freeSpaceBytes)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                    governance.blockingReason?.let { reason ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Transfers held: ${reason.name.lowercase().replace('_', ' ')}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.alertRed,
                        )
                    }
                }

                MagnetCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = "DOWNLOAD STATS",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Completed: ${stats.completedCount} · Active: ${stats.activeCount} · Errors: ${stats.errorCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                    Text(
                        text = "Total downloaded: ${FormatUtils.formatBytes(stats.totalBytesDownloaded)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                }
            }

            MagnetSectionHeader(title = "Downloads")
            HorizontalDivider(thickness = 1.dp, color = palette.inkRule)
            MagnetListRow(
                title = "Wi-Fi only",
                trailing = {
                    MagnetToggle(
                        checked = settings.wifiOnly,
                        onCheckedChange = viewModel::setWifiOnly,
                        contentDescription = "Wi-Fi only",
                    )
                },
            )
            MagnetListRow(
                title = "Charging only",
                trailing = {
                    MagnetToggle(
                        checked = settings.chargingOnly,
                        onCheckedChange = viewModel::setChargingOnly,
                        contentDescription = "Charging only",
                    )
                },
            )
            MagnetListRow(
                title = "Auto-resume after restart",
                trailing = {
                    MagnetToggle(
                        checked = settings.autoResumeAfterRestart,
                        onCheckedChange = viewModel::setAutoResumeAfterRestart,
                        contentDescription = "Auto-resume after restart",
                    )
                },
            )
            MagnetListRow(
                title = "Seed torrents after completion",
                trailing = {
                    MagnetToggle(
                        checked = settings.seedAfterComplete,
                        onCheckedChange = viewModel::setSeedAfterComplete,
                        contentDescription = "Seed torrents after completion",
                    )
                },
            )
            MagnetListRow(
                title = "Schedule (${settings.scheduleStartHour}:00–${settings.scheduleEndHour}:00)",
                trailing = {
                    MagnetToggle(
                        checked = settings.scheduleEnabled,
                        onCheckedChange = viewModel::setScheduleEnabled,
                        contentDescription = "Download schedule",
                    )
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Max concurrent downloads",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary,
                    )
                    MagnetBadge(
                        label = settings.maxConcurrentDownloads.toString(),
                        tone = MagnetBadgeTone.Amber,
                    )
                }
                Slider(
                    value = settings.maxConcurrentDownloads.toFloat(),
                    onValueChange = { viewModel.setMaxConcurrentDownloads(it.roundToInt()) },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.inkPrimary,
                        activeTrackColor = palette.actionGreen,
                        inactiveTrackColor = palette.surfaceRecessed,
                    ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Default video quality",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary,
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
                            selected = settings.videoFormat == option,
                            onClick = { viewModel.setVideoFormat(option) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            MagnetSectionHeader(title = "Backup & Restore")
            MagnetButtonPair(
                primaryText = "Export",
                onPrimaryClick = { exportBackupLauncher.launch("magnet-backup.json") },
                secondaryText = "Restore",
                onSecondaryClick = { importBackupLauncher.launch(arrayOf("application/json")) },
                primaryVariant = MagnetButtonVariant.Secondary,
                secondaryVariant = MagnetButtonVariant.Secondary,
                keepOrder = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Spacer(Modifier.height(8.dp))
            MagnetSectionHeader(title = "Browser")
            MagnetButton(
                text = "Clear Browser History",
                onClick = viewModel::clearBrowserHistory,
                variant = MagnetButtonVariant.Secondary,
                fillWidth = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Spacer(Modifier.height(12.dp))
            MagnetSectionHeader(title = "About")
            MagnetListRow(
                title = "Open source licenses",
                subtitle = "Third-party libraries and notices",
                showChevron = true,
                onClick = onOpenLicenses,
            )
            Text(
                text = "Magnet · Pure Kotlin & Jetpack Compose Download Manager",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
