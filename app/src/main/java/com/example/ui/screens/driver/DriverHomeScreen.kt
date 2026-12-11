package com.example.ui.screens.driver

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.Driver
import com.example.data.model.DriverEarningsSummary
import com.example.data.model.Subscription
import com.example.data.model.Vehicle
import com.example.data.model.VerificationStatus
import com.example.data.repository.VisibilityAccessStatus
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.DriverAvatar
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.theme.BorderGray
import com.example.ui.theme.DeepCrimson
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
fun DriverHomeScreen(
    driver: Driver?,
    vehicle: Vehicle?,
    activeSubscription: Subscription?,
    visibilityStatus: VisibilityAccessStatus,
    earningsSummary: DriverEarningsSummary,
    bookings: List<BookingDetailsBundle>,
    unreadChatsCount: Int,
    unreadNotificationsCount: Int,
    onToggleOnline: (Boolean) -> Unit,
    onAcceptBooking: (String) -> Unit,
    onRejectBooking: (String) -> Unit,
    onOpenBookingDetail: (String) -> Unit,
    onOpenBookingsTab: () -> Unit,
    onOpenSubscriptionTab: () -> Unit,
    onOpenVehicleReg: () -> Unit,
    onOpenChatList: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val incomingRequests = bookings.filter {
        it.booking.status == BookingStatus.SEARCHING || it.booking.status == BookingStatus.DRIVER_ASSIGNED
    }
    val activeTrips = bookings.filter {
        it.booking.status == BookingStatus.ACCEPTED ||
            it.booking.status == BookingStatus.DRIVER_ARRIVING ||
            it.booking.status == BookingStatus.TRIP_STARTED
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Crimson Driver Header + Online/Offline Control Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(Brush.linearGradient(listOf(PrimaryRed, SecondaryRed, DeepCrimson)))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (driver != null) {
                            Surface(
                                shape = CircleShape,
                                color = PureWhite,
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(modifier = Modifier.padding(2.dp), contentAlignment = Alignment.Center) {
                                    DriverAvatar(driver = driver, size = 50.dp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Driver Partner",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                            Text(
                                text = driver?.fullName ?: "RedRoute Driver",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val verLabel = driver?.verificationStatus?.label ?: "Pending"
                            Text(
                                text = "${vehicle?.let { "${it.make} ${it.model}" } ?: "No Vehicle"} • $verLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onOpenChatList,
                            modifier = Modifier.testTag("driver_home_chat_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadChatsCount > 0) {
                                        Badge(containerColor = PureWhite, contentColor = PrimaryRed) {
                                            Text("$unreadChatsCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = "Driver chat", tint = PureWhite)
                            }
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("driver_home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = PureWhite, contentColor = PrimaryRed) {
                                            Text("$unreadNotificationsCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Driver notifications", tint = PureWhite)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Online / Offline Status Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (visibilityStatus.isVisibleToCustomers) SuccessGreen else PrimaryRed.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (driver?.isOnline == true) SuccessGreen else SecondaryText
                                                )
                                        )
                                        Text(
                                            text = if (driver?.isOnline == true) "You're Online" else "You're Offline",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MainText
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (visibilityStatus.isVisibleToCustomers) {
                                            "Visible in Customer vehicle search right now"
                                        } else {
                                            "Hidden from Customer search (${visibilityStatus.missingRequirements.firstOrNull() ?: "Offline"})"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (visibilityStatus.isVisibleToCustomers) SuccessGreen else SecondaryRed
                                    )
                                }
                                Switch(
                                    checked = driver?.isOnline == true,
                                    onCheckedChange = onToggleOnline,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = SuccessGreen,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = SecondaryText.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.testTag("driver_online_toggle")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subscription Status Banner
        item {
            val isSubValid = activeSubscription?.isCurrentlyValid() == true
            val daysLeft = activeSubscription?.remainingDays() ?: 0
            Card(
                onClick = onOpenSubscriptionTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("driver_home_subscription_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSubValid) PureWhite else SoftRoseSurface
                ),
                border = BorderStroke(1.2.dp, if (isSubValid) SuccessGreen.copy(alpha = 0.5f) else PrimaryRed)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSubValid) SuccessGreenLight else PrimaryRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSubValid) Icons.Filled.CardMembership else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (isSubValid) SuccessGreen else PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSubValid) {
                                "${activeSubscription?.planName} • Active"
                            } else {
                                "Subscription Inactive / Expired"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = if (isSubValid) {
                                "$daysLeft days remaining • Tap to manage or renew"
                            } else {
                                "Activate ₹299/30d or ₹799/90d plan to appear in Customer search"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSubValid) SuccessGreen else SecondaryRed
                        )
                    }
                }
            }
        }

        // Verification Status Warning (if Pending or Rejected)
        if (driver != null && driver.verificationStatus != VerificationStatus.APPROVED) {
            item {
                Card(
                    onClick = onOpenVehicleReg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (driver.verificationStatus == VerificationStatus.PENDING) WarningAmberLight else SoftRoseSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (driver.verificationStatus == VerificationStatus.PENDING) WarningAmber else SecondaryRed
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Verification Status: ${driver.verificationStatus.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = driver.rejectionNote
                                ?: "Your vehicle & DEMO documents are awaiting Admin approval (Part 3). Tap to review or update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
            }
        }

        // 2x2 Metrics Grid: Today's Bookings, Total Bookings, Monthly Earnings, Completed Trips
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DriverMetricCard(
                        title = "Monthly Earnings",
                        value = formatCurrency(earningsSummary.monthlyEarnings),
                        subtitle = "Simulated 30d",
                        icon = Icons.Filled.AccountBalanceWallet,
                        accent = PrimaryRed,
                        modifier = Modifier.weight(1f)
                    )
                    DriverMetricCard(
                        title = "Today's Bookings",
                        value = "${earningsSummary.todayBookingsCount}",
                        subtitle = "Today's activity",
                        icon = Icons.Filled.Schedule,
                        accent = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DriverMetricCard(
                        title = "Total Bookings",
                        value = "${earningsSummary.totalBookingsCount}",
                        subtitle = "All requests",
                        icon = Icons.Filled.DirectionsCar,
                        accent = SecondaryRed,
                        modifier = Modifier.weight(1f)
                    )
                    DriverMetricCard(
                        title = "Completed Trips",
                        value = "${earningsSummary.completedTripsCount}",
                        subtitle = "Finished rides",
                        icon = Icons.Filled.TaskAlt,
                        accent = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Quick Actions")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Vehicle & Docs",
                        icon = Icons.Filled.DirectionsCar,
                        onClick = onOpenVehicleReg,
                        modifier = Modifier.weight(1f).testTag("driver_quick_vehicle")
                    )
                    QuickActionTile(
                        label = "Customer Chat",
                        icon = Icons.Filled.Chat,
                        onClick = onOpenChatList,
                        modifier = Modifier.weight(1f).testTag("driver_quick_chat")
                    )
                    QuickActionTile(
                        label = "Alerts",
                        icon = Icons.Filled.Notifications,
                        onClick = onOpenNotifications,
                        modifier = Modifier.weight(1f).testTag("driver_quick_alerts")
                    )
                    QuickActionTile(
                        label = "Renew Plan",
                        icon = Icons.Filled.CardMembership,
                        onClick = onOpenSubscriptionTab,
                        modifier = Modifier.weight(1f).testTag("driver_quick_plan")
                    )
                }
            }
        }

        // Active Trip Highlight (if any)
        if (activeTrips.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(title = "Active Trip In Progress", actionLabel = "Manage", onActionClick = onOpenBookingsTab)
                    val trip = activeTrips.first()
                    RedRouteCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenBookingDetail(trip.booking.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(trip.booking.bookingCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    BookingStatusPill(trip.booking.status)
                                }
                                Text(formatCurrency(trip.booking.fareAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            RouteSummaryBlock(trip.booking.pickupAddress, trip.booking.destinationAddress)
                        }
                    }
                }
            }
        }

        // New Booking Requests
        item {
            SectionHeader(
                title = "New Booking Requests (${incomingRequests.size})",
                actionLabel = "See All",
                onActionClick = onOpenBookingsTab,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (incomingRequests.isEmpty()) {
            item {
                RedRouteCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("All caught up!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "New Customer ride requests will appear here automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }
        } else {
            items(incomingRequests.take(3), key = { it.booking.id }) { req ->
                DriverRequestCard(
                    bundle = req,
                    onAccept = { onAcceptBooking(req.booking.id) },
                    onReject = { onRejectBooking(req.booking.id) },
                    onClick = { onOpenBookingDetail(req.booking.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun DriverMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    RedRouteCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MainText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(SoftRoseSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = PrimaryRed, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DriverRequestCard(
    bundle: BookingDetailsBundle,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val booking = bundle.booking
    RedRouteCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("driver_request_card_${booking.id}"),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = bundle.customer?.fullName ?: "RedRoute Customer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Text(
                        text = "${booking.bookingCode} • ${booking.distanceKm} km • ${booking.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
                Text(
                    text = formatCurrency(booking.fareAmount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryRed
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            RouteSummaryBlock(booking.pickupAddress, booking.destinationAddress)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("driver_reject_${booking.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SecondaryRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryRed)
                ) {
                    Text("Reject", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("driver_accept_${booking.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Accept Ride", fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }
    }
}
