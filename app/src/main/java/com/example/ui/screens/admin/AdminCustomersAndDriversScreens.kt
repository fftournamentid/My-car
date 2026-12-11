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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomerAdminBundle
import com.example.data.model.DriverAdminBundle
import com.example.data.model.VerificationStatus
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedRouteCard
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
import com.example.ui.theme.WarningAmberLight

// ==================== 4. CUSTOMER MANAGEMENT ====================

@Composable
fun AdminCustomersScreen(
    customers: List<CustomerAdminBundle>,
    onToggleCustomerActive: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var selectedCustomer by remember { mutableStateOf<CustomerAdminBundle?>(null) }

    val filtered = remember(customers, query, filter) {
        customers.filter { item ->
            val q = query.trim()
            val qMatch = q.isEmpty() ||
                item.customer.fullName.contains(q, ignoreCase = true) ||
                item.customer.email.contains(q, ignoreCase = true) ||
                item.customer.phone.contains(q, ignoreCase = true)
            val fMatch = when (filter) {
                "Active" -> item.isAccountActive
                "Inactive" -> !item.isAccountActive
                else -> true
            }
            qMatch && fMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSearchBar(
                query = query,
                placeholder = "Search customer by name, email, or phone",
                onQueryChange = { query = it },
                testTag = "admin_customer_search"
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All", "Active", "Inactive"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} of ${customers.size} customers",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.customer.id }) { item ->
            RedRouteCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedCustomer = item }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(item.customer.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.customer.fullName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.customer.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            Text("${item.customer.email} • ${item.customer.phone}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            Text("Joined ${formatAdminDate(item.customer.createdAt)}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        AdminStatusBadge(
                            label = if (item.isAccountActive) "Active" else "Inactive",
                            bgColor = if (item.isAccountActive) SuccessGreenLight else SoftRoseSurface,
                            fgColor = if (item.isAccountActive) SuccessGreen else SecondaryRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmallStatBox("Total Rides", item.totalBookings.toString(), Modifier.weight(1f))
                        SmallStatBox("Completed", item.completedBookings.toString(), Modifier.weight(1f))
                        SmallStatBox("Cancelled", item.cancelledBookings.toString(), Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedCustomer = item },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderGray),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Profile & History", color = MainText, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onToggleCustomerActive(item.customer.userId, !item.isAccountActive) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (item.isAccountActive) SecondaryRed else SuccessGreen
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_toggle_customer_${item.customer.id}")
                        ) {
                            Text(
                                text = if (item.isAccountActive) "Deactivate" else "Activate",
                                color = PureWhite,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    selectedCustomer?.let { current ->
        val latest = customers.find { it.customer.id == current.customer.id } ?: current
        AlertDialog(
            onDismissRequest = { selectedCustomer = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Column {
                    Text(latest.customer.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Registered ${formatAdminDate(latest.customer.createdAt)}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Email: ${latest.customer.email}", style = MaterialTheme.typography.bodySmall, color = MainText)
                    Text("Phone: ${latest.customer.phone}", style = MaterialTheme.typography.bodySmall, color = MainText)
                    Text("Home: ${latest.customer.homeAddress}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text("Work: ${latest.customer.workAddress}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text(
                        text = "Rides: ${latest.totalBookings} total • ${latest.completedBookings} completed • ${latest.cancelledBookings} cancelled",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed
                    )
                    HorizontalDivider(color = BorderGray)
                    Text("Booking History (${latest.bookings.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (latest.bookings.isEmpty()) {
                        Text("No rides booked yet.", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    } else {
                        latest.bookings.take(6).forEach { b ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LightBlushBackground,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${b.bookingCode} • ${formatCurrency(b.fareAmount)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        BookingStatusPill(b.status)
                                    }
                                    Text("${b.pickupAddress} → ${b.destinationAddress}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                                    Text(formatAdminDateTime(b.createdAt), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onToggleCustomerActive(latest.customer.userId, !latest.isAccountActive) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (latest.isAccountActive) SecondaryRed else SuccessGreen)
                ) {
                    Text(if (latest.isAccountActive) "Deactivate Account" else "Activate Account", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCustomer = null }) { Text("Close", color = SecondaryText) }
            }
        )
    }
}

// ==================== 5. DRIVER MANAGEMENT ====================

@Composable
fun AdminDriversScreen(
    drivers: List<DriverAdminBundle>,
    onApproveDriver: (String) -> Unit,
    onRejectDriver: (String, String) -> Unit,
    onSetDriverActive: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var selectedDriver by remember { mutableStateOf<DriverAdminBundle?>(null) }
    var rejectTargetDriverId by remember { mutableStateOf<String?>(null) }
    var rejectReason by remember { mutableStateOf("DEMO document unclear — please re-upload") }

    val filtered = remember(drivers, query, filter) {
        drivers.filter { item ->
            val q = query.trim()
            val qMatch = q.isEmpty() ||
                item.driver.fullName.contains(q, ignoreCase = true) ||
                item.driver.email.contains(q, ignoreCase = true) ||
                item.driver.phone.contains(q, ignoreCase = true) ||
                (item.vehicle?.registrationNumber?.contains(q, ignoreCase = true) == true)
            val fMatch = when (filter) {
                "Pending" -> item.driver.verificationStatus == VerificationStatus.PENDING
                "Approved" -> item.driver.verificationStatus == VerificationStatus.APPROVED
                "Rejected" -> item.driver.verificationStatus == VerificationStatus.REJECTED
                "Suspended" -> !item.isUserAccountActive || !item.driver.isActive
                else -> true
            }
            qMatch && fMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSearchBar(
                query = query,
                placeholder = "Search driver by name, email, or phone",
                onQueryChange = { query = it },
                testTag = "admin_driver_search"
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All", "Pending", "Approved", "Rejected", "Suspended"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} of ${drivers.size} drivers",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.driver.id }) { item ->
            val (vBg, vFg) = when (item.driver.verificationStatus) {
                VerificationStatus.APPROVED -> SuccessGreenLight to SuccessGreen
                VerificationStatus.PENDING -> WarningAmberLight to WarningAmber
                VerificationStatus.REJECTED -> SoftRoseSurface to SecondaryRed
            }
            RedRouteCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedDriver = item }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(item.driver.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.driver.fullName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.driver.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            Text("${item.driver.email} • ${item.driver.phone}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                Text(
                                    text = " ${String.format("%.1f", item.driver.rating)} • ${item.driver.totalTrips} trips • ${item.vehicle?.registrationNumber ?: "No vehicle"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                            }
                        }
                        AdminStatusBadge(item.driver.verificationStatus.label, vBg, vFg)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val subActive = item.activeSubscription != null
                        AdminStatusBadge(
                            label = if (subActive) "Plan: ${item.activeSubscription?.remainingDays()}d left" else "No Active Plan",
                            bgColor = if (subActive) SuccessGreenLight else WarningAmberLight,
                            fgColor = if (subActive) SuccessGreen else WarningAmber
                        )
                        AdminStatusBadge(
                            label = if (item.isUserAccountActive && item.driver.isActive) "Active" else "Suspended",
                            bgColor = if (item.isUserAccountActive && item.driver.isActive) SuccessGreenLight else SoftRoseSurface,
                            fgColor = if (item.isUserAccountActive && item.driver.isActive) SuccessGreen else SecondaryRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (item.driver.verificationStatus != VerificationStatus.APPROVED) {
                            Button(
                                onClick = { onApproveDriver(item.driver.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_approve_driver_${item.driver.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (item.driver.verificationStatus != VerificationStatus.REJECTED) {
                            OutlinedButton(
                                onClick = {
                                    rejectTargetDriverId = item.driver.id
                                    rejectReason = "DEMO document unclear — please re-upload"
                                },
                                border = BorderStroke(1.dp, SecondaryRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject", color = SecondaryRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = { selectedDriver = item },
                            border = BorderStroke(1.dp, BorderGray),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Details", color = MainText, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    selectedDriver?.let { current ->
        val latest = drivers.find { it.driver.id == current.driver.id } ?: current
        AlertDialog(
            onDismissRequest = { selectedDriver = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Column {
                    Text(latest.driver.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${latest.driver.email} • ${latest.driver.phone}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DemoPillBadge("VERIFICATION: ${latest.driver.verificationStatus.label.uppercase()}")
                    Text("Address: ${latest.driver.address}, ${latest.driver.city}", style = MaterialTheme.typography.bodySmall)
                    Text("Licence #: ${latest.driver.licenseNumber}", style = MaterialTheme.typography.bodySmall)
                    Text("Rating: ★ ${String.format("%.1f", latest.driver.rating)} (${latest.driver.totalTrips} trips)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)

                    HorizontalDivider(color = BorderGray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Uploaded DEMO Documents", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("• DL: ${latest.driver.drivingLicenceDoc} (DEMO)", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text("• RC: ${latest.driver.rcDoc} (DEMO)", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text("• Insurance: ${latest.driver.insuranceDoc} (DEMO)", style = MaterialTheme.typography.bodySmall, color = SecondaryText)

                    HorizontalDivider(color = BorderGray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Vehicle & Subscription", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    latest.vehicle?.let { v ->
                        Text("${v.make} ${v.model} (${v.category.displayName}) • ${v.registrationNumber}", style = MaterialTheme.typography.bodySmall)
                        Text("Color: ${v.color} • Verification: ${v.verificationStatus.label}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    }
                    Text(
                        text = latest.activeSubscription?.let {
                            "Active Plan: ${it.planName} (${it.remainingDays()} days left)"
                        } ?: "Subscription: No active plan",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (latest.activeSubscription != null) SuccessGreen else SecondaryRed
                    )

                    HorizontalDivider(color = BorderGray)
                    Text("Bookings (${latest.bookings.size}) & Reviews (${latest.reviews.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    latest.reviews.take(4).forEach { rev ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LightBlushBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("★ ${rev.customerRating}/5 • ${rev.bookingCode}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimaryRed)
                                Text(rev.customerReview ?: "Great ride!", style = MaterialTheme.typography.bodySmall, color = MainText)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val isActive = latest.isUserAccountActive && latest.driver.isActive
                    OutlinedButton(
                        onClick = { onSetDriverActive(latest.driver.id, !isActive) },
                        border = BorderStroke(1.dp, if (isActive) SecondaryRed else SuccessGreen)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = if (isActive) SecondaryRed else SuccessGreen, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isActive) "Suspend" else "Activate", color = if (isActive) SecondaryRed else SuccessGreen)
                    }
                    if (latest.driver.verificationStatus != VerificationStatus.APPROVED) {
                        Button(
                            onClick = { onApproveDriver(latest.driver.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("Approve", color = PureWhite)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDriver = null }) { Text("Close", color = SecondaryText) }
            }
        )
    }

    rejectTargetDriverId?.let { drvId ->
        AlertDialog(
            onDismissRequest = { rejectTargetDriverId = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Reject Driver Verification", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Provide a reason for rejecting this driver partner:", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Rejection Reason") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRejectDriver(drvId, rejectReason)
                        rejectTargetDriverId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryRed)
                ) {
                    Text("Reject Driver", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTargetDriverId = null }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }
}

@Composable
private fun SmallStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = LightBlushBackground
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
        }
    }
}
