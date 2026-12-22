package io.github.prateekthakur272.magnet.app.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core light paper & ink palette
val PaperCanvas = Color(0xFFF4F4EE)
val PaperSurface = Color(0xFFEBEBE3)
val PaperWhite = Color(0xFFFAFAF6)
val InkPrimary = Color(0xFF141414)
val InkSecondary = Color(0xFF4A4A46)
val InkMuted = Color(0xFF7A7A73)
val InkRule = Color(0xFFD4D4C9)

// Warm charcoal dark palette
val DarkCanvas = Color(0xFF141412)
val DarkSurface = Color(0xFF1E1E1B)
val DarkElevated = Color(0xFF262622)
val DarkInkPrimary = Color(0xFFF4F4EE)
val DarkInkSecondary = Color(0xFFC7C7BE)
val DarkInkMuted = Color(0xFF8C8C82)
val DarkInkRule = Color(0xFF383832)

// Brand & action colors
val ActionGreen = Color(0xFF5DB86A)
val ActionGreenPressed = Color(0xFF4DA35A)
val HighlightAmber = Color(0xFFF4C542)
val HighlightAmberDark = Color(0xFFE0B02E)

// Playful sticker & semantic accents (use sparingly)
val StickerBlue = Color(0xFF3B82F6)
val StickerLilac = Color(0xFFC084FC)
val StickerOrange = Color(0xFFF58B44)
val AlertRed = Color(0xFFD94A4A)

@Immutable
data class MagnetExtendedColors(
    val canvas: Color,
    val surfaceRecessed: Color,
    val surfaceCard: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inkRule: Color,
    val actionGreen: Color,
    val actionGreenPressed: Color,
    val highlightAmber: Color,
    val highlightAmberDark: Color,
    val stickerBlue: Color,
    val stickerLilac: Color,
    val stickerOrange: Color,
    val alertRed: Color,
    val onAccent: Color = InkPrimary
)

val LightMagnetColors = MagnetExtendedColors(
    canvas = PaperCanvas,
    surfaceRecessed = PaperSurface,
    surfaceCard = PaperWhite,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    inkMuted = InkMuted,
    inkRule = InkRule,
    actionGreen = ActionGreen,
    actionGreenPressed = ActionGreenPressed,
    highlightAmber = HighlightAmber,
    highlightAmberDark = HighlightAmberDark,
    stickerBlue = StickerBlue,
    stickerLilac = StickerLilac,
    stickerOrange = StickerOrange,
    alertRed = AlertRed,
    onAccent = InkPrimary
)

val DarkMagnetColors = MagnetExtendedColors(
    canvas = DarkCanvas,
    surfaceRecessed = DarkSurface,
    surfaceCard = DarkElevated,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    inkMuted = DarkInkMuted,
    inkRule = DarkInkRule,
    actionGreen = ActionGreen,
    actionGreenPressed = ActionGreenPressed,
    highlightAmber = HighlightAmber,
    highlightAmberDark = HighlightAmberDark,
    stickerBlue = StickerBlue,
    stickerLilac = StickerLilac,
    stickerOrange = StickerOrange,
    alertRed = AlertRed,
    onAccent = InkPrimary
)

val LocalMagnetColors = staticCompositionLocalOf { LightMagnetColors }
