package com.example.ui.screens.customer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.VehicleWithDriver
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.DriverAvatar
import com.example.ui.components.RateRideDialog
import com.example.ui.components.RatingPill
import com.example.ui.components.RedOutlinedButton
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.SimulatedCallDialog
import com.example.ui.components.formatCurrency
import com.example.ui.theme.BorderGray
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
import kotlin.math.roundToInt

@Composable
fun BookingConfirmScreen(
    item: VehicleWithDriver?,
    pickup: String,
    destination: String,
    onPickupChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onConfirmBooking: (paymentMethod: String, promoCode: String) -> Unit,
    onBack: () -> Unit
) {
    val paymentOptions = listOf(
        "RedRoute Wallet (Demo)",
        "UPI Demo",
        "Cash (Demo)",
        "Demo Card •••• 4242"
    )
    var selectedPayment by remember { mutableStateOf(paymentOptions.first()) }
    var promoCode by remember { mutableStateOf("RED50") }

    val baseTotal = item?.estimatedFare ?: 0.0
    val discount = when (promoCode.trim().uppercase()) {
        "RED50" -> 50.0
        "QUICK20" -> 20.0
        "FLY40" -> 40.0
        else -> 0.0
    }.coerceAtMost(baseTotal * 0.4)
    val payableTotal = (baseTotal - discount).coerceAtLeast(25.0).roundToInt().toDouble()

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Confirm Booking", onBack = onBack) },
        bottomBar = {
            if (item != null) {
                Surface(
                    color = PureWhite,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Payable (Simulated)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                            Text(
                                text = formatCurrency(payableTotal),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryRed
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        RedPrimaryButton(
                            text = "Confirm Ride Booking",
                            onClick = { onConfirmBooking(selectedPayment, promoCode) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "confirm_booking_submit_button"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Please select a vehicle first.", color = SecondaryText)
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
            // Pickup & Destination Editable Fields
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Trip Route",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    OutlinedTextField(
                        value = pickup,
                        onValueChange = onPickupChange,
                        label = { Text("Pickup Location") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            focusedLabelColor = PrimaryRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = destination,
                        onValueChange = onDestinationChange,
                        label = { Text("Destination") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            focusedLabelColor = PrimaryRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Estimated distance: ${item.tripDistanceKm} km • ETA ${item.vehicle.etaMinutes} min pickup",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryText
                    )
                }
            }

            // Selected Vehicle & Driver Card
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DriverAvatar(driver = item.driver, size = 54.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.vehicle.make} ${item.vehicle.model}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "${item.driver.fullName} • ${item.vehicle.registrationNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RatingPill(rating = item.driver.rating)
                            Text(
                                text = item.vehicle.category.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Promo Code Card
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalOffer,
                            contentDescription = null,
                            tint = PrimaryRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Demo Promo Code",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                    }
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        placeholder = { Text("Try RED50, QUICK20, or FLY40") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("promo_code_input")
                    )
                    if (discount > 0) {
                        Text(
                            text = "Promo applied! Saving ${formatCurrency(discount)} on this demo booking.",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Payment Method Selection (Simulated)
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Payments,
                                contentDescription = null,
                                tint = PrimaryRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simulated Payment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                        }
                        DemoPillBadge("NO REAL CHARGE")
                    }
                    paymentOptions.forEach { method ->
                        val selected = selectedPayment == method
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SoftRoseSurface else LightBlushBackground,
                            border = BorderStroke(1.dp, if (selected) PrimaryRed else BorderGray),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPayment = method }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (selected) PrimaryRed else SecondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Icon(
                                    imageVector = Icons.Filled.CreditCard,
                                    contentDescription = null,
                                    tint = MainText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = method,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = MainText
                                )
                            }
                        }
                    }
                }
            }

            // Fare Breakdown
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Fare Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    FareLineRow("Estimated Ride Fare", formatCurrency(baseTotal))
                    if (discount > 0) {
                        FareLineRow("Promo Discount (${promoCode.uppercase()})", "- ${formatCurrency(discount)}", SuccessGreen)
                    }
                    HorizontalDivider(color = BorderGray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Payable Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(formatCurrency(payableTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                    }
                }
            }
        }
    }
}

@Composable
fun BookingProgressScreen(
    bundle: BookingDetailsBundle?,
    onAdvanceStep: () -> Unit,
    onCancelBooking: (String) -> Unit,
    onChatDriver: (String) -> Unit,
    onSubmitRating: (Int, String) -> Unit,
    onBackToHome: () -> Unit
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
                title = booking?.let { "Ride ${it.bookingCode}" } ?: "Booking Progress",
                onBack = onBackToHome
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
                Text("Loading booking details...", color = SecondaryText)
            }
            return@Scaffold
        }

        val orderedStages = listOf(
            BookingStatus.SEARCHING,
            BookingStatus.DRIVER_ASSIGNED,
            BookingStatus.ACCEPTED,
            BookingStatus.DRIVER_ARRIVING,
            BookingStatus.TRIP_STARTED,
            BookingStatus.COMPLETED
        )

        val progressFraction by animateFloatAsState(
            targetValue = when (booking.status) {
                BookingStatus.SEARCHING -> 0.08f
                BookingStatus.DRIVER_ASSIGNED -> 0.25f
                BookingStatus.ACCEPTED -> 0.42f
                BookingStatus.DRIVER_ARRIVING -> 0.62f
                BookingStatus.TRIP_STARTED -> 0.84f
                BookingStatus.COMPLETED -> 1f
                BookingStatus.CANCELLED -> 0f
            },
            animationSpec = tween(durationMillis = 600),
            label = "route_progress"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Simulated Route Canvas Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "BOOKING ID",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                            Text(
                                text = booking.bookingCode,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MainText
                            )
                        }
                        BookingStatusPill(booking.status)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stylized Route Progress Visualizer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(LightBlushBackground)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val startX = 16.dp.toPx()
                            val endX = size.width - 16.dp.toPx()
                            val centerY = size.height * 0.55f

                            // Dashed base route
                            drawLine(
                                color = Color(0xFFE5C4C7),
                                start = Offset(startX, centerY),
                                end = Offset(endX, centerY),
                                strokeWidth = 6.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))
                            )
                            // Active crimson progress line
                            val activeEnd = startX + (endX - startX) * progressFraction
                            drawLine(
                                color = PrimaryRed,
                                start = Offset(startX, centerY),
                                end = Offset(activeEnd, centerY),
                                strokeWidth = 6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            // Pickup green node
                            drawCircle(color = SuccessGreen, radius = 9.dp.toPx(), center = Offset(startX, centerY))
                            drawCircle(color = PureWhite, radius = 4.dp.toPx(), center = Offset(startX, centerY))
                            // Destination red node
                            drawCircle(color = PrimaryRed, radius = 9.dp.toPx(), center = Offset(endX, centerY))
                            drawCircle(color = PureWhite, radius = 4.dp.toPx(), center = Offset(endX, centerY))
                            // Moving ride marker
                            if (booking.status != BookingStatus.CANCELLED) {
                                drawCircle(
                                    color = PrimaryRed.copy(alpha = 0.22f),
                                    radius = 18.dp.toPx(),
                                    center = Offset(activeEnd, centerY)
                                )
                                drawCircle(
                                    color = PrimaryRed,
                                    radius = 10.dp.toPx(),
                                    center = Offset(activeEnd, centerY)
                                )
                                drawCircle(
                                    color = PureWhite,
                                    radius = 4.dp.toPx(),
                                    center = Offset(activeEnd, centerY)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pickup",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "${booking.distanceKm} km • ${booking.estimatedMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SecondaryRed
                            )
                            Text(
                                text = "Drop-off",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    RouteSummaryBlock(
                        pickup = booking.pickupAddress,
                        destination = booking.destinationAddress
                    )

                    if (booking.status.isActive()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        RedOutlinedButton(
                            text = "Advance Next Demo Step",
                            onClick = onAdvanceStep,
                            icon = Icons.Filled.FastForward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "advance_booking_step_button"
                        )
                    }
                }
            }

            // Driver & Vehicle Details Card
            if (driver != null && vehicle != null) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (booking.status == BookingStatus.SEARCHING) {
                                "Matching Your Driver..."
                            } else {
                                "Assigned Driver & Vehicle"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DriverAvatar(driver = driver, size = 56.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = driver.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MainText
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${vehicle.make} ${vehicle.model} (${vehicle.color})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RatingPill(rating = driver.rating)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = LightBlushBackground
                                    ) {
                                        Text(
                                            text = vehicle.registrationNumber,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MainText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showCallDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("progress_call_driver_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SuccessGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Driver", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onChatDriver(booking.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("progress_chat_driver_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chat Driver", fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }
            }

            // Live Booking Status Stepper
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Trip Timeline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (booking.status == BookingStatus.CANCELLED) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SoftRoseSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, tint = SecondaryRed)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Booking Cancelled",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondaryRed
                                    )
                                    Text(
                                        text = booking.cancellationReason ?: "Cancelled by customer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                        }
                    } else {
                        orderedStages.forEachIndexed { idx, stage ->
                            val reached = booking.status.stepIndex >= stage.stepIndex
                            val isCurrent = booking.status == stage
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCurrent -> PrimaryRed
                                                reached -> SuccessGreen
                                                else -> BorderGray
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (reached) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SecondaryText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (reached) MainText else SecondaryText
                                )
                            }
                        }
                    }
                }
            }

            // Completion Rating or Cancel Action
            if (booking.status == BookingStatus.COMPLETED) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Trip Completed • ${formatCurrency(booking.fareAmount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                        if (booking.customerRating != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Your Rating: ", style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
                                repeat(booking.customerRating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                                }
                            }
                            booking.customerReview?.let {
                                Text("\"$it\"", style = MaterialTheme.typography.bodySmall, color = MainText)
                            }
                        } else {
                            RedPrimaryButton(
                                text = "Rate & Review Driver",
                                onClick = { showRatingDialog = true },
                                icon = Icons.Filled.Star,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "progress_rate_ride_button"
                            )
                        }
                    }
                }
            } else if (booking.status.isActive()) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("progress_cancel_booking_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, SecondaryRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryRed)
                ) {
                    Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancel Booking", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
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

@Composable
fun CancelBookingDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val reasons = listOf(
        "Plans changed",
        "Booked by mistake",
        "Driver ETA too long",
        "Need a different vehicle category"
    )
    var selected by remember { mutableStateOf(reasons.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = "Cancel Ride?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select a reason for cancelling this demo booking:",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                reasons.forEach { reason ->
                    val isSelected = selected == reason
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SoftRoseSurface else LightBlushBackground,
                        border = BorderStroke(1.dp, if (isSelected) PrimaryRed else BorderGray),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = reason }
                    ) {
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = MainText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_cancel_booking_button")
            ) {
                Text("Confirm Cancel", color = PureWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Ride", color = SecondaryText)
            }
        }
    )
}
