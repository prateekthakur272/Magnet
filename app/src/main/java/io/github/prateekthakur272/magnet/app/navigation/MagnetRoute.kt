package io.github.prateekthakur272.magnet.app.navigation

import kotlinx.serialization.Serializable

sealed interface MagnetRoute {
    // Top-level tabs
    @Serializable
    data object Transfers : MagnetRoute

    @Serializable
    data object Search : MagnetRoute

    @Serializable
    data object Feeds : MagnetRoute

    @Serializable
    data object Browser : MagnetRoute

    @Serializable
    data object Settings : MagnetRoute

    // Secondary screens
    @Serializable
    data class AddDownload(val prefillUrl: String? = null) : MagnetRoute

    @Serializable
    data class DownloadDetail(val downloadId: String) : MagnetRoute

    @Serializable
    data object Licenses : MagnetRoute
}
