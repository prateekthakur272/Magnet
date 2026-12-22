package io.github.prateekthakur272.magnet.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.presentation.add.AddDownloadScreen
import io.github.prateekthakur272.magnet.presentation.browser.BrowserScreen
import io.github.prateekthakur272.magnet.presentation.detail.DownloadDetailScreen
import io.github.prateekthakur272.magnet.presentation.feeds.FeedsScreen
import io.github.prateekthakur272.magnet.presentation.search.SearchScreen
import io.github.prateekthakur272.magnet.presentation.settings.OpenSourceLicensesScreen
import io.github.prateekthakur272.magnet.presentation.settings.SettingsScreen
import io.github.prateekthakur272.magnet.presentation.transfers.TransfersScreen

@Composable
fun MagnetNavHost(
    incomingLink: String? = null,
    onIncomingLinkConsumed: () -> Unit = {},
    openDownloadId: String? = null,
    onOpenDownloadIdConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = MagnetThemeTokens.colors
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    LaunchedEffect(incomingLink) {
        val link = incomingLink ?: return@LaunchedEffect
        navController.navigate(MagnetRoute.AddDownload(prefillUrl = link)) {
            launchSingleTop = true
        }
        onIncomingLinkConsumed()
    }

    LaunchedEffect(openDownloadId) {
        val id = openDownloadId ?: return@LaunchedEffect
        navController.navigate(MagnetRoute.DownloadDetail(id)) {
            launchSingleTop = true
        }
        onOpenDownloadIdConsumed()
    }

    val showBottomBar = TopLevelDestination.entries.any { destination ->
        currentDestination?.hierarchy?.any { it.hasRoute(destination.route::class) } == true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        bottomBar = {
            if (showBottomBar) {
                MagnetBottomBar(
                    destinations = TopLevelDestination.entries,
                    isSelected = { destination ->
                        currentDestination?.hierarchy?.any {
                            it.hasRoute(destination.route::class)
                        } == true
                    },
                    onSelect = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MagnetRoute.Transfers,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<MagnetRoute.Transfers> {
                TransfersScreen(
                    onAddClick = { navController.navigate(MagnetRoute.AddDownload()) },
                    onAddLinkClick = { link ->
                        navController.navigate(MagnetRoute.AddDownload(prefillUrl = link))
                    },
                    onDownloadClick = { id -> navController.navigate(MagnetRoute.DownloadDetail(id)) },
                )
            }
            composable<MagnetRoute.Search> {
                SearchScreen()
            }
            composable<MagnetRoute.Feeds> {
                FeedsScreen()
            }
            composable<MagnetRoute.Browser> {
                BrowserScreen()
            }
            composable<MagnetRoute.Settings> {
                SettingsScreen(
                    onOpenLicenses = { navController.navigate(MagnetRoute.Licenses) },
                )
            }
            composable<MagnetRoute.Licenses> {
                OpenSourceLicensesScreen(
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable<MagnetRoute.AddDownload> {
                AddDownloadScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onDownloadAdded = { id ->
                        navController.navigate(MagnetRoute.DownloadDetail(id)) {
                            popUpTo<MagnetRoute.AddDownload> { inclusive = true }
                        }
                    },
                )
            }
            composable<MagnetRoute.DownloadDetail> {
                DownloadDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun MagnetBottomBar(
    destinations: List<TopLevelDestination>,
    isSelected: (TopLevelDestination) -> Boolean,
    onSelect: (TopLevelDestination) -> Unit,
) {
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
            destinations.forEach { destination ->
                val selected = isSelected(destination)
                val shape = RoundedCornerShape(2.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .clickable { onSelect(destination) }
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
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            modifier = Modifier.size(18.dp),
                            tint = if (selected) palette.onAccent else palette.inkSecondary,
                        )
                    }
                    Text(
                        text = destination.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) palette.inkPrimary else palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
