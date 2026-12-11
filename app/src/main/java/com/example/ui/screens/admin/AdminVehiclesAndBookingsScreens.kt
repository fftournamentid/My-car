package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.VehicleAdminBundle
import com.example.data.model.VehicleCategory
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

// ==================== 6. VEHICLE MANAGEMENT ====================

@Composable
fun AdminVehiclesScreen(
    vehicles: List<VehicleAdminBundle>,
    onSetVerification: (String, VerificationStatus) -> Unit,
    onToggleListing: (String, Boolean) -> Unit,
    onEditVehicle: (
        vehicleId: String,
        category: VehicleCategory,
        make: String,
        model: String,
        color: String,
        registrationNumber: String,
        rcNumber: String,
        insuranceNumber: String,
        acAvailable: Boolean
    ) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var editingVehicle by remember { mutableStateOf<VehicleAdminBundle?>(null) }

    val filtered = remember(vehicles, query, filter) {
        vehicles.filter { item ->
            val q = query.trim()
            val qMatch = q.isEmpty() ||
                item.vehicle.registrationNumber.contains(q, ignoreCase = true) ||
                item.vehicle.make.contains(q, ignoreCase = true) ||
                item.vehicle.model.contains(q, ignoreCase = true) ||
                (item.driver?.fullName?.contains(q, ignoreCase = true) == true)
            val fMatch = when (filter) {
                "Approved" -> item.vehicle.verificationStatus == VerificationStatus.APPROVED
                "Pending" -> item.vehicle.verificationStatus == VerificationStatus.PENDING
                "Rejected" -> item.vehicle.verificationStatus == VerificationStatus.REJECTED
                "Active Listing" -> item.vehicle.isAvailable
                "Inactive" -> !item.vehicle.isAvailable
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
                placeholder = "Search by registration number or driver name",
                onQueryChange = { query = it },
                testTag = "admin_vehicle_search"
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All", "Approved", "Pending", "Rejected", "Active Listing", "Inactive"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} of ${vehicles.size} fleet vehicles",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.vehicle.id }) { item ->
            val v = item.vehicle
            val (vBg, vFg) = when (v.verificationStatus) {
                VerificationStatus.APPROVED -> SuccessGreenLight to SuccessGreen
                VerificationStatus.PENDING -> WarningAmberLight to WarningAmber
                VerificationStatus.REJECTED -> SoftRoseSurface to SecondaryRed
            }
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${v.make} ${v.model}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            }
                            Text(
                                text = "${v.category.displayName} • ${v.registrationNumber} • ${v.color}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryRed,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Owner: ${item.driver?.fullName ?: "Unassigned"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        AdminStatusBadge(v.verificationStatus.label, vBg, vFg)
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LightBlushBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Uploaded DEMO Vehicle Docs", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MainText)
                            Text("RC: ${v.rcNumber} (${item.driver?.rcDoc ?: "DEMO_RC.pdf"})", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text("Insurance: ${v.insuranceNumber} (${item.driver?.insuranceDoc ?: "DEMO_INS.pdf"})", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (v.isAvailable) "Listing Active (Visible if Eligible)" else "Listing Deactivated (Hidden)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (v.isAvailable) SuccessGreen else SecondaryRed
                        )
                        Switch(
                            checked = v.isAvailable,
                            onCheckedChange = { onToggleListing(v.id, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryRed, checkedThumbColor = PureWhite),
                            modifier = Modifier.testTag("admin_vehicle_toggle_${v.id}")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (v.verificationStatus != VerificationStatus.APPROVED) {
                            Button(
                                onClick = { onSetVerification(v.id, VerificationStatus.APPROVED) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (v.verificationStatus != VerificationStatus.REJECTED) {
                            OutlinedButton(
                                onClick = { onSetVerification(v.id, VerificationStatus.REJECTED) },
                                border = BorderStroke(1.dp, SecondaryRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject", color = SecondaryRed, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedButton(
                            onClick = { editingVehicle = item },
                            border = BorderStroke(1.dp, BorderGray),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = MainText)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", color = MainText, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    editingVehicle?.let { bundle ->
        val v = bundle.vehicle
        var category by remember(v.id) { mutableStateOf(v.category) }
        var make by remember(v.id) { mutableStateOf(v.make) }
        var model by remember(v.id) { mutableStateOf(v.model) }
        var color by remember(v.id) { mutableStateOf(v.color) }
        var regNo by remember(v.id) { mutableStateOf(v.registrationNumber) }
        var rcNo by remember(v.id) { mutableStateOf(v.rcNumber) }
        var insNo by remember(v.id) { mutableStateOf(v.insuranceNumber) }
        var ac by remember(v.id) { mutableStateOf(v.acAvailable) }

        AlertDialog(
            onDismissRequest = { editingVehicle = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Edit Vehicle Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminFilterChipRow(
                        options = VehicleCategory.entries.map { it.displayName },
                        selectedOption = category.displayName,
                        onSelect = { name ->
                            category = VehicleCategory.entries.first { it.displayName == name }
                        }
                    )
                    OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text("Make") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Registration Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text("Color") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = rcNo, onValueChange = { rcNo = it }, label = { Text("RC Number (DEMO)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = insNo, onValueChange = { insNo = it }, label = { Text("Insurance Number (DEMO)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AC Available", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = ac,
                            onCheckedChange = { ac = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryRed, checkedThumbColor = PureWhite)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditVehicle(v.id, category, make, model, color, regNo, rcNo, insNo, ac)
                        editingVehicle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    Text("Save Vehicle", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingVehicle = null }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }
}

// ==================== 7. BOOKING MANAGEMENT ====================

@Composable
fun AdminBookingsScreen(
    bookings: List<BookingDetailsBundle>,
    onUpdateBookingStatus: (String, BookingStatus, String?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var selectedBooking by remember { mutableStateOf<BookingDetailsBundle?>(null) }

    val filtered = remember(bookings, query, filter) {
        bookings.filter { b ->
            val q = query.trim()
            val qMatch = q.isEmpty() ||
                b.booking.bookingCode.contains(q, ignoreCase = true) ||
                (b.customer?.fullName?.contains(q, ignoreCase = true) == true) ||
                (b.driver?.fullName?.contains(q, ignoreCase = true) == true) ||
                b.booking.pickupAddress.contains(q, ignoreCase = true) ||
                b.booking.destinationAddress.contains(q, ignoreCase = true)
            val fMatch = when (filter) {
                "Pending" -> b.booking.status == BookingStatus.SEARCHING
                "Driver Assigned" -> b.booking.status == BookingStatus.DRIVER_ASSIGNED
                "Accepted" -> b.booking.status == BookingStatus.ACCEPTED
                "Ongoing" -> b.booking.status == BookingStatus.DRIVER_ARRIVING || b.booking.status == BookingStatus.TRIP_STARTED
                "Completed" -> b.booking.status == BookingStatus.COMPLETED
                "Cancelled" -> b.booking.status == BookingStatus.CANCELLED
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
                placeholder = "Search booking ID, customer, driver, or route",
                onQueryChange = { query = it },
                testTag = "admin_booking_search"
            )
        }
        item {
            AdminFilterChipRow(
                options = listOf("All", "Pending", "Driver Assigned", "Accepted", "Ongoing", "Completed", "Cancelled"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} of ${bookings.size} bookings",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.booking.id }) { bundle ->
            val b = bundle.booking
            RedRouteCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedBooking = bundle }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${b.bookingCode} • ${b.vehicleCategory.displayName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            Text(formatAdminDateTime(b.createdAt), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        BookingStatusPill(b.status)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(b.pickupAddress, style = MaterialTheme.typography.bodySmall, color = MainText, maxLines = 1)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(b.destinationAddress, style = MaterialTheme.typography.bodySmall, color = MainText, maxLines = 1)
                    }

                    HorizontalDivider(color = BorderGray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Customer: ${bundle.customer?.fullName ?: b.customerId}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text("Driver: ${bundle.driver?.fullName ?: b.driverId}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatCurrency(b.fareAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
                            Text(b.paymentMethod, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                    }
                }
            }
        }
    }

    selectedBooking?.let { current ->
        val latest = bookings.find { it.booking.id == current.booking.id } ?: current
        val b = latest.booking
        var chosenStatus by remember(b.id, b.status) { mutableStateOf(b.status) }
        val statusChoices = listOf(
            "Pending" to BookingStatus.SEARCHING,
            "Driver Assigned" to BookingStatus.DRIVER_ASSIGNED,
            "Accepted" to BookingStatus.ACCEPTED,
            "Ongoing" to BookingStatus.TRIP_STARTED,
            "Completed" to BookingStatus.COMPLETED,
            "Cancelled" to BookingStatus.CANCELLED
        )

        AlertDialog(
            onDismissRequest = { selectedBooking = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Column {
                    DemoPillBadge("BOOKING ${b.bookingCode}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${formatCurrency(b.fareAmount)} • ${b.vehicleCategory.displayName}", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Customer: ${latest.customer?.fullName ?: b.customerId} (${latest.customer?.phone ?: "—"})", style = MaterialTheme.typography.bodySmall)
                    Text("Driver: ${latest.driver?.fullName ?: b.driverId} (${latest.vehicle?.registrationNumber ?: "—"})", style = MaterialTheme.typography.bodySmall)
                    Text("Pickup: ${b.pickupAddress}", style = MaterialTheme.typography.bodySmall)
                    Text("Destination: ${b.destinationAddress}", style = MaterialTheme.typography.bodySmall)
                    Text("Date & Time: ${formatAdminDateTime(b.createdAt)}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Text("Payment Method: ${b.paymentMethod} (${latest.payment?.status?.label ?: "Demo"})", style = MaterialTheme.typography.bodySmall, color = SecondaryText)

                    HorizontalDivider(color = BorderGray)
                    Text("Update Booking Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    statusChoices.chunked(2).forEach { rowPair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPair.forEach { (label, statusVal) ->
                                val isSel = chosenStatus == statusVal
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) PrimaryRed else LightBlushBackground,
                                    border = BorderStroke(1.dp, if (isSel) PrimaryRed else BorderGray),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { chosenStatus = statusVal }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) PureWhite else MainText,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateBookingStatus(b.id, chosenStatus, if (chosenStatus == BookingStatus.CANCELLED) "Cancelled via Admin Panel" else null)
                        selectedBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    modifier = Modifier.testTag("admin_booking_save_status")
                ) {
                    Text("Update Status", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBooking = null }) { Text("Close", color = SecondaryText) }
            }
        )
    }
}
