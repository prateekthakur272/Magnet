package io.github.prateekthakur272.magnet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens

@Composable
fun MagnetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    leadingIcon: ImageVector? = null,
    clearable: Boolean = true,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val palette = MagnetThemeTokens.colors
    var focused by remember { mutableStateOf(false) }
    val hasError = !errorText.isNullOrBlank()
    val borderColor = when {
        hasError -> palette.alertRed
        focused -> palette.inkPrimary
        else -> palette.inkRule
    }
    val borderWidth = if (focused || hasError) 1.5.dp else 1.dp
    val shape = RoundedCornerShape(2.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (hasError) palette.alertRed else palette.inkSecondary
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = palette.inkPrimary
            ),
            cursorBrush = SolidColor(palette.inkPrimary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .background(if (enabled) palette.surfaceCard else palette.surfaceRecessed)
                        .border(BorderStroke(borderWidth, borderColor), shape)
                        .padding(start = 12.dp, end = if (clearable && value.isNotEmpty()) 4.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = palette.inkSecondary
                        )
                        Spacer(Modifier.width(10.dp))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty() && !placeholder.isNullOrBlank()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkMuted
                            )
                        }
                        innerTextField()
                    }

                    if (clearable && value.isNotEmpty() && enabled) {
                        MagnetIconButton(
                            icon = Icons.Sharp.Close,
                            contentDescription = "Clear text",
                            onClick = { onValueChange("") },
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        )

        val message = errorText ?: helperText
        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = if (hasError) palette.alertRed else palette.inkSecondary
            )
        }
    }
}
