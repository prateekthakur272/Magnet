package io.github.prateekthakur272.magnet.presentation.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Apps
import androidx.compose.material.icons.sharp.BugReport
import androidx.compose.material.icons.sharp.Code
import androidx.compose.material.icons.sharp.ContentCopy
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Favorite
import androidx.compose.material.icons.sharp.NorthEast
import androidx.compose.material.icons.sharp.OpenInNew
import androidx.compose.material.icons.sharp.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButton
import io.github.prateekthakur272.magnet.app.ui.components.MagnetButtonVariant
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSheet
import io.github.prateekthakur272.magnet.engine.util.AppLinks

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperInfoBottomSheet(
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit,
) {
    MagnetSheet(
        title = "Developer",
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            DeveloperInfoSection(
                onOpenUrl = onOpenUrl,
                onCopyUrl = onCopyUrl,
                modifier = Modifier.padding(top = 8.dp),
            )
            MagnetButton(
                text = "Close",
                onClick = onDismiss,
                variant = MagnetButtonVariant.Primary,
                fillWidth = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperInfoSection(
    onOpenUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MagnetThemeTokens.colors
    val context = LocalContext.current
    val version = remember(context) { AppLinks.getAppVersion(context) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Author & Project Hero Card
        MagnetCard(
            borderColor = palette.inkPrimary,
            borderWidth = 1.5.dp,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(palette.surfaceRecessed, RoundedCornerShape(4.dp))
                        .border(1.5.dp, palette.inkPrimary, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Sharp.Code,
                        contentDescription = null,
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = AppLinks.VENDOR.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Developer of ${AppLinks.APP_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette.highlightAmber)
                            .border(1.dp, palette.inkPrimary, RoundedCornerShape(2.dp))
                            .clickable { onOpenUrl(AppLinks.DEVELOPER_URL) }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = AppLinks.HANDLE,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.inkPrimary,
                            )
                            Icon(
                                imageVector = Icons.Sharp.NorthEast,
                                contentDescription = "Open GitHub profile",
                                tint = palette.inkPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MagnetBadge(label = "PUBLIC REPO", tone = MagnetBadgeTone.Green)
                MagnetBadge(label = version.display.uppercase(), tone = MagnetBadgeTone.Amber)
                MagnetBadge(label = "KOTLIN / COMPOSE", tone = MagnetBadgeTone.Blue)
                MagnetBadge(label = "OPEN SOURCE", tone = MagnetBadgeTone.Neutral)
            }
        }

        // 2. Quick Actions 2x2 Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DeveloperActionTile(
                icon = Icons.Sharp.Code,
                title = "SOURCE CODE",
                subtitle = "Browse repo",
                onClick = { onOpenUrl(AppLinks.REPOSITORY) },
                modifier = Modifier.weight(1f),
            )
            DeveloperActionTile(
                icon = Icons.Sharp.Star,
                title = "STAR REPO",
                subtitle = "Show support",
                onClick = { onOpenUrl(AppLinks.REPOSITORY) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DeveloperActionTile(
                icon = Icons.Sharp.Download,
                title = "RELEASES",
                subtitle = "Notes & APKs",
                onClick = { onOpenUrl(AppLinks.RELEASES_URL) },
                modifier = Modifier.weight(1f),
            )
            DeveloperActionTile(
                icon = Icons.Sharp.BugReport,
                title = "REPORT ISSUE",
                subtitle = "Bugs & ideas",
                onClick = { onOpenUrl(AppLinks.buildIssueUrl(context)) },
                modifier = Modifier.weight(1f),
            )
        }

        // 3. Explore More Apps Link Card
        MagnetCard(
            contentPadding = PaddingValues(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Sharp.Apps,
                    contentDescription = null,
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "EXPLORE MORE APPS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.inkSecondary,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceRecessed, RoundedCornerShape(2.dp))
                    .border(1.dp, palette.inkRule, RoundedCornerShape(2.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = AppLinks.MORE_APPS_URL,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Sharp.ContentCopy,
                    contentDescription = "Copy URL",
                    tint = palette.inkPrimary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onCopyUrl(AppLinks.MORE_APPS_URL) },
                )
                Icon(
                    imageVector = Icons.Sharp.OpenInNew,
                    contentDescription = "Open URL",
                    tint = palette.inkPrimary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onOpenUrl(AppLinks.MORE_APPS_URL) },
                )
            }
        }

        // 4. Open-source Community Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surfaceRecessed, RoundedCornerShape(2.dp))
                .border(1.dp, palette.inkRule, RoundedCornerShape(2.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Sharp.Favorite,
                contentDescription = null,
                tint = palette.alertRed,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "${AppLinks.APP_NAME} is built in the open. Bug reports, ideas and pull requests are welcome on GitHub.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
            )
        }
    }
}

@Composable
private fun DeveloperActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MagnetThemeTokens.colors
    Row(
        modifier = modifier
            .background(palette.surfaceCard, RoundedCornerShape(4.dp))
            .border(1.5.dp, palette.inkPrimary, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(palette.surfaceRecessed, RoundedCornerShape(2.dp))
                .border(1.dp, palette.inkRule, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.inkPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    imageVector = Icons.Sharp.NorthEast,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(10.dp),
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun copyLinkToClipboard(context: Context, url: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("URL", url))
}
