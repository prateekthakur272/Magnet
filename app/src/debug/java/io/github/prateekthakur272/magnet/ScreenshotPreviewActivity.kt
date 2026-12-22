package io.github.prateekthakur272.magnet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Add
import androidx.compose.material.icons.sharp.Delete
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Link
import androidx.compose.material.icons.sharp.Pause
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material.icons.sharp.Refresh
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material.icons.sharp.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.prateekthakur272.magnet.app.navigation.TopLevelDestination
import io.github.prateekthakur272.magnet.app.theme.MagnetTheme
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonPair
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetChip
import io.github.prateekthakur272.magnet.app.ui.components.MagnetIconButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressBar
import io.github.prateekthakur272.magnet.app.ui.components.MagnetProgressTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSectionHeader
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentOption
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSegmentedControl
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetToggle
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar

class ScreenshotPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val screen = intent?.getStringExtra("screen") ?: "transfers"
        val dark = intent?.getBooleanExtra("dark", false) ?: false

        setContent {
            MagnetTheme(darkTheme = dark) {
                when (screen) {
                    "transfers" -> PreviewTransfers()
                    "detail" -> PreviewDetail()
                    "add" -> PreviewAdd()
                    "search" -> PreviewSearch()
                    "feeds" -> PreviewFeeds()
                    "settings" -> PreviewSettings()
                    "licenses" -> PreviewLicenses()
                    else -> PreviewTransfers()
                }
            }
        }
    }
}

@Composable
private fun PreviewShell(
    activeTab: TopLevelDestination?,
    topBar: @Composable () -> Unit,
    bottomActions: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val palette = MagnetThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding(),
    ) {
        topBar()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            content()
        }
        if (bottomActions != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                bottomActions()
            }
        } else if (activeTab != null) {
            PreviewBottomBar(activeTab)
        }
    }
}

@Composable
private fun PreviewBottomBar(active: TopLevelDestination) {
    val palette = MagnetThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = 1.5.dp, color = palette.inkPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopLevelDestination.entries.forEach { dest ->
                val selected = dest == active
                val shape = RoundedCornerShape(2.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(shape)
                            .background(if (selected) palette.highlightAmber else Color.Transparent)
                            .then(
                                if (selected) {
                                    Modifier.border(BorderStroke(1.dp, palette.inkPrimary), shape)
                                } else {
                                    Modifier
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label,
                            modifier = Modifier.size(18.dp),
                            tint = if (selected) palette.onAccent else palette.inkSecondary,
                        )
                    }
                    Text(
                        text = dest.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) palette.inkPrimary else palette.inkSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewTransfers() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = TopLevelDestination.TRANSFERS,
        topBar = {
            MagnetTopBar(
                title = "Transfers",
                subtitle = "2 active · 18.7 MB/s",
                actions = {
                    MagnetIconButton(
                        icon = Icons.Sharp.Pause,
                        contentDescription = "Pause all",
                        onClick = {},
                        outlined = true,
                    )
                    MagnetIconButton(
                        icon = Icons.Sharp.Add,
                        contentDescription = "Add download",
                        onClick = {},
                        outlined = true,
                        containerColor = palette.actionGreen,
                        tint = palette.onAccent,
                    )
                },
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.highlightAmber)
                    .border(BorderStroke(1.dp, palette.inkPrimary))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("2 ACTIVE TRANSFERS", style = MaterialTheme.typography.labelSmall, color = palette.onAccent)
                Text("18.7 MB/S", style = MaterialTheme.typography.labelSmall, color = palette.onAccent)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MagnetChip("All", selected = true, onClick = {})
                MagnetChip("Active", selected = false, onClick = {})
                MagnetChip("Paused", selected = false, onClick = {})
                MagnetChip("Done", selected = false, onClick = {})
                MagnetChip("Errors", selected = false, onClick = {})
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SampleTransferCard(
                    title = "ubuntu-24.04.1-desktop-amd64.iso",
                    meta = "3.7 GB / 5.8 GB · 12.4 MB/s · 02:51 · 64%",
                    badge = "ACTIVE",
                    tone = MagnetBadgeTone.Green,
                    progress = 0.64f,
                    progressTone = MagnetProgressTone.Active,
                    active = true,
                    paused = false,
                )
                SampleTransferCard(
                    title = "blender-4.3.0-linux-x64.tar.xz",
                    meta = "242 MB / 356 MB · 6.3 MB/s · 00:18 · 68%",
                    badge = "ACTIVE",
                    tone = MagnetBadgeTone.Green,
                    progress = 0.68f,
                    progressTone = MagnetProgressTone.Active,
                    active = true,
                    paused = false,
                )
                SampleTransferCard(
                    title = "big-buck-bunny-1080p.mp4",
                    meta = "140 MB / 355 MB · 39% · wifi only",
                    badge = "PAUSED",
                    tone = MagnetBadgeTone.Amber,
                    progress = 0.39f,
                    progressTone = MagnetProgressTone.Paused,
                    active = false,
                    paused = true,
                )
                SampleTransferCard(
                    title = "android-commandlinetools-mac.zip",
                    meta = "153 MB / 153 MB · 100%",
                    badge = "DONE",
                    tone = MagnetBadgeTone.Green,
                    progress = null,
                    progressTone = MagnetProgressTone.Complete,
                    active = false,
                    paused = false,
                )
                SampleTransferCard(
                    title = "archive-mirror-2026-12.tar.gz",
                    meta = "88 MB / 412 MB · connection reset",
                    badge = "ERROR",
                    tone = MagnetBadgeTone.Red,
                    progress = 0.21f,
                    progressTone = MagnetProgressTone.Error,
                    active = false,
                    paused = true,
                )
            }
        }
    }
}

@Composable
private fun SampleTransferCard(
    title: String,
    meta: String,
    badge: String,
    tone: MagnetBadgeTone,
    progress: Float?,
    progressTone: MagnetProgressTone,
    active: Boolean,
    paused: Boolean,
) {
    val palette = MagnetThemeTokens.colors
    MagnetCard(
        borderColor = if (active) palette.inkPrimary else palette.inkRule,
        borderWidth = if (active) 1.5.dp else 1.dp,
        contentPadding = PaddingValues(14.dp),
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
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    MagnetBadge(label = badge, tone = tone)
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (badge == "ERROR") palette.alertRed else palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badge != "DONE") {
                MagnetIconButton(
                    icon = if (paused) Icons.Sharp.PlayArrow else Icons.Sharp.Pause,
                    contentDescription = "Toggle",
                    onClick = {},
                )
            }
            MagnetIconButton(
                icon = Icons.Sharp.Delete,
                contentDescription = "Remove",
                onClick = {},
                tint = palette.inkSecondary,
            )
        }
        if (progress != null) {
            Spacer(Modifier.height(10.dp))
            MagnetProgressBar(progress = progress, tone = progressTone, height = 8.dp)
        }
    }
}

@Composable
private fun PreviewDetail() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = null,
        topBar = {
            MagnetTopBar(
                title = "Details",
                subtitle = "ubuntu-24.04.1-desktop-amd64.iso",
                onBackClick = {},
            )
        },
        bottomActions = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MagnetButton(
                    text = "Pause",
                    onClick = {},
                    variant = MagnetButtonVariant.Secondary,
                    fillWidth = true,
                    modifier = Modifier.weight(1f),
                )
                MagnetButton(
                    text = "Remove",
                    onClick = {},
                    variant = MagnetButtonVariant.Danger,
                    fillWidth = true,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
                    Text("64%", style = MaterialTheme.typography.displaySmall, color = palette.inkPrimary)
                    MagnetBadge("DOWNLOADING", tone = MagnetBadgeTone.Green)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "ubuntu-24.04.1-desktop-amd64.iso",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary,
                )
                Spacer(Modifier.height(12.dp))
                MagnetProgressBar(progress = 0.64f, tone = MagnetProgressTone.Active, height = 12.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "3.7 GB / 5.8 GB · 12.4 MB/s · ETA 02:51",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                )
            }
            MagnetSectionHeader("Metadata")
            MagnetListRow(title = "Kind", value = "HTTP")
            MagnetListRow(title = "Status", value = "DOWNLOADING")
            MagnetListRow(title = "Downloaded", value = "3.7 GB / 5.8 GB")
            MagnetListRow(
                title = "Source URL",
                subtitle = "https://releases.ubuntu.com/24.04/ubuntu-24.04.1-desktop-amd64.iso",
                showDivider = false,
            )
        }
    }
}

@Composable
private fun PreviewAdd() {
    PreviewShell(
        activeTab = null,
        topBar = {
            MagnetTopBar(
                title = "Add Download",
                subtitle = "direct link, magnet, or video",
                onBackClick = {},
            )
        },
        bottomActions = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                MagnetButton(
                    text = "Add to Queue",
                    onClick = {},
                    variant = MagnetButtonVariant.Primary,
                    fillWidth = true,
                    showTrailingArrow = true,
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            MagnetTextField(
                value = "https://releases.ubuntu.com/24.04/ubuntu-24.04.1-desktop-amd64.iso",
                onValueChange = {},
                label = "URL or Magnet Link",
                leadingIcon = Icons.Sharp.Link,
            )
            MagnetTextField(
                value = "Ubuntu 24.04 Desktop ISO",
                onValueChange = {},
                label = "Title (Optional)",
                leadingIcon = Icons.Sharp.Title,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MagnetSectionHeader("Download Kind", contentPadding = PaddingValues(0.dp))
                MagnetSegmentedControl(
                    options = listOf(
                        MagnetSegmentOption("HTTP", "HTTP"),
                        MagnetSegmentOption("TORRENT", "TORRENT"),
                        MagnetSegmentOption("VIDEO", "VIDEO"),
                    ),
                    selectedValue = "HTTP",
                    onValueSelected = {},
                )
            }
        }
    }
}

@Composable
private fun PreviewSearch() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = TopLevelDestination.SEARCH,
        topBar = {
            MagnetTopBar(title = "Search", subtitle = "sources: Archive, Gutenberg, LinuxISO")
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MagnetTextField(
                    value = "ubuntu 24.04",
                    onValueChange = {},
                    leadingIcon = Icons.Sharp.Search,
                    modifier = Modifier.weight(1f),
                )
                MagnetIconButton(
                    icon = Icons.Sharp.Search,
                    contentDescription = "Search",
                    onClick = {},
                    outlined = true,
                    containerColor = palette.actionGreen,
                    tint = palette.onAccent,
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                listOf(
                    Triple("Ubuntu 24.04.1 LTS Desktop (amd64)", "LinuxISO", "5.8 GB · 412 seeds"),
                    Triple("Ubuntu 24.04.1 Server ISO (arm64)", "LinuxISO", "2.6 GB · 189 seeds"),
                    Triple("Ubuntu 24.04 Release Notes Archive", "Archive", "48 MB · 24 seeds"),
                ).forEach { (title, src, meta) ->
                    MagnetCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MagnetBadge(src, tone = MagnetBadgeTone.Lilac)
                                    Text(meta, style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                                }
                            }
                            MagnetIconButton(
                                icon = Icons.Sharp.Download,
                                contentDescription = "Download",
                                onClick = {},
                                outlined = true,
                                containerColor = palette.actionGreen,
                                tint = palette.onAccent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewFeeds() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = TopLevelDestination.FEEDS,
        topBar = {
            MagnetTopBar(
                title = "Feeds",
                subtitle = "background sync every 6h",
                actions = {
                    MagnetIconButton(
                        icon = Icons.Sharp.Refresh,
                        contentDescription = "Refresh",
                        onClick = {},
                        outlined = true,
                    )
                    MagnetIconButton(
                        icon = Icons.Sharp.Add,
                        contentDescription = "Add RSS feed",
                        onClick = {},
                        outlined = true,
                        containerColor = palette.actionGreen,
                        tint = palette.onAccent,
                    )
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MagnetSectionHeader("Subscriptions (2)", contentPadding = PaddingValues(0.dp))
            MagnetCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Linux Distro Releases", style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                        Text("https://distrowatch.com/news/dwd.xml", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    MagnetToggle(checked = true, onCheckedChange = {}, contentDescription = "Toggle")
                }
            }
            MagnetCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Open Source Audio Archive", style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                        Text("https://archive.org/services/collection-rss.php", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    MagnetToggle(checked = true, onCheckedChange = {}, contentDescription = "Toggle")
                }
            }
            MagnetSectionHeader("Latest Items (3)", contentPadding = PaddingValues(top = 8.dp))
            listOf(
                Triple("Fedora 41 Workstation Live ISO", "LINUX", "2.4 GB · 2h ago"),
                Triple("Debian 12.8 Netinst Release", "LINUX", "632 MB · 1d ago"),
                Triple("Blender Studio Open Movie Pack", "ARCHIVE", "1.1 GB · 2d ago"),
            ).forEach { (title, badge, meta) ->
                MagnetCard(contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                MagnetBadge(badge, tone = MagnetBadgeTone.Amber)
                                Text(meta, style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                            }
                        }
                        MagnetIconButton(
                            icon = Icons.Sharp.Download,
                            contentDescription = "Download",
                            onClick = {},
                            outlined = true,
                            containerColor = palette.actionGreen,
                            tint = palette.onAccent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSettings() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = TopLevelDestination.SETTINGS,
        topBar = {
            MagnetTopBar(title = "Settings", subtitle = "governance, backup, browser")
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MagnetCard(borderColor = palette.inkPrimary, borderWidth = 1.5.dp, contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("DEVICE STATUS", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        MagnetBadge("WI-FI", tone = MagnetBadgeTone.Green)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Charging: Yes · Free: 128.4 GB", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                }
                MagnetCard(contentPadding = PaddingValues(14.dp)) {
                    Text("DOWNLOAD STATS", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("Completed: 18 · Active: 2 · Errors: 0", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                    Text("Total downloaded: 24.6 GB", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                }
            }
            MagnetSectionHeader("Downloads")
            HorizontalDivider(thickness = 1.dp, color = palette.inkRule)
            MagnetListRow(title = "Wi-Fi only", trailing = { MagnetToggle(true, {}, "Wi-Fi only") })
            MagnetListRow(title = "Charging only", trailing = { MagnetToggle(false, {}, "Charging only") })
            MagnetListRow(title = "Auto-resume after restart", trailing = { MagnetToggle(true, {}, "Auto-resume") })
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Max concurrent downloads", style = MaterialTheme.typography.bodyLarge, color = palette.inkPrimary)
                    MagnetBadge("4", tone = MagnetBadgeTone.Amber)
                }
                Slider(
                    value = 4f,
                    onValueChange = {},
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.inkPrimary,
                        activeTrackColor = palette.actionGreen,
                        inactiveTrackColor = palette.surfaceRecessed,
                    ),
                )
            }
            MagnetSectionHeader("Backup & Restore")
            MagnetButtonPair(
                primaryText = "Export",
                onPrimaryClick = {},
                secondaryText = "Restore",
                onSecondaryClick = {},
                primaryVariant = MagnetButtonVariant.Secondary,
                secondaryVariant = MagnetButtonVariant.Secondary,
                keepOrder = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            MagnetSectionHeader("About")
            MagnetListRow(title = "Open source licenses", subtitle = "Third-party libraries and notices", showChevron = true, onClick = {})
        }
    }
}

@Composable
private fun PreviewLicenses() {
    val palette = MagnetThemeTokens.colors
    PreviewShell(
        activeTab = null,
        topBar = {
            MagnetTopBar(title = "Open Source Licenses", subtitle = "15 third-party notices", onBackClick = {})
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MagnetTextField(
                value = "",
                onValueChange = {},
                placeholder = "Filter libraries or license...",
                leadingIcon = Icons.Sharp.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            listOf(
                Triple("AndroidX Activity Compose", "The Android Open Source Project · v1.13.1", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("AndroidX Core KTX", "The Android Open Source Project · v1.20.0", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("AndroidX DataStore", "The Android Open Source Project · v1.3.0", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("Dagger Hilt", "Google LLC · v2.59.2", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("Jetpack Compose & Material 3", "The Android Open Source Project · v2026.02.01", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("libtorrent (Rasterbar)", "Arvid Norberg · v2.0.x", "BSD-3" to MagnetBadgeTone.Blue),
                Triple("libtorrent4j", "libtorrent4j contributors · v2.1.0-35", "MIT" to MagnetBadgeTone.Green),
                Triple("OkHttp", "Square, Inc. · v4.12.0", "APACHE 2.0" to MagnetBadgeTone.Neutral),
                Triple("youtubedl-android", "junkfood02 & yausername · v0.18.1", "GPL-3.0" to MagnetBadgeTone.Amber),
            ).forEach { (name, sub, badge) ->
                MagnetListRow(
                    title = name,
                    subtitle = sub,
                    onClick = {},
                    trailing = { MagnetBadge(badge.first, tone = badge.second) },
                )
            }
        }
    }
}
