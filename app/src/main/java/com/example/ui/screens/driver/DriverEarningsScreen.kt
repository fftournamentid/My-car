package com.example.ui.screens.driver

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.DriverEarningsSummary
import com.example.data.model.Payment
import com.example.data.model.PaymentStatus
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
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
fun DriverEarningsScreen(
    summary: DriverEarningsSummary,
    bookings: List<BookingDetailsBundle>,
    payments: List<Payment>,
    onOpenBookingDetail: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val completedTrips = bookings.filter { it.booking.status == BookingStatus.COMPLETED }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Driver Earnings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Text(
                        text = "Simulated earnings & payment ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                DemoPillBadge("SIMULATED")
            }
        }

        // Hero Monthly Earnings Card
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
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Monthly Earnings (30 Days)",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatCurrency(summary.monthlyEarnings),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            EarningsMiniCol("Daily (Today)", formatCurrency(summary.dailyEarnings))
                            EarningsMiniCol("Weekly (7d)", formatCurrency(summary.weeklyEarnings))
                            EarningsMiniCol("Completed", "${summary.completedTripsCount} trips")
                        }
                    }
                }
            }
        }

        // Visual Comparison Bars (Daily vs Weekly vs Monthly)
        item {
            val maxVal = summary.monthlyEarnings.coerceAtLeast(100.0)
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Earnings Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    EarningsBarRow("Daily Earnings", summary.dailyEarnings, (summary.dailyEarnings / maxVal).toFloat())
                    EarningsBarRow("Weekly Earnings", summary.weeklyEarnings, (summary.weeklyEarnings / maxVal).toFloat())
                    EarningsBarRow("Monthly Earnings", summary.monthlyEarnings, (summary.monthlyEarnings / maxVal).toFloat())
                }
            }
        }

        // Tabs: Completed Trips vs Simulated Payment Records
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite
            ) {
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
                        text = { Text("Completed Trips (${completedTrips.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Payments (${payments.size})", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        if (selectedTab == 0) {
            if (completedTrips.isEmpty()) {
                item {
                    RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Complete rides to see them listed here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(completedTrips, key = { it.booking.id }) { bundle ->
                    RedRouteCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenBookingDetail(bundle.booking.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(bundle.booking.bookingCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "+ ${formatCurrency(bundle.booking.fareAmount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SuccessGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            RouteSummaryBlock(bundle.booking.pickupAddress, bundle.booking.destinationAddress)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${bundle.customer?.fullName ?: "Customer"} • ${formatDateTime(bundle.booking.updatedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }
        } else {
            if (payments.isEmpty()) {
                item {
                    RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No simulated payment records yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(payments, key = { it.id }) { payment ->
                    val (bg, fg) = when (payment.status) {
                        PaymentStatus.COMPLETED -> SuccessGreenLight to SuccessGreen
                        PaymentStatus.PENDING -> WarningAmberLight to WarningAmber
                        PaymentStatus.REFUNDED -> SoftRoseSurface to SecondaryRed
                    }
                    val isSubCharge = payment.customerId == "driver_sub"
                    RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSubCharge) SoftRoseSurface else SuccessGreenLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSubCharge) Icons.Filled.ReceiptLong else Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = if (isSubCharge) PrimaryRed else SuccessGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(payment.method, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
                                Text(
                                    text = "${payment.referenceCode} • ${formatDateTime(payment.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = (if (isSubCharge) "- " else "+ ") + formatCurrency(payment.amount),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSubCharge) SecondaryRed else SuccessGreen
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Surface(shape = RoundedCornerShape(999.dp), color = bg) {
                                    Text(
                                        text = payment.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarningsMiniCol(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.78f))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PureWhite)
    }
}

@Composable
private fun EarningsBarRow(label: String, amount: Double, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            Text(formatCurrency(amount), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MainText)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SoftRoseSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.06f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(PrimaryRed)
            )
        }
    }
}
