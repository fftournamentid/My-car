package com.example.ui.screens.driver

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.navigation.Routes
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface

data class DriverNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val driverNavTabs = listOf(
    DriverNavTab(Routes.DRIVER_TAB_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "driver_nav_home"),
    DriverNavTab(Routes.DRIVER_TAB_BOOKINGS, "Bookings", Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar, "driver_nav_bookings"),
    DriverNavTab(Routes.DRIVER_TAB_SUBSCRIPTION, "Plan", Icons.Filled.CardMembership, Icons.Outlined.CardMembership, "driver_nav_subscription"),
    DriverNavTab(Routes.DRIVER_TAB_EARNINGS, "Earnings", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "driver_nav_earnings"),
    DriverNavTab(Routes.DRIVER_TAB_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "driver_nav_profile")
)

@Composable
fun DriverMainShell(
    selectedTabRoute: String,
    pendingRequestsCount: Int,
    feedbackMessage: String?,
    onClearFeedback: () -> Unit,
    onSelectTab: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onClearFeedback()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = PureWhite,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    driverNavTabs.forEach { tab ->
                        val selected = selectedTabRoute == tab.route
                        val badgeCount = if (tab.route == Routes.DRIVER_TAB_BOOKINGS) pendingRequestsCount else 0
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab.route) },
                            icon = { DriverTabIcon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label, badgeCount) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PrimaryRed,
                                selectedTextColor = PrimaryRed,
                                indicatorColor = SoftRoseSurface,
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    containerColor = LightBlushBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { inner ->
                    Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                        content()
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = LightBlushBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 6.dp
                    ) {
                        driverNavTabs.forEach { tab ->
                            val selected = selectedTabRoute == tab.route
                            val badgeCount = if (tab.route == Routes.DRIVER_TAB_BOOKINGS) pendingRequestsCount else 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab.route) },
                                icon = { DriverTabIcon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label, badgeCount) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrimaryRed,
                                    selectedTextColor = PrimaryRed,
                                    indicatorColor = SoftRoseSurface,
                                    unselectedIconColor = SecondaryText,
                                    unselectedTextColor = SecondaryText
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun DriverTabIcon(icon: ImageVector, label: String, badgeCount: Int) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = PrimaryRed, contentColor = PureWhite) {
                    Text(if (badgeCount > 9) "9+" else "$badgeCount")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
