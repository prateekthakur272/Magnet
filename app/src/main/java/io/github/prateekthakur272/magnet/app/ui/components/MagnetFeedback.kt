package io.github.prateekthakur272.magnet.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.CheckCircle
import androidx.compose.material.icons.sharp.ErrorOutline
import androidx.compose.material.icons.sharp.Info
import androidx.compose.material.icons.sharp.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens

enum class MagnetBannerTone {
    Info,
    Success,
    Warning,
    Error
}

@Composable
fun MagnetBanner(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    tone: MagnetBannerTone = MagnetBannerTone.Info,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionBeside: Boolean = false
) {
    val palette = MagnetThemeTokens.colors
    val accentBg = when (tone) {
        MagnetBannerTone.Info -> palette.stickerBlue.copy(alpha = 0.16f)
        MagnetBannerTone.Success -> palette.actionGreen.copy(alpha = 0.25f)
        MagnetBannerTone.Warning -> palette.highlightAmber.copy(alpha = 0.32f)
        MagnetBannerTone.Error -> palette.alertRed.copy(alpha = 0.16f)
    }
    val icon: ImageVector = when (tone) {
        MagnetBannerTone.Info -> Icons.Sharp.Info
        MagnetBannerTone.Success -> Icons.Sharp.CheckCircle
        MagnetBannerTone.Warning -> Icons.Sharp.WarningAmber
        MagnetBannerTone.Error -> Icons.Sharp.ErrorOutline
    }
    val shape = RoundedCornerShape(2.dp)
    val putActionBeside = actionLabel != null && onActionClick != null && (body.isNullOrBlank() || actionBeside)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accentBg)
            .border(BorderStroke(1.5.dp, palette.inkPrimary), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = palette.inkPrimary
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                if (!body.isNullOrBlank()) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkPrimary
                    )
                }
            }
            if (putActionBeside) {
                Spacer(Modifier.width(10.dp))
                MagnetButton(
                    text = actionLabel!!,
                    onClick = onActionClick!!,
                    variant = MagnetButtonVariant.Secondary,
                    size = MagnetButtonSize.Compact
                )
            }
        }

        if (actionLabel != null && onActionClick != null && !putActionBeside) {
            MagnetButton(
                text = actionLabel,
                onClick = onActionClick,
                variant = MagnetButtonVariant.Secondary,
                size = MagnetButtonSize.Compact
            )
        }
    }
}

@Composable
fun MagnetEmptyBlock(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    stickerColor: Color? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val palette = MagnetThemeTokens.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .rotate(-6f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(stickerColor ?: palette.highlightAmber)
                    .border(BorderStroke(2.dp, palette.inkPrimary), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = palette.onAccent
                )
            }
        }

        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.headlineSmall,
            color = palette.inkPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center
        )

        if (actionLabel != null && onActionClick != null) {
            Spacer(Modifier.height(4.dp))
            MagnetButton(
                text = actionLabel,
                onClick = onActionClick,
                variant = MagnetButtonVariant.Primary,
                showTrailingArrow = true
            )
        }
    }
}

enum class MagnetProgressTone {
    Active,
    Paused,
    Complete,
    Error
}

@Composable
fun MagnetProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    tone: MagnetProgressTone = MagnetProgressTone.Active,
    height: Dp = 8.dp,
    outlined: Boolean = true
) {
    val palette = MagnetThemeTokens.colors
    val clamped by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 180),
        label = "magnet_progress"
    )
    val fillColor = when (tone) {
        MagnetProgressTone.Active -> palette.actionGreen
        MagnetProgressTone.Complete -> palette.actionGreen
        MagnetProgressTone.Paused -> palette.highlightAmber
        MagnetProgressTone.Error -> palette.alertRed
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.surfaceRecessed)
            .then(
                if (outlined) {
                    Modifier.border(BorderStroke(1.dp, palette.inkPrimary))
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .background(fillColor)
        )
    }
}
