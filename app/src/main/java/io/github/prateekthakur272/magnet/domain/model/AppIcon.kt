package io.github.prateekthakur272.magnet.domain.model

enum class AppIcon(
    val displayName: String,
    val aliasClassName: String,
) {
    GREEN_STICKER(
        displayName = "Green Sticker",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityGreenSticker",
    ),
    AMBER_MAGNET(
        displayName = "Amber Magnet",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityAmberMagnet",
    ),
    PAPER_GREEN(
        displayName = "Paper & Green",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityPaperGreen",
    ),
    DARK_BRUTALIST(
        displayName = "Dark Brutalist",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityDarkBrutalist",
    ),
    MONOGRAM_M(
        displayName = "Monogram M",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityMonogramM",
    ),
    BLUE_PULSE(
        displayName = "Blue Pulse",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityBluePulse",
    ),
    LILAC_RETRO(
        displayName = "Lilac Retro",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityLilacRetro",
    ),
    ORANGE_SIGNAL(
        displayName = "Orange Signal",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityOrangeSignal",
    ),
    BLUEPRINT(
        displayName = "Blueprint",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityBlueprint",
    ),
    RED_BOLT(
        displayName = "Red Bolt",
        aliasClassName = "io.github.prateekthakur272.magnet.MainActivityRedBolt",
    );

    companion object {
        val DEFAULT: AppIcon = GREEN_STICKER
    }
}
