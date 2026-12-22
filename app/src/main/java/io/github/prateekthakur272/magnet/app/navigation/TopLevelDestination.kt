package io.github.prateekthakur272.magnet.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Public
import androidx.compose.material.icons.sharp.RssFeed
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: MagnetRoute,
    val label: String,
    val icon: ImageVector,
) {
    TRANSFERS(
        route = MagnetRoute.Transfers,
        label = "Transfers",
        icon = Icons.Sharp.Download,
    ),
    SEARCH(
        route = MagnetRoute.Search,
        label = "Search",
        icon = Icons.Sharp.Search,
    ),
    FEEDS(
        route = MagnetRoute.Feeds,
        label = "Feeds",
        icon = Icons.Sharp.RssFeed,
    ),
    BROWSER(
        route = MagnetRoute.Browser,
        label = "Browser",
        icon = Icons.Sharp.Public,
    ),
    SETTINGS(
        route = MagnetRoute.Settings,
        label = "Settings",
        icon = Icons.Sharp.Settings,
    ),
}
