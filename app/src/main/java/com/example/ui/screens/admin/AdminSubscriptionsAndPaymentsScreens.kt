package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminSettings
import com.example.data.model.DriverAdminBundle
import com.example.data.model.PaymentAdminBundle
import com.example.data.model.PaymentStatus
import com.example.data.model.SubscriptionAdminBundle
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SubscriptionStatus
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedRouteCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.BorderGray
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

// ==================== 8. DRIVER SUBSCRIPTION MANAGEMENT ====================

@Composable
fun AdminSubscriptionsScreen(
    subscriptions: List<SubscriptionAdminBundle>,
    drivers: List<DriverAdminBundle>,
    settings: AdminSettings,
    onActivatePlan: (String, SubscriptionPlan) -> Unit,
    onDeactivateSubscription: (String) -> Unit,
    onExtendSubscription: (String, Int) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var showAssignDialog by remember { mutableStateOf(false) }
    var extendTargetSubId by remember { mutableStateOf<String?>(null) }

    val now = System.currentTimeMillis()
    val totalSubRevenue = remember(subscriptions) {
        subscriptions.filter { it.subscription.status != SubscriptionStatus.PENDING }.sumOf { it.subscription.monthlyFee }
    }
    val activeCount = remember(subscriptions) { subscriptions.count { it.subscription.isCurrentlyValid(now) } }
    val expiredCount = remember(subscriptions) {
        subscriptions.count { it.subscription.status == SubscriptionStatus.EXPIRED || (it.subscription.status == SubscriptionStatus.ACTIVE && it.subscription.endDate <= now) }
    }

    val filtered = remember(subscriptions, filter) {
        subscriptions.filter { item ->
            val s = item.subscription
            when (filter) {
                "Monthly" -> s.planCode == SubscriptionPlan.MONTHLY.code
                "Quarterly" -> s.planCode == SubscriptionPlan.QUARTERLY.code
                "Active" -> s.isCurrentlyValid(now)
                "Expired" -> s.status == SubscriptionStatus.EXPIRED || (s.status == SubscriptionStatus.ACTIVE && s.endDate <= now)
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Subscription Revenue & Configurable Plan Prices Summary
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Driver Subscription Revenue", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text(
                                text = formatCurrency(totalSubRevenue),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryRed
                            )
                        }
                        Button(
                            onClick = { showAssignDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("admin_assign_subscription_button")
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Activate Plan", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlanInfoChip(
                            title = "Monthly Plan",
                            subtitle = "${formatCurrency(settings.monthlySubscriptionPrice)} / 30d",
                            modifier = Modifier.weight(1f)
                        )
                        PlanInfoChip(
                            title = "Quarterly Plan",
                            subtitle = "${formatCurrency(settings.quarterlySubscriptionPrice)} / 90d",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "$activeCount Active • $expiredCount Expired • Drivers only (Customers need no subscription)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
            }
        }

        item {
            AdminFilterChipRow(
                options = listOf("All", "Monthly", "Quarterly", "Active", "Expired"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }

        items(filtered, key = { it.subscription.id }) { item ->
            val sub = item.subscription
            val isValid = sub.isCurrentlyValid(now)
            val (bg, fg) = when {
                isValid -> SuccessGreenLight to SuccessGreen
                sub.status == SubscriptionStatus.PENDING -> WarningAmberLight to WarningAmber
                else -> SoftRoseSurface to SecondaryRed
            }
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CardMembership, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(item.driver?.fullName ?: sub.driverId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            }
                            Text("${sub.planName} • ${formatCurrency(sub.monthlyFee)}", style = MaterialTheme.typography.bodySmall, color = PrimaryRed, fontWeight = FontWeight.SemiBold)
                            Text("Ref: ${sub.paymentReference}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        AdminStatusBadge(
                            label = if (isValid) "Active (${sub.remainingDays()}d)" else sub.status.label,
                            bgColor = bg,
                            fgColor = fg
                        )
                    }

                    Text(
                        text = "Start: ${formatAdminDate(sub.startDate)}  •  Expiry: ${formatAdminDate(sub.endDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { extendTargetSubId = sub.id },
                            border = BorderStroke(1.dp, SuccessGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Update, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Extend", color = SuccessGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        if (isValid) {
                            OutlinedButton(
                                onClick = { onDeactivateSubscription(sub.id) },
                                border = BorderStroke(1.dp, SecondaryRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_deactivate_sub_${sub.id}")
                            ) {
                                Text("Deactivate", color = SecondaryRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    val plan = if (sub.planCode == SubscriptionPlan.QUARTERLY.code) SubscriptionPlan.QUARTERLY else SubscriptionPlan.MONTHLY
                                    onActivatePlan(sub.driverId, plan)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reactivate", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Manual Extend Subscription Dialog
    extendTargetSubId?.let { subId ->
        AlertDialog(
            onDismissRequest = { extendTargetSubId = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Extend Subscription Manually", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose how many days to add to this driver's plan:", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 90).forEach { days ->
                            Button(
                                onClick = {
                                    onExtendSubscription(subId, days)
                                    extendTargetSubId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+$days d", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { extendTargetSubId = null }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }

    // Activate New Subscription for a Driver Dialog
    if (showAssignDialog) {
        var selectedDriverId by remember { mutableStateOf(drivers.firstOrNull()?.driver?.id ?: "") }
        var selectedPlan by remember { mutableStateOf(SubscriptionPlan.MONTHLY) }
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Activate Driver Subscription", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Plan:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SubscriptionPlan.entries.forEach { plan ->
                            val price = if (plan == SubscriptionPlan.MONTHLY) settings.monthlySubscriptionPrice else settings.quarterlySubscriptionPrice
                            val sel = selectedPlan == plan
                            OutlinedButton(
                                onClick = { selectedPlan = plan },
                                border = BorderStroke(1.5.dp, if (sel) PrimaryRed else BorderGray),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = if (sel) SoftRoseSurface else PureWhite),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${if (plan == SubscriptionPlan.MONTHLY) "Monthly" else "Quarterly"}\n${formatCurrency(price)}", color = MainText, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text("Select Driver:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    AdminFilterChipRow(
                        options = drivers.map { it.driver.fullName },
                        selectedOption = drivers.find { it.driver.id == selectedDriverId }?.driver?.fullName ?: "",
                        onSelect = { name ->
                            drivers.find { it.driver.fullName == name }?.let { selectedDriverId = it.driver.id }
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = selectedDriverId.isNotBlank(),
                    onClick = {
                        onActivatePlan(selectedDriverId, selectedPlan)
                        showAssignDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    Text("Activate Now", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssignDialog = false }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }
}

@Composable
private fun PlanInfoChip(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SoftRoseSurface
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
            Text(subtitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryRed)
        }
    }
}

// ==================== 9. PAYMENT MANAGEMENT ====================

@Composable
fun AdminPaymentsScreen(
    payments: List<PaymentAdminBundle>
) {
    var typeFilter by remember { mutableStateOf("All Types") }
    var statusFilter by remember { mutableStateOf("All Status") }
    var dateFilter by remember { mutableStateOf("All Dates") }

    val now = System.currentTimeMillis()
    val dayMs = 86_400_000L

    val filtered = remember(payments, typeFilter, statusFilter, dateFilter) {
        payments.filter { item ->
            val typeMatch = when (typeFilter) {
                "Customer Rides" -> !item.isSubscriptionPayment
                "Driver Subscriptions" -> item.isSubscriptionPayment
                else -> true
            }
            val statusMatch = when (statusFilter) {
                "Completed" -> item.payment.status == PaymentStatus.COMPLETED
                "Pending" -> item.payment.status == PaymentStatus.PENDING
                "Refunded" -> item.payment.status == PaymentStatus.REFUNDED
                else -> true
            }
            val dateMatch = when (dateFilter) {
                "Today" -> now - item.payment.createdAt <= dayMs
                "Last 7 Days" -> now - item.payment.createdAt <= 7 * dayMs
                "Last 30 Days" -> now - item.payment.createdAt <= 30 * dayMs
                else -> true
            }
            typeMatch && statusMatch && dateMatch
        }
    }

    val totalCollected = remember(filtered) {
        filtered.filter { it.payment.status == PaymentStatus.COMPLETED }.sumOf { it.payment.amount }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        DemoPillBadge("SIMULATED PAYMENTS LEDGER")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Total Collected Revenue (Filtered)", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        Text(
                            text = formatCurrency(totalCollected),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryRed
                        )
                    }
                    Icon(Icons.Filled.Payments, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(34.dp))
                }
            }
        }

        item {
            AdminFilterChipRow(
                options = listOf("All Types", "Customer Rides", "Driver Subscriptions"),
                selectedOption = typeFilter,
                onSelect = { typeFilter = it }
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All Status", "Completed", "Pending", "Refunded"),
                selectedOption = statusFilter,
                onSelect = { statusFilter = it }
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All Dates", "Today", "Last 7 Days", "Last 30 Days"),
                selectedOption = dateFilter,
                onSelect = { dateFilter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} payment record(s)",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.payment.id }) { item ->
            val p = item.payment
            val (bg, fg) = when (p.status) {
                PaymentStatus.COMPLETED -> SuccessGreenLight to SuccessGreen
                PaymentStatus.PENDING -> WarningAmberLight to WarningAmber
                PaymentStatus.REFUNDED -> InfoBlueLight to InfoBlue
            }
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${p.id.uppercase()} • ${if (item.isSubscriptionPayment) "Driver Subscription" else "Customer Ride"}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                            Text("Payer: ${item.payerName} • Ref: ${p.referenceCode}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                        }
                        Text(
                            text = formatCurrency(p.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryRed
                        )
                    }
                    HorizontalDivider(color = BorderGray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${p.method} • ${formatAdminDateTime(p.createdAt)}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        AdminStatusBadge(p.status.label, bg, fg)
                    }
                }
            }
        }
    }
}
