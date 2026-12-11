package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.navigation.Routes
import com.example.ui.theme.BorderGray
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryRed
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AdminNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainShell(
    appName: String,
    selectedSectionRoute: String,
    pendingDriversCount: Int,
    pendingInquiriesCount: Int,
    openTicketsCount: Int,
    feedbackMessage: String?,
    onClearFeedback: () -> Unit,
    onSelectSection: (String) -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val navItems = remember(pendingDriversCount, pendingInquiriesCount, openTicketsCount) {
        listOf(
            AdminNavItem(Routes.ADMIN_DASHBOARD, "Dashboard", Icons.Filled.Dashboard),
            AdminNavItem(Routes.ADMIN_CUSTOMERS, "Customers", Icons.Filled.People),
            AdminNavItem(Routes.ADMIN_DRIVERS, "Drivers", Icons.Filled.LocalTaxi, pendingDriversCount),
            AdminNavItem(Routes.ADMIN_VEHICLES, "Vehicles", Icons.Filled.DirectionsCar),
            AdminNavItem(Routes.ADMIN_BOOKINGS, "Bookings", Icons.Filled.ReceiptLong),
            AdminNavItem(Routes.ADMIN_SUBSCRIPTIONS, "Subscriptions", Icons.Filled.CardMembership),
            AdminNavItem(Routes.ADMIN_PAYMENTS, "Payments", Icons.Filled.Payments),
            AdminNavItem(Routes.ADMIN_WHATSAPP, "WhatsApp Inquiries", Icons.Filled.Forum, pendingInquiriesCount),
            AdminNavItem(Routes.ADMIN_SUPPORT, "Support", Icons.Filled.SupportAgent, openTicketsCount),
            AdminNavItem(Routes.ADMIN_NOTIFICATIONS, "Notifications", Icons.Filled.NotificationsActive),
            AdminNavItem(Routes.ADMIN_REPORTS, "Reports", Icons.Filled.Analytics),
            AdminNavItem(Routes.ADMIN_SETTINGS, "Settings", Icons.Filled.Settings)
        )
    }

    val currentItem = navItems.firstOrNull { it.route == selectedSectionRoute } ?: navItems.first()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(feedbackMessage) {
        if (!feedbackMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onClearFeedback()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val drawerContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(PrimaryRed, SecondaryRed, DeepCrimson)))
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = PrimaryRed,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$appName Admin",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Control Center • Demo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.86f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = PureWhite.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "ROLE: ADMIN • RBAC PROTECTED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                navItems.forEach { item ->
                    val selected = item.route == selectedSectionRoute
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = item.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label
                            )
                        },
                        badge = if (item.badgeCount > 0) {
                            {
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) PureWhite else PrimaryRed
                                ) {
                                    Text(
                                        text = item.badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) PrimaryRed else PureWhite,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        } else null,
                        selected = selected,
                        onClick = {
                            onSelectSection(item.route)
                            if (!isExpanded) {
                                scope.launch { drawerState.close() }
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = SoftRoseSurface,
                            selectedIconColor = PrimaryRed,
                            selectedTextColor = PrimaryRed,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = MainText
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("admin_nav_${item.route}")
                    )
                }

                HorizontalDivider(
                    color = BorderGray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Admin Logout", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Admin Logout") },
                    selected = false,
                    onClick = {
                        if (!isExpanded) {
                            scope.launch { drawerState.close() }
                        }
                        onLogout()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedIconColor = SecondaryRed,
                        unselectedTextColor = SecondaryRed
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("admin_drawer_logout")
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        val scaffoldBody: @Composable () -> Unit = {
            Scaffold(
                containerColor = LightBlushBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = currentItem.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MainText
                                )
                                Text(
                                    text = "$appName Administration",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                            }
                        },
                        navigationIcon = {
                            if (!isExpanded) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("admin_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = "Open Admin Navigation",
                                        tint = PrimaryRed
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.testTag("admin_topbar_logout")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Logout Admin",
                                    tint = PrimaryRed
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                    )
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

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        drawerContainerColor = PureWhite,
                        modifier = Modifier.width(276.dp)
                    ) {
                        drawerContent()
                    }
                },
                content = scaffoldBody
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = PureWhite,
                        modifier = Modifier.width(292.dp)
                    ) {
                        drawerContent()
                    }
                },
                content = scaffoldBody
            )
        }
    }
}

// ==================== SHARED ADMIN UI HELPERS ====================

@Composable
fun AdminSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    testTag: String = "admin_search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = PrimaryRed) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = SecondaryText)
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = PrimaryRed,
            unfocusedBorderColor = BorderGray
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun AdminFilterChipRow(
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(options) { option ->
            val selected = option == selectedOption
            FilterChip(
                selected = selected,
                onClick = { onSelect(option) },
                label = {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryRed,
                    selectedLabelColor = PureWhite,
                    containerColor = PureWhite,
                    labelColor = MainText
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = BorderGray,
                    selectedBorderColor = PrimaryRed
                )
            )
        }
    }
}

@Composable
fun AdminStatusBadge(
    label: String,
    bgColor: Color,
    fgColor: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(0.5.dp, fgColor.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

fun formatAdminDate(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))

fun formatAdminDateTime(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ms))
