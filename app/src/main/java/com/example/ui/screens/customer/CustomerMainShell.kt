package com.example.ui.screens.customer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

data class CustomerNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val customerNavTabs = listOf(
    CustomerNavTab(Routes.TAB_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    CustomerNavTab(Routes.TAB_BOOKINGS, "Bookings", Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar, "nav_tab_bookings"),
    CustomerNavTab(Routes.TAB_CHAT, "Chat", Icons.Filled.Chat, Icons.Outlined.ChatBubbleOutline, "nav_tab_chat"),
    CustomerNavTab(Routes.TAB_NOTIFICATIONS, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_tab_notifications"),
    CustomerNavTab(Routes.TAB_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
)

@Composable
fun CustomerMainShell(
    selectedTabRoute: String,
    unreadMessagesCount: Int,
    unreadNotificationsCount: Int,
    onSelectTab: (String) -> Unit,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = PureWhite,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    customerNavTabs.forEach { tab ->
                        val selected = selectedTabRoute == tab.route
                        val badgeCount = when (tab.route) {
                            Routes.TAB_CHAT -> unreadMessagesCount
                            Routes.TAB_NOTIFICATIONS -> unreadNotificationsCount
                            else -> 0
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab.route) },
                            icon = {
                                NavTabIcon(
                                    icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    label = tab.label,
                                    badgeCount = badgeCount
                                )
                            },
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
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    content()
                }
            }
        } else {
            Scaffold(
                containerColor = LightBlushBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 6.dp
                    ) {
                        customerNavTabs.forEach { tab ->
                            val selected = selectedTabRoute == tab.route
                            val badgeCount = when (tab.route) {
                                Routes.TAB_CHAT -> unreadMessagesCount
                                Routes.TAB_NOTIFICATIONS -> unreadNotificationsCount
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab.route) },
                                icon = {
                                    NavTabIcon(
                                        icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        label = tab.label,
                                        badgeCount = badgeCount
                                    )
                                },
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
private fun NavTabIcon(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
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
