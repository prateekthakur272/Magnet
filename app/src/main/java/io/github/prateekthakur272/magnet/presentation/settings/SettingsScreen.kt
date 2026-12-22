package io.github.prateekthakur272.magnet.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.magnet.R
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
import io.github.prateekthakur272.magnet.domain.model.AppIcon
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.engine.util.AppLinks
import io.github.prateekthakur272.magnet.engine.util.FormatUtils
import kotlinx.coroutines.launch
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appVersion = remember(context) { AppLinks.getAppVersion(context) }
    var showDeveloperSheet by remember { mutableStateOf(false) }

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
            MagnetSectionHeader(title = "Appearance")
            HorizontalDivider(thickness = 1.dp, color = palette.inkRule)
            AppIconPicker(
                selectedIcon = settings.appIcon,
                onSelectIcon = viewModel::selectAppIcon,
            )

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
                title = "Developer",
                subtitle = "${AppLinks.VENDOR} · Source, releases & links",
                showChevron = true,
                onClick = { showDeveloperSheet = true },
            )
            MagnetListRow(
                title = "Report an issue",
                subtitle = "Open a pre-filled GitHub issue with device info",
                showChevron = true,
                onClick = {
                    val issueUrl = AppLinks.buildIssueUrl(context)
                    if (!AppLinks.openUrl(context, issueUrl)) {
                        scope.launch { snackbarHostState.showSnackbar("No browser found to report issue") }
                    }
                },
            )
            MagnetListRow(
                title = "Open source licenses",
                subtitle = "Third-party libraries and notices",
                showChevron = true,
                onClick = onOpenLicenses,
            )
            Text(
                text = "Magnet ${appVersion.display} · Pure Kotlin & Jetpack Compose Download Manager",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDeveloperSheet) {
        DeveloperInfoBottomSheet(
            onDismiss = { showDeveloperSheet = false },
            onOpenUrl = { url ->
                if (!AppLinks.openUrl(context, url)) {
                    scope.launch { snackbarHostState.showSnackbar("No app found to open link") }
                }
            },
            onCopyUrl = { url ->
                copyLinkToClipboard(context, url)
                scope.launch { snackbarHostState.showSnackbar("Link copied to clipboard") }
            },
        )
    }
}

@Composable
private fun AppIconPicker(
    selectedIcon: AppIcon,
    onSelectIcon: (AppIcon) -> Unit,
) {
    val palette = MagnetThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "App icon",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.inkPrimary,
            )
            MagnetBadge(
                label = selectedIcon.displayName.uppercase(),
                tone = MagnetBadgeTone.Amber,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIcon.entries.forEach { icon ->
                val isSelected = icon == selectedIcon
                Column(
                    modifier = Modifier
                        .width(78.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onSelectIcon(icon) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(modifier = Modifier.size(64.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.5.dp,
                                    color = if (isSelected) palette.highlightAmber else palette.inkPrimary,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(if (isSelected) 3.dp else 0.dp)
                                .clip(RoundedCornerShape(if (isSelected) 9.dp else 11.dp)),
                        ) {
                            Image(
                                painter = painterResource(id = icon.previewRes()),
                                contentDescription = icon.displayName,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(2.dp)
                                    .size(18.dp)
                                    .background(palette.highlightAmber, RoundedCornerShape(3.dp))
                                    .border(1.dp, palette.inkPrimary, RoundedCornerShape(3.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Sharp.Check,
                                    contentDescription = "Selected",
                                    tint = palette.inkPrimary,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = icon.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) palette.inkPrimary else palette.inkSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Text(
            text = "Only one launcher icon is active at a time. Launcher may take a moment to refresh.",
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkMuted,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@DrawableRes
private fun AppIcon.previewRes(): Int = when (this) {
    AppIcon.GREEN_STICKER -> R.drawable.app_icon_preview_green_sticker
    AppIcon.AMBER_MAGNET -> R.drawable.app_icon_preview_amber_magnet
    AppIcon.PAPER_GREEN -> R.drawable.app_icon_preview_paper_green
    AppIcon.DARK_BRUTALIST -> R.drawable.app_icon_preview_dark_brutalist
    AppIcon.MONOGRAM_M -> R.drawable.app_icon_preview_monogram_m
    AppIcon.BLUE_PULSE -> R.drawable.app_icon_preview_blue_pulse
    AppIcon.LILAC_RETRO -> R.drawable.app_icon_preview_lilac_retro
    AppIcon.ORANGE_SIGNAL -> R.drawable.app_icon_preview_orange_signal
    AppIcon.BLUEPRINT -> R.drawable.app_icon_preview_blueprint
    AppIcon.RED_BOLT -> R.drawable.app_icon_preview_red_bolt
}
