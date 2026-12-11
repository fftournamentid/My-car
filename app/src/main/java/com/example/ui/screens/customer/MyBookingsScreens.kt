package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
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
import com.example.ui.components.DriverAvatar
import com.example.ui.components.RateRideDialog
import com.example.ui.components.RatingPill
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.SimulatedCallDialog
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
fun MyBookingsScreen(
    bookings: List<BookingDetailsBundle>,
    onOpenProgress: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onBookNewRide: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeList = bookings.filter { it.booking.status.isActive() }
    val historyList = bookings.filter { !it.booking.status.isActive() }
    val shownList = if (selectedTab == 0) activeList else historyList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column {
                Text(
                    text = "My Bookings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MainText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureWhite,
                    contentColor = PrimaryRed,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = PrimaryRed
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "Active (${activeList.size})",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("tab_active_bookings")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "History (${historyList.size})",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("tab_booking_history")
                    )
                }
            }
        }

        if (shownList.isEmpty()) {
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
                            tint = PrimaryRed.copy(alpha = 0.65f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (selectedTab == 0) "No Active Rides Right Now" else "No Past Bookings Yet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Book a Bike, Auto, Hatchback, Sedan, or SUV in seconds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        RedPrimaryButton(
                            text = "Book a Ride",
                            onClick = onBookNewRide,
                            testTag = "empty_bookings_cta"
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
                items(shownList, key = { it.booking.id }) { bundle ->
                    BookingListItemCard(
                        bundle = bundle,
                        onPrimaryClick = {
                            if (bundle.booking.status.isActive()) {
                                onOpenProgress(bundle.booking.id)
                            } else {
                                onOpenDetails(bundle.booking.id)
                            }
                        },
                        onDetailsClick = { onOpenDetails(bundle.booking.id) },
                        onChatClick = { onOpenChat(bundle.booking.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingListItemCard(
    bundle: BookingDetailsBundle,
    onPrimaryClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onChatClick: () -> Unit
) {
    val booking = bundle.booking
    RedRouteCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}"),
        onClick = onPrimaryClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = booking.bookingCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MainText
                    )
                    BookingStatusPill(booking.status)
                }
                Text(
                    text = formatCurrency(booking.fareAmount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryRed
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${booking.vehicleCategory.displayName} • ${formatDateTime(booking.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(10.dp))
            RouteSummaryBlock(
                pickup = booking.pickupAddress,
                destination = booking.destinationAddress
            )
            if (bundle.driver != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderGray)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DriverAvatar(driver = bundle.driver, size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bundle.driver.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = bundle.vehicle?.let { "${it.make} ${it.model} • ${it.registrationNumber}" }
                                ?: booking.vehicleCategory.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                    }
                    if (booking.status.isActive()) {
                        Button(
                            onClick = onPrimaryClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Track Live", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDetailsClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryRed),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Details", style = MaterialTheme.typography.labelMedium, color = PrimaryRed)
                        }
                    }
                }
            }
            if (booking.customerRating != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rated: ", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    repeat(booking.customerRating) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BookingDetailScreen(
    bundle: BookingDetailsBundle?,
    onOpenLiveProgress: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onCancelBooking: (String) -> Unit,
    onSubmitRating: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    var showCallDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val booking = bundle?.booking
    val driver = bundle?.driver
    val vehicle = bundle?.vehicle

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = booking?.let { "Booking ${it.bookingCode}" } ?: "Booking Details",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (booking == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Booking record not found.", color = SecondaryText)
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
            // Header Summary
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BOOKING ID", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text(
                                text = booking.bookingCode,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MainText
                            )
                        }
                        BookingStatusPill(booking.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${formatDateTime(booking.createdAt)} • ${booking.distanceKm} km • ${booking.estimatedMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    RouteSummaryBlock(
                        pickup = booking.pickupAddress,
                        destination = booking.destinationAddress
                    )
                    if (booking.status.isActive()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        RedPrimaryButton(
                            text = "Open Live Ride Progress",
                            onClick = { onOpenLiveProgress(booking.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Driver & Vehicle Info
            if (driver != null && vehicle != null) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Driver & Vehicle Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DriverAvatar(driver = driver, size = 54.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(driver.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Filled.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                }
                                Text("${vehicle.make} ${vehicle.model} • ${vehicle.color}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RatingPill(rating = driver.rating)
                                    Text(vehicle.registrationNumber, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showCallDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("detail_call_driver_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SuccessGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Driver", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onOpenChat(booking.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("detail_chat_driver_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chat Driver", fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }
            }

            // Simulated Payment Receipt
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simulated Receipt", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    FareLineRow("Payment Method", booking.paymentMethod)
                    FareLineRow("Ride Subtotal", formatCurrency(booking.fareAmount + booking.discountAmount))
                    if (booking.discountAmount > 0) {
                        FareLineRow("Promo Savings", "- ${formatCurrency(booking.discountAmount)}", SuccessGreen)
                    }
                    HorizontalDivider(color = BorderGray)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Paid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(formatCurrency(booking.fareAmount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                    }
                }
            }

            // Rating & Review or Cancellation
            if (booking.status == BookingStatus.COMPLETED) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Your Rating & Review", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (booking.customerRating != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(booking.customerRating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${booking.customerRating}/5", fontWeight = FontWeight.Bold, color = MainText)
                            }
                            Text(
                                text = booking.customerReview ?: "Thank you for your feedback!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        } else {
                            RedPrimaryButton(
                                text = "Rate This Ride",
                                onClick = { showRatingDialog = true },
                                icon = Icons.Filled.Star,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "detail_rate_ride_button"
                            )
                        }
                    }
                }
            } else if (booking.status == BookingStatus.CANCELLED) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SoftRoseSurface
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Cancellation Note", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SecondaryRed)
                        Text(booking.cancellationReason ?: "Cancelled by customer", style = MaterialTheme.typography.bodySmall, color = MainText)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, SecondaryRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryRed)
                ) {
                    Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancel Booking", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showCallDialog && driver != null) {
        SimulatedCallDialog(driver = driver, onDismiss = { showCallDialog = false })
    }
    if (showCancelDialog) {
        CancelBookingDialog(
            onConfirm = { reason ->
                showCancelDialog = false
                onCancelBooking(reason)
            },
            onDismiss = { showCancelDialog = false }
        )
    }
    if (showRatingDialog && driver != null) {
        RateRideDialog(
            driverName = driver.fullName,
            onDismiss = { showRatingDialog = false },
            onSubmit = { stars, review ->
                showRatingDialog = false
                onSubmitRating(stars, review)
            }
        )
    }
}
