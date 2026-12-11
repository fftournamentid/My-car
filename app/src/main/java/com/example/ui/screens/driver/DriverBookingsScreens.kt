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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.CustomerInitialsAvatar
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RatingPill
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
import com.example.ui.theme.BorderGray
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryRed
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun DriverBookingsScreen(
    bookings: List<BookingDetailsBundle>,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit,
    onMarkArriving: (String) -> Unit,
    onStartTrip: (String) -> Unit,
    onCompleteTrip: (String) -> Unit,
    onCancelTrip: (String, String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenChat: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val requests = bookings.filter {
        it.booking.status == BookingStatus.SEARCHING || it.booking.status == BookingStatus.DRIVER_ASSIGNED
    }
    val active = bookings.filter {
        it.booking.status == BookingStatus.ACCEPTED ||
            it.booking.status == BookingStatus.DRIVER_ARRIVING ||
            it.booking.status == BookingStatus.TRIP_STARTED
    }
    val history = bookings.filter {
        it.booking.status == BookingStatus.COMPLETED || it.booking.status == BookingStatus.CANCELLED
    }

    val currentList = when (selectedTab) {
        0 -> requests
        1 -> active
        else -> history
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column {
                Text(
                    text = "Driver Bookings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MainText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureWhite,
                    contentColor = PrimaryRed,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = PrimaryRed
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Requests (${requests.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("driver_tab_requests")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Active (${active.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("driver_tab_active")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("History (${history.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("driver_tab_history")
                    )
                }
            }
        }

        if (currentList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = PrimaryRed.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (selectedTab) {
                                0 -> "No incoming ride requests"
                                1 -> "No active trips right now"
                                else -> "No completed history yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(currentList, key = { it.booking.id }) { bundle ->
                    when (selectedTab) {
                        0 -> DriverRequestCard(
                            bundle = bundle,
                            onAccept = { onAccept(bundle.booking.id) },
                            onReject = { onReject(bundle.booking.id) },
                            onClick = { onOpenDetail(bundle.booking.id) }
                        )
                        1 -> DriverActiveTripCard(
                            bundle = bundle,
                            onMarkArriving = { onMarkArriving(bundle.booking.id) },
                            onStartTrip = { onStartTrip(bundle.booking.id) },
                            onCompleteTrip = { onCompleteTrip(bundle.booking.id) },
                            onOpenChat = { onOpenChat(bundle.booking.id) },
                            onClick = { onOpenDetail(bundle.booking.id) }
                        )
                        else -> DriverHistoryBookingCard(
                            bundle = bundle,
                            onClick = { onOpenDetail(bundle.booking.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverActiveTripCard(
    bundle: BookingDetailsBundle,
    onMarkArriving: () -> Unit,
    onStartTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onOpenChat: () -> Unit,
    onClick: () -> Unit
) {
    val booking = bundle.booking
    RedRouteCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(booking.bookingCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    BookingStatusPill(booking.status)
                }
                Text(formatCurrency(booking.fareAmount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Rider: ${bundle.customer?.fullName ?: "Demo Customer"} • ${bundle.customer?.phone ?: ""}",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(10.dp))
            RouteSummaryBlock(booking.pickupAddress, booking.destinationAddress)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chat")
                }
                when (booking.status) {
                    BookingStatus.ACCEPTED -> {
                        Button(
                            onClick = onMarkArriving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("driver_arriving_${booking.id}")
                        ) {
                            Icon(Icons.Filled.NearMe, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Arriving", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                    BookingStatus.DRIVER_ARRIVING -> {
                        Button(
                            onClick = onStartTrip,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("driver_start_trip_${booking.id}")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Trip", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                    BookingStatus.TRIP_STARTED -> {
                        Button(
                            onClick = onCompleteTrip,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("driver_complete_trip_${booking.id}")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Complete Trip", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun DriverHistoryBookingCard(
    bundle: BookingDetailsBundle,
    onClick: () -> Unit
) {
    val booking = bundle.booking
    RedRouteCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(booking.bookingCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    BookingStatusPill(booking.status)
                }
                Text(formatCurrency(booking.fareAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${bundle.customer?.fullName ?: "Customer"} • ${formatDateTime(booking.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            RouteSummaryBlock(booking.pickupAddress, booking.destinationAddress)
            if (booking.customerRating != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rider Rating: ", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    repeat(booking.customerRating) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DriverBookingDetailScreen(
    bundle: BookingDetailsBundle?,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMarkArriving: () -> Unit,
    onStartTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onCancelTrip: (String) -> Unit,
    onChatCustomer: () -> Unit,
    onBack: () -> Unit
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showCallDialog by remember { mutableStateOf(false) }
    val booking = bundle?.booking
    val customer = bundle?.customer

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = booking?.let { "Trip ${it.bookingCode}" } ?: "Trip Details",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (booking == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Booking not found.", color = SecondaryText)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status & Fare Summary
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BOOKING ID", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text(booking.bookingCode, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        }
                        BookingStatusPill(booking.status)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${booking.distanceKm} km • Est. ${booking.estimatedMinutes} min • ${booking.paymentMethod}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    RouteSummaryBlock(booking.pickupAddress, booking.destinationAddress)
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderGray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimated Driver Earnings", style = MaterialTheme.typography.titleSmall, color = SecondaryText)
                        Text(formatCurrency(booking.fareAmount), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                    }
                }
            }

            // Customer Details Card
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Customer Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CustomerInitialsAvatar(fullName = customer?.fullName ?: "Rider", size = 50.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(customer?.fullName ?: "Demo Customer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(customer?.phone ?: "+91 98201 00000", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            Spacer(modifier = Modifier.height(4.dp))
                            RatingPill(rating = customer?.rating ?: 4.9)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showCallDialog = true },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SuccessGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Rider", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onChatCustomer,
                            modifier = Modifier.weight(1f).height(46.dp).testTag("driver_detail_chat_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat Rider", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Trip Action Controls (Synced directly with Customer Mode)
            if (booking.status.isActive()) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Trip Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        when (booking.status) {
                            BookingStatus.SEARCHING, BookingStatus.DRIVER_ASSIGNED -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onReject,
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, SecondaryRed),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryRed)
                                    ) {
                                        Text("Reject", fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = onAccept,
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                    ) {
                                        Text("Accept Booking", color = PureWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            BookingStatus.ACCEPTED -> {
                                RedPrimaryButton(
                                    text = "I'm Arriving at Pickup",
                                    onClick = onMarkArriving,
                                    icon = Icons.Filled.NearMe,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = onStartTrip,
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PureWhite)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start Trip Now", color = PureWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            BookingStatus.DRIVER_ARRIVING -> {
                                RedPrimaryButton(
                                    text = "Start Trip",
                                    onClick = onStartTrip,
                                    icon = Icons.Filled.PlayArrow,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            BookingStatus.TRIP_STARTED -> {
                                Button(
                                    onClick = onCompleteTrip,
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("driver_detail_complete_trip"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PureWhite)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Complete Trip & Collect ${formatCurrency(booking.fareAmount)}", color = PureWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> Unit
                        }

                        if (booking.status != BookingStatus.SEARCHING && booking.status != BookingStatus.DRIVER_ASSIGNED) {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SecondaryRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryRed)
                            ) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cancel Trip", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { DemoPillBadge("SIMULATED RIDER CALL") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CustomerInitialsAvatar(fullName = customer?.fullName ?: "Rider", size = 68.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(customer?.fullName ?: "Demo Customer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(customer?.phone ?: "+91 98201 00000", style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Demo voice call connected...", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCallDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("End Call", color = PureWhite)
                }
            }
        )
    }

    if (showCancelDialog) {
        val reasons = listOf("Unable to reach pickup", "Vehicle maintenance issue", "Customer requested cancel")
        var selected by remember { mutableStateOf(reasons.first()) }
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Cancel Trip?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reasons.forEach { reason ->
                        val activeReason = selected == reason
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeReason) SoftRoseSurface else LightBlushBackground,
                            border = BorderStroke(1.dp, if (activeReason) PrimaryRed else BorderGray),
                            modifier = Modifier.fillMaxWidth().clickable { selected = reason }
                        ) {
                            Text(reason, modifier = Modifier.padding(12.dp), fontWeight = if (activeReason) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        onCancelTrip(selected)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryRed)
                ) {
                    Text("Confirm Cancel", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Trip", color = SecondaryText) }
            }
        )
    }
}
