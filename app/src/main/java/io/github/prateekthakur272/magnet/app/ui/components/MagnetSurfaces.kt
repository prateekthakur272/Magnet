package io.github.prateekthakur272.magnet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.sharp.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens

@Composable
fun MagnetCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MagnetThemeTokens.colors
    val shape = RoundedCornerShape(2.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor ?: palette.surfaceCard,
        contentColor = palette.inkPrimary,
        border = BorderStroke(borderWidth, borderColor ?: palette.inkRule),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun MagnetSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val palette = MagnetThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

enum class MagnetBadgeTone {
    Amber,
    Green,
    Blue,
    Lilac,
    Orange,
    Red,
    Neutral
}

@Composable
fun MagnetBadge(
    label: String,
    modifier: Modifier = Modifier,
    tone: MagnetBadgeTone = MagnetBadgeTone.Amber,
    outlined: Boolean = true
) {
    val palette = MagnetThemeTokens.colors
    val bgColor = when (tone) {
        MagnetBadgeTone.Amber -> palette.highlightAmber
        MagnetBadgeTone.Green -> palette.actionGreen
        MagnetBadgeTone.Blue -> palette.stickerBlue
        MagnetBadgeTone.Lilac -> palette.stickerLilac
        MagnetBadgeTone.Orange -> palette.stickerOrange
        MagnetBadgeTone.Red -> palette.alertRed
        MagnetBadgeTone.Neutral -> palette.surfaceRecessed
    }
    val textColor = when (tone) {
        MagnetBadgeTone.Blue,
        MagnetBadgeTone.Red -> Color.White
        MagnetBadgeTone.Neutral -> palette.inkPrimary
        else -> palette.onAccent
    }
    val shape = RoundedCornerShape(2.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .then(
                if (outlined) {
                    Modifier.border(BorderStroke(1.dp, palette.inkPrimary), shape)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Full-bleed horizontal amber film-strip accent band inspired by the reference UI.
 * Ideal for onboarding headers, feature highlights, or active summary strips.
 */
@Composable
fun MagnetAccentStrip(
    label: String,
    modifier: Modifier = Modifier,
    frames: Int = 4,
    stripColor: Color? = null,
    showPerforations: Boolean = true
) {
    val palette = MagnetThemeTokens.colors
    val frameColor = stripColor ?: palette.highlightAmber
    val holeColor = palette.canvas

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(holeColor),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(frames.coerceAtLeast(1)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .background(frameColor)
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showPerforations) {
                    PerforationRow(holeColor = holeColor)
                }
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onAccent,
                    maxLines = 1
                )
                if (showPerforations) {
                    PerforationRow(holeColor = holeColor)
                }
            }
        }
    }
}

@Composable
fun MagnetTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    applyStatusBarPadding: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val palette = MagnetThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = if (onBackClick != null) 4.dp else 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                MagnetIconButton(
                    icon = Icons.AutoMirrored.Sharp.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick
                )
                Spacer(Modifier.width(4.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
        HorizontalDivider(thickness = 1.5.dp, color = palette.inkPrimary)
    }
}

@Composable
private fun PerforationRow(holeColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(holeColor)
            )
        }
    }
}
