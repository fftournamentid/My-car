package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminDashboardStats
import com.example.navigation.Routes
import com.example.ui.components.RedRouteCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.BorderGray
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueLight
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryRed
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenLight
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberLight

@Composable
fun AdminDashboardScreen(
    stats: AdminDashboardStats,
    pendingInquiriesCount: Int,
    openTicketsCount: Int,
    onNavigateSection: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground)
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Revenue Executive Hero Banner (Total, Monthly, Quarterly Revenue)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(PrimaryRed, SecondaryRed, DeepCrimson)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "TOTAL REVENUE (SIMULATED)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatCurrency(stats.totalRevenue),
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.padding(12.dp).size(26.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RevenueSubPill(
                                label = "Monthly Revenue",
                                amount = formatCurrency(stats.monthlyRevenue),
                                modifier = Modifier.weight(1f)
                            )
                            RevenueSubPill(
                                label = "Quarterly Revenue",
                                amount = formatCurrency(stats.quarterlyRevenue),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Users & Fleet Overview (Customers, Drivers, Verified, Pending Approvals, Vehicles)
        item {
            Text(
                text = "Users & Fleet Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    title = "Total Customers",
                    value = stats.totalCustomers.toString(),
                    icon = Icons.Filled.People,
                    accent = InfoBlue,
                    bgAccent = InfoBlueLight,
                    onClick = { onNavigateSection(Routes.ADMIN_CUSTOMERS) },
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    title = "Total Drivers",
                    value = stats.totalDrivers.toString(),
                    icon = Icons.Filled.LocalTaxi,
                    accent = PrimaryRed,
                    bgAccent = SoftRoseSurface,
                    onClick = { onNavigateSection(Routes.ADMIN_DRIVERS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    title = "Verified Drivers",
                    value = stats.verifiedDrivers.toString(),
                    icon = Icons.Filled.VerifiedUser,
                    accent = SuccessGreen,
                    bgAccent = SuccessGreenLight,
                    onClick = { onNavigateSection(Routes.ADMIN_DRIVERS) },
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    title = "Pending Approvals",
                    value = stats.pendingDriverApprovals.toString(),
                    icon = Icons.Filled.HourglassTop,
                    accent = WarningAmber,
                    bgAccent = WarningAmberLight,
                    onClick = { onNavigateSection(Routes.ADMIN_DRIVERS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    title = "Total Vehicles",
                    value = stats.totalVehicles.toString(),
                    icon = Icons.Filled.DirectionsCar,
                    accent = PrimaryRed,
                    bgAccent = SoftRoseSurface,
                    onClick = { onNavigateSection(Routes.ADMIN_VEHICLES) },
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    title = "Active Bookings",
                    value = stats.activeBookings.toString(),
                    icon = Icons.Filled.ReceiptLong,
                    accent = InfoBlue,
                    bgAccent = InfoBlueLight,
                    onClick = { onNavigateSection(Routes.ADMIN_BOOKINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bookings & Subscriptions Overview
        item {
            Text(
                text = "Bookings & Subscriptions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    title = "Completed Bookings",
                    value = stats.completedBookings.toString(),
                    icon = Icons.Filled.CheckCircle,
                    accent = SuccessGreen,
                    bgAccent = SuccessGreenLight,
                    onClick = { onNavigateSection(Routes.ADMIN_BOOKINGS) },
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    title = "Cancelled Bookings",
                    value = stats.cancelledBookings.toString(),
                    icon = Icons.Filled.Cancel,
                    accent = SecondaryRed,
                    bgAccent = SoftRoseSurface,
                    onClick = { onNavigateSection(Routes.ADMIN_BOOKINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    title = "Active Subscriptions",
                    value = stats.activeSubscriptions.toString(),
                    icon = Icons.Filled.CardMembership,
                    accent = SuccessGreen,
                    bgAccent = SuccessGreenLight,
                    onClick = { onNavigateSection(Routes.ADMIN_SUBSCRIPTIONS) },
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    title = "Expired Subscriptions",
                    value = stats.expiredSubscriptions.toString(),
                    icon = Icons.Filled.TimerOff,
                    accent = WarningAmber,
                    bgAccent = WarningAmberLight,
                    onClick = { onNavigateSection(Routes.ADMIN_SUBSCRIPTIONS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Center
        item {
            Text(
                text = "Quick Operations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        }

        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(6.dp)) {
                    QuickAdminActionRow(
                        title = "Review Pending Driver Approvals",
                        subtitle = "${stats.pendingDriverApprovals} partner(s) waiting for verification",
                        icon = Icons.Filled.VerifiedUser,
                        onClick = { onNavigateSection(Routes.ADMIN_DRIVERS) }
                    )
                    QuickAdminActionRow(
                        title = "WhatsApp Inquiries Queue",
                        subtitle = "$pendingInquiriesCount pending demo customer inquiry(s)",
                        icon = Icons.Filled.Forum,
                        onClick = { onNavigateSection(Routes.ADMIN_WHATSAPP) }
                    )
                    QuickAdminActionRow(
                        title = "Support & Complaints Desk",
                        subtitle = "$openTicketsCount active ticket(s) awaiting resolution",
                        icon = Icons.Filled.SupportAgent,
                        onClick = { onNavigateSection(Routes.ADMIN_SUPPORT) }
                    )
                    QuickAdminActionRow(
                        title = "Send Broadcast Notification",
                        subtitle = "Message all Customers, Drivers, or a specific user",
                        icon = Icons.Filled.NotificationsActive,
                        onClick = { onNavigateSection(Routes.ADMIN_NOTIFICATIONS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RevenueSubPill(
    label: String,
    amount: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = 0.16f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite
            )
        }
    }
}

@Composable
private fun DashboardMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    bgAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MainText
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryText
            )
        }
    }
}

@Composable
private fun QuickAdminActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SoftRoseSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = PrimaryRed,
            modifier = Modifier.size(18.dp)
        )
    }
}
