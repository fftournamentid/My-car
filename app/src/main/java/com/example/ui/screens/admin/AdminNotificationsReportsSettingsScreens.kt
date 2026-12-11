package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminNotificationLog
import com.example.data.model.AdminReportsSummary
import com.example.data.model.AdminSettings
import com.example.data.model.User
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedPrimaryButton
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

// ==================== 12. NOTIFICATION MANAGEMENT ====================

@Composable
fun AdminNotificationsScreen(
    users: List<User>,
    logs: List<AdminNotificationLog>,
    onSendNotification: (audienceMode: String, selectedUserId: String?, title: String, message: String) -> Unit
) {
    var audienceLabel by remember { mutableStateOf("All Customers") }
    var selectedUserId by remember(users) { mutableStateOf(users.firstOrNull()?.id) }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Demo Notification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MainText)
                    }
                    Text(
                        text = "Notifications appear immediately inside the targeted Customer or Driver in-app Notifications screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )

                    AdminFilterChipRow(
                        options = listOf("All Customers", "All Drivers", "Selected User"),
                        selectedOption = audienceLabel,
                        onSelect = { audienceLabel = it }
                    )

                    if (audienceLabel == "Selected User" && users.isNotEmpty()) {
                        Text("Pick Recipient:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MainText)
                        val selectedName = users.find { it.id == selectedUserId }?.let { "${it.fullName} (${it.role.name.lowercase()})" } ?: ""
                        AdminFilterChipRow(
                            options = users.map { "${it.fullName} (${it.role.name.lowercase()})" },
                            selectedOption = selectedName,
                            onSelect = { picked ->
                                users.find { "${it.fullName} (${it.role.name.lowercase()})" == picked }?.let {
                                    selectedUserId = it.id
                                }
                            }
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Notification Title") },
                        placeholder = { Text("e.g., Weekend Ride Offer or Fleet Update") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_title_input")
                    )

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Notification Message") },
                        placeholder = { Text("Enter message content...") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_message_input")
                    )

                    RedPrimaryButton(
                        text = "Send Demo Notification",
                        icon = Icons.AutoMirrored.Filled.Send,
                        enabled = title.isNotBlank() && message.isNotBlank(),
                        onClick = {
                            val mode = when (audienceLabel) {
                                "All Customers" -> "ALL_CUSTOMERS"
                                "All Drivers" -> "ALL_DRIVERS"
                                else -> "SINGLE_USER"
                            }
                            onSendNotification(mode, selectedUserId, title, message)
                            title = ""
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_send_notification_button"
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Notification History (${logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
            }
        }

        items(logs, key = { it.id }) { log ->
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText, modifier = Modifier.weight(1f))
                        AdminStatusBadge("${log.audienceLabel} (${log.targetCount})", SoftRoseSurface, PrimaryRed)
                    }
                    Text(log.message, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text(formatAdminDateTime(log.createdAt), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                }
            }
        }
    }
}

// ==================== 13. REPORTS AND ANALYTICS ====================

@Composable
fun AdminReportsScreen(
    reports: AdminReportsSummary
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bookings Velocity Report
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Booking Activity Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReportMetricTile("Total", reports.totalBookings.toString(), PrimaryRed, SoftRoseSurface, Modifier.weight(1f))
                        ReportMetricTile("Daily", reports.dailyBookings.toString(), InfoBlue, InfoBlueLight, Modifier.weight(1f))
                        ReportMetricTile("Weekly", reports.weeklyBookings.toString(), WarningAmber, WarningAmberLight, Modifier.weight(1f))
                        ReportMetricTile("Monthly", reports.monthlyBookings.toString(), SuccessGreen, SuccessGreenLight, Modifier.weight(1f))
                    }

                    SimpleBarChart(
                        items = listOf(
                            BarItem("Daily", reports.dailyBookings.toFloat(), InfoBlue),
                            BarItem("Weekly", reports.weeklyBookings.toFloat(), WarningAmber),
                            BarItem("Monthly", reports.monthlyBookings.toFloat(), PrimaryRed),
                            BarItem("Completed", reports.completedBookings.toFloat(), SuccessGreen),
                            BarItem("Cancelled", reports.cancelledBookings.toFloat(), SecondaryRed)
                        )
                    )
                }
            }
        }

        // Revenue Report
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Revenue Report (Simulated)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReportMetricTile("Ride Rev", formatCurrency(reports.rideRevenue), InfoBlue, InfoBlueLight, Modifier.weight(1f))
                        ReportMetricTile("Sub Rev", formatCurrency(reports.subscriptionRevenue), SuccessGreen, SuccessGreenLight, Modifier.weight(1f))
                        ReportMetricTile("Total", formatCurrency(reports.totalRevenue), PrimaryRed, SoftRoseSurface, Modifier.weight(1f))
                    }
                    SimpleBarChart(
                        items = listOf(
                            BarItem("Rides", reports.rideRevenue.toFloat(), InfoBlue),
                            BarItem("Subscriptions", reports.subscriptionRevenue.toFloat(), SuccessGreen),
                            BarItem("Total", reports.totalRevenue.toFloat(), PrimaryRed)
                        )
                    )
                }
            }
        }

        // Registration & Subscription Reports
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Registrations & Subscriptions Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                    HorizontalDivider(color = BorderGray)
                    ReportLine("Total Registered Customers", "${reports.totalCustomers} (${reports.newCustomersLast30d} in last 30d)")
                    ReportLine("Total Registered Drivers", "${reports.totalDrivers} partners")
                    ReportLine("Driver Verification Breakdown", "${reports.approvedDrivers} Approved • ${reports.pendingDrivers} Pending • ${reports.rejectedDrivers} Rejected")
                    ReportLine("Subscription Status", "${reports.activeSubscriptions} Active • ${reports.expiredSubscriptions} Expired")
                    ReportLine("Plan Split", "${reports.monthlyPlansCount} Monthly • ${reports.quarterlyPlansCount} Quarterly")
                    ReportLine("Completed vs Cancelled Rides", "${reports.completedBookings} Completed • ${reports.cancelledBookings} Cancelled")
                }
            }
        }

        // Bookings by Vehicle Category
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bookings by Vehicle Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                    SimpleBarChart(
                        items = reports.bookingsByCategory.entries.map { (cat, count) ->
                            BarItem(cat.displayName, count.toFloat(), PrimaryRed)
                        }
                    )
                }
            }
        }
    }
}

private data class BarItem(val label: String, val value: Float, val color: Color)

@Composable
private fun SimpleBarChart(items: List<BarItem>) {
    val maxVal = (items.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(LightBlushBackground, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (items.isEmpty()) return@Canvas
                val slotWidth = size.width / items.size
                val barWidth = (slotWidth * 0.55f).coerceAtMost(48.dp.toPx())
                items.forEachIndexed { idx, item ->
                    val ratio = (item.value / maxVal).coerceIn(0.06f, 1f)
                    val barHeight = size.height * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barHeight
                    drawRoundRect(
                        color = item.color,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.value.toInt().toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportMetricTile(
    label: String,
    value: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SecondaryText, maxLines = 1)
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SecondaryText, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MainText)
    }
}

// ==================== 14. ADMIN SETTINGS ====================

@Composable
fun AdminSettingsScreen(
    settings: AdminSettings,
    onSaveSettings: (AdminSettings) -> Unit,
    onLogout: () -> Unit
) {
    var appName by remember(settings) { mutableStateOf(settings.appName) }
    var monthlyPrice by remember(settings) { mutableStateOf(settings.monthlySubscriptionPrice.toInt().toString()) }
    var quarterlyPrice by remember(settings) { mutableStateOf(settings.quarterlySubscriptionPrice.toInt().toString()) }
    var commission by remember(settings) { mutableStateOf(settings.bookingCommissionPercent.toInt().toString()) }
    var supportEmail by remember(settings) { mutableStateOf(settings.supportEmail) }
    var supportPhone by remember(settings) { mutableStateOf(settings.supportPhone) }
    var whatsappNumber by remember(settings) { mutableStateOf(settings.whatsappSupportNumber) }
    var maintenanceMode by remember(settings) { mutableStateOf(settings.maintenanceMode) }
    var autoApproveVehicles by remember(settings) { mutableStateOf(settings.autoApproveNewVehicles) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DemoPillBadge("ADMIN ONLY • PERSISTED LOCALLY")
                    Text("Platform & Pricing Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)

                    OutlinedTextField(
                        value = appName,
                        onValueChange = { appName = it },
                        label = { Text("App Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth().testTag("admin_setting_app_name")
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = monthlyPrice,
                            onValueChange = { monthlyPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Monthly Plan (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.weight(1f).testTag("admin_setting_monthly_price")
                        )
                        OutlinedTextField(
                            value = quarterlyPrice,
                            onValueChange = { quarterlyPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Quarterly Plan (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.weight(1f).testTag("admin_setting_quarterly_price")
                        )
                    }

                    OutlinedTextField(
                        value = commission,
                        onValueChange = { commission = it.filter { c -> c.isDigit() } },
                        label = { Text("Booking Commission (%)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = BorderGray)
                    Text("Demo Support Contact Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)

                    OutlinedTextField(
                        value = supportEmail,
                        onValueChange = { supportEmail = it },
                        label = { Text("Support Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supportPhone,
                        onValueChange = { supportPhone = it },
                        label = { Text("Support Helpline Phone") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsappNumber,
                        onValueChange = { whatsappNumber = it },
                        label = { Text("WhatsApp Business Demo Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = BorderGray)
                    Text("Basic App Controls", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Maintenance Mode (Demo)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Display maintenance flag for demo testing", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        Switch(
                            checked = maintenanceMode,
                            onCheckedChange = { maintenanceMode = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryRed, checkedThumbColor = PureWhite)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Approve New Demo Vehicles", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Streamline demo vehicle approvals", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        Switch(
                            checked = autoApproveVehicles,
                            onCheckedChange = { autoApproveVehicles = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryRed, checkedThumbColor = PureWhite)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    RedPrimaryButton(
                        text = "Save Admin Settings",
                        icon = Icons.Filled.Save,
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    appName = appName.trim().ifBlank { "RedRoute" },
                                    monthlySubscriptionPrice = monthlyPrice.toDoubleOrNull() ?: settings.monthlySubscriptionPrice,
                                    quarterlySubscriptionPrice = quarterlyPrice.toDoubleOrNull() ?: settings.quarterlySubscriptionPrice,
                                    bookingCommissionPercent = commission.toDoubleOrNull() ?: settings.bookingCommissionPercent,
                                    supportEmail = supportEmail.trim(),
                                    supportPhone = supportPhone.trim(),
                                    whatsappSupportNumber = whatsappNumber.trim(),
                                    maintenanceMode = maintenanceMode,
                                    autoApproveNewVehicles = autoApproveVehicles
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_save_settings_button"
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.5.dp, SecondaryRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_settings_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SecondaryRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out of Admin Panel", color = SecondaryRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}
