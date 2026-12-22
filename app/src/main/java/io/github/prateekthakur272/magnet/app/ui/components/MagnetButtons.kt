package io.github.prateekthakur272.magnet.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.sharp.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens

enum class MagnetButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Danger
}

enum class MagnetButtonSize {
    Regular,
    Compact
}

@Composable
fun MagnetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MagnetButtonVariant = MagnetButtonVariant.Primary,
    size: MagnetButtonSize = MagnetButtonSize.Regular,
    enabled: Boolean = true,
    loading: Boolean = false,
    fillWidth: Boolean = false,
    showTrailingArrow: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    val palette = MagnetThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "magnet_button_scale"
    )

    val containerColor = when (variant) {
        MagnetButtonVariant.Primary -> if (pressed) palette.actionGreenPressed else palette.actionGreen
        MagnetButtonVariant.Secondary -> if (pressed) palette.surfaceRecessed else palette.canvas
        MagnetButtonVariant.Ghost -> if (pressed) palette.surfaceRecessed else Color.Transparent
        MagnetButtonVariant.Danger -> if (pressed) palette.alertRed.copy(alpha = 0.85f) else palette.alertRed
    }

    val contentColor = when (variant) {
        MagnetButtonVariant.Primary -> palette.onAccent
        MagnetButtonVariant.Secondary -> palette.inkPrimary
        MagnetButtonVariant.Ghost -> palette.inkPrimary
        MagnetButtonVariant.Danger -> Color.White
    }

    val borderStroke = when (variant) {
        MagnetButtonVariant.Secondary -> BorderStroke(1.5.dp, palette.inkPrimary)
        MagnetButtonVariant.Primary,
        MagnetButtonVariant.Ghost,
        MagnetButtonVariant.Danger -> null
    }

    val minHeight = when (size) {
        MagnetButtonSize.Regular -> 52.dp
        MagnetButtonSize.Compact -> 44.dp
    }

    val contentPadding = when (size) {
        MagnetButtonSize.Regular -> PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        MagnetButtonSize.Compact -> PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    }

    val shape = RoundedCornerShape(2.dp)
    val resolvedTrailing = trailingIcon ?: if (showTrailingArrow) Icons.AutoMirrored.Sharp.ArrowForward else null

    Surface(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = minHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = borderStroke,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
            } else {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(),
                    style = if (size == MagnetButtonSize.Regular) {
                        MaterialTheme.typography.labelLarge
                    } else {
                        MaterialTheme.typography.labelMedium.copy(
                            fontWeight = MaterialTheme.typography.labelLarge.fontWeight,
                            letterSpacing = MaterialTheme.typography.labelLarge.letterSpacing
                        )
                    },
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (resolvedTrailing != null) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = resolvedTrailing,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun MagnetIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    containerColor: Color = Color.Transparent,
    tint: Color? = null
) {
    val palette = MagnetThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "magnet_icon_button_scale"
    )
    val shape = RoundedCornerShape(2.dp)
    val resolvedTint = tint ?: palette.inkPrimary
    val resolvedBg = if (pressed) palette.surfaceRecessed else containerColor

    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(resolvedBg)
            .then(
                if (outlined) {
                    Modifier.border(BorderStroke(1.5.dp, palette.inkPrimary), shape)
                } else {
                    Modifier
                }
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = resolvedTint
        )
    }
}

/**
 * Two short actions side-by-side for dialogs and sheets.
 * By default places the primary action on the right and cancel on the left.
 */
@Composable
fun MagnetButtonPair(
    primaryText: String,
    onPrimaryClick: () -> Unit,
    secondaryText: String,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryVariant: MagnetButtonVariant = MagnetButtonVariant.Primary,
    secondaryVariant: MagnetButtonVariant = MagnetButtonVariant.Secondary,
    primaryEnabled: Boolean = true,
    primaryLoading: Boolean = false,
    keepOrder: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (keepOrder) {
            MagnetButton(
                text = primaryText,
                onClick = onPrimaryClick,
                variant = primaryVariant,
                enabled = primaryEnabled,
                loading = primaryLoading,
                fillWidth = true,
                modifier = Modifier.weight(1f)
            )
            MagnetButton(
                text = secondaryText,
                onClick = onSecondaryClick,
                variant = secondaryVariant,
                fillWidth = true,
                modifier = Modifier.weight(1f)
            )
        } else {
            MagnetButton(
                text = secondaryText,
                onClick = onSecondaryClick,
                variant = secondaryVariant,
                fillWidth = true,
                modifier = Modifier.weight(1f)
            )
            MagnetButton(
                text = primaryText,
                onClick = onPrimaryClick,
                variant = primaryVariant,
                enabled = primaryEnabled,
                loading = primaryLoading,
                fillWidth = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
