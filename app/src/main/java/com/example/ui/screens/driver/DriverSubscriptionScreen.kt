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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Subscription
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SubscriptionStatus
import com.example.data.repository.VisibilityAccessStatus
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatShortDate(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))

@Composable
fun DriverSubscriptionScreen(
    subscriptions: List<Subscription>,
    visibilityStatus: VisibilityAccessStatus,
    monthlyPrice: Double = SubscriptionPlan.MONTHLY.price,
    quarterlyPrice: Double = SubscriptionPlan.QUARTERLY.price,
    onPurchasePlan: (SubscriptionPlan, String, (Subscription) -> Unit) -> Unit,
    onSimulateExpiry: () -> Unit
) {
    val activeSub = subscriptions.firstOrNull { it.isCurrentlyValid() }
    var checkoutPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var successSubscription by remember { mutableStateOf<Subscription?>(null) }

    fun priceFor(plan: SubscriptionPlan): Double = when (plan) {
        SubscriptionPlan.MONTHLY -> monthlyPrice
        SubscriptionPlan.QUARTERLY -> quarterlyPrice
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Partner Subscription",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = "Keep an active plan so your vehicle appears in Customer search",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
        }

        // Active / Expired Current Subscription Status Banner
        item {
            if (activeSub != null) {
                val remaining = activeSub.remainingDays()
                val progress = (remaining.toFloat() / activeSub.durationDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(PrimaryRed, SecondaryRed, DeepCrimson)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = PureWhite.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "ACTIVE PLAN",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "$remaining Days Left",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                            }
                            Text(
                                text = activeSub.planName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Start: ${formatShortDate(activeSub.startDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.88f)
                                )
                                Text(
                                    text = "Expires: ${formatShortDate(activeSub.endDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.88f)
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = PureWhite,
                                trackColor = PureWhite.copy(alpha = 0.25f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { checkoutPlan = SubscriptionPlan.QUARTERLY },
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Renew / Upgrade", color = PrimaryRed, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onSimulateExpiry,
                                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("simulate_expiry_button")
                                ) {
                                    Icon(Icons.Filled.TimerOff, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Test Expiry", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            } else {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Subscription Expired or Inactive",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryRed
                            )
                        }
                        Text(
                            text = "Your vehicle is currently hidden from Customer vehicle search. Select a Monthly or Quarterly demo plan below to reactivate immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
            }
        }

        // Customer Search Visibility Checklist (Access Control Transparency)
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Customer Search Visibility Rules",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    VisibilityCheckRow("Driver Approved", visibilityStatus.driverApproved)
                    VisibilityCheckRow("Vehicle Approved", visibilityStatus.vehicleApproved)
                    VisibilityCheckRow("Subscription Active", visibilityStatus.subscriptionActive)
                    VisibilityCheckRow("Driver Online", visibilityStatus.driverOnline)
                    HorizontalDivider(color = BorderGray)
                    Text(
                        text = if (visibilityStatus.isVisibleToCustomers) {
                            "Status: LIVE — Customers can see and book your vehicle."
                        } else {
                            "Status: HIDDEN — Complete all 4 checks above to appear in Customer search."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (visibilityStatus.isVisibleToCustomers) SuccessGreen else SecondaryRed
                    )
                }
            }
        }

        // Plan Cards: Monthly ₹299/30d and Quarterly ₹799/90d
        item {
            Text(
                text = "Available Demo Plans",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        }

        items(SubscriptionPlan.entries) { plan ->
            val isRecommended = plan == SubscriptionPlan.QUARTERLY
            val planPrice = priceFor(plan)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sub_plan_${plan.code}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(
                    width = if (isRecommended) 1.8.dp else 1.dp,
                    color = if (isRecommended) PrimaryRed else BorderGray
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isRecommended) 3.dp else 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (isRecommended) {
                                DemoPillBadge("BEST VALUE • 90 DAYS")
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MainText
                            )
                            Text(
                                text = plan.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(planPrice),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryRed
                            )
                            Text(
                                text = "/ ${plan.durationDays} Days",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryText
                            )
                        }
                    }

                    HorizontalDivider(color = BorderGray)

                    plan.perks.forEach { perk ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(perk, style = MaterialTheme.typography.bodySmall, color = MainText)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    RedPrimaryButton(
                        text = "Select ${formatCurrency(planPrice)} Plan (Demo)",
                        onClick = { checkoutPlan = plan },
                        icon = Icons.Filled.CardMembership,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "select_plan_${plan.code}"
                    )
                }
            }
        }

        // Subscription History
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Subscription History (${subscriptions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
            }
        }

        if (subscriptions.isEmpty()) {
            item {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No past subscription purchases yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(subscriptions, key = { it.id }) { sub ->
                val (bg, fg) = when (sub.status) {
                    SubscriptionStatus.ACTIVE -> SuccessGreenLight to SuccessGreen
                    SubscriptionStatus.PENDING -> WarningAmberLight to WarningAmber
                    SubscriptionStatus.EXPIRED -> SoftRoseSurface to SecondaryRed
                }
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.planName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
                            Text(
                                text = "${formatShortDate(sub.startDate)} → ${formatShortDate(sub.endDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                text = "Ref: ${sub.paymentReference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatCurrency(sub.monthlyFee), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(shape = RoundedCornerShape(999.dp), color = bg) {
                                Text(
                                    text = sub.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Simulated Payment Checkout Modal
    checkoutPlan?.let { plan ->
        SimulatedSubscriptionCheckoutDialog(
            plan = plan,
            configuredPrice = priceFor(plan),
            onDismiss = { checkoutPlan = null },
            onPayNow = { method ->
                onPurchasePlan(plan, method) { activated ->
                    checkoutPlan = null
                    successSubscription = activated
                }
            }
        )
    }

    // Payment Success & Activation Dialog
    successSubscription?.let { sub ->
        AlertDialog(
            onDismissRequest = { successSubscription = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(24.dp),
            title = null,
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    DemoPillBadge("SIMULATED PAYMENT SUCCESS")
                    Text(
                        text = "${sub.planName} Activated!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MainText
                    )
                    Text(
                        text = "Paid ${formatCurrency(sub.monthlyFee)} • Valid for ${sub.durationDays} Days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Start: ${formatShortDate(sub.startDate)}\nExpiry: ${formatShortDate(sub.endDate)}\nRef: ${sub.paymentReference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { successSubscription = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("sub_success_done_button")
                ) {
                    Text("Done", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun VisibilityCheckRow(label: String, passed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = if (passed) SuccessGreen else SecondaryRed,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = if (passed) MainText else SecondaryRed
        )
    }
}

@Composable
private fun SimulatedSubscriptionCheckoutDialog(
    plan: SubscriptionPlan,
    configuredPrice: Double,
    onDismiss: () -> Unit,
    onPayNow: (String) -> Unit
) {
    val methods = listOf("UPI Demo", "Demo Debit/Credit Card", "Demo NetBanking", "Driver Wallet (Demo)")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var processing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!processing) onDismiss() },
        containerColor = PureWhite,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column {
                DemoPillBadge("SIMULATED CHECKOUT • NO REAL CHARGE")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pay ${formatCurrency(configuredPrice)} for ${plan.durationDays} Days",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
                methods.forEach { method ->
                    val chosen = selectedMethod == method
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) SoftRoseSurface else LightBlushBackground,
                        border = BorderStroke(1.dp, if (chosen) PrimaryRed else BorderGray),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !processing) { selectedMethod = method }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (chosen) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (chosen) PrimaryRed else SecondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(method, style = MaterialTheme.typography.bodySmall, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                if (processing) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = PrimaryRed, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Processing simulated payment...", style = MaterialTheme.typography.bodySmall, color = PrimaryRed)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !processing,
                onClick = {
                    processing = true
                    onPayNow(selectedMethod)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_simulated_sub_payment")
            ) {
                Text("Pay ${formatCurrency(configuredPrice)} (Demo)", color = PureWhite, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(enabled = !processing, onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        }
    )
}
