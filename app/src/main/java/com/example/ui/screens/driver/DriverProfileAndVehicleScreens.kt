package com.example.ui.screens.driver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Driver
import com.example.data.model.Vehicle
import com.example.data.model.VehicleCategory
import com.example.data.model.VerificationStatus
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.DriverAvatar
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.iconVector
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
import java.util.Locale

@Composable
fun DriverProfileScreen(
    driver: Driver?,
    vehicle: Vehicle?,
    onOpenVehicleReg: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenChatList: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Driver Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.linearGradient(listOf(PrimaryRed, SecondaryRed, DeepCrimson)))
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (driver != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PureWhite,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(modifier = Modifier.padding(3.dp), contentAlignment = Alignment.Center) {
                            DriverAvatar(driver = driver, size = 66.dp)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = driver?.fullName ?: "Demo Driver",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite
                        )
                        if (driver?.verificationStatus == VerificationStatus.APPROVED) {
                            Icon(Icons.Filled.Verified, contentDescription = "Approved", tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = driver?.email ?: "driver@demo.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    VerificationBadge(status = driver?.verificationStatus ?: VerificationStatus.PENDING, inverted = true)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Driver Stats
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DriverStatCol("${driver?.totalTrips ?: 0}", "Total Trips")
                    DriverStatCol(String.format(Locale.US, "%.2f ★", driver?.rating ?: 5.0), "Rating")
                    DriverStatCol("${driver?.yearsExperience ?: 1} yrs", "Experience")
                }
            }

            // Registered Vehicle Summary Card
            RedRouteCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenVehicleReg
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
                        Text("Registered Vehicle & DEMO Docs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        VerificationBadge(status = vehicle?.verificationStatus ?: VerificationStatus.PENDING)
                    }
                    if (vehicle != null) {
                        Text(
                            text = "${vehicle.make} ${vehicle.model} (${vehicle.category.displayName}) • ${vehicle.color}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MainText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Reg: ${vehicle.registrationNumber}  •  RC: ${vehicle.rcNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                    Text(
                        text = "Tap to update vehicle details or upload DEMO documents (DL, RC, Insurance)",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Menu Options
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    DriverProfileMenuRow(
                        icon = Icons.Filled.DirectionsCar,
                        title = "Vehicle Registration & Documents",
                        subtitle = "Manage vehicle photo, DL, RC & Insurance (DEMO)",
                        testTag = "driver_profile_vehicle_row",
                        onClick = onOpenVehicleReg
                    )
                    HorizontalDivider(color = BorderGray)
                    DriverProfileMenuRow(
                        icon = Icons.Filled.CardMembership,
                        title = "Subscription & Renewal",
                        subtitle = "Monthly ₹299 / Quarterly ₹799 demo plans",
                        testTag = "driver_profile_sub_row",
                        onClick = onOpenSubscription
                    )
                    HorizontalDivider(color = BorderGray)
                    DriverProfileMenuRow(
                        icon = Icons.Filled.Chat,
                        title = "Customer Conversations",
                        subtitle = "View chat history & message riders",
                        testTag = "driver_profile_chat_row",
                        onClick = onOpenChatList
                    )
                    HorizontalDivider(color = BorderGray)
                    DriverProfileMenuRow(
                        icon = Icons.Filled.Notifications,
                        title = "Driver Notifications",
                        subtitle = "Booking, subscription & approval updates",
                        testTag = "driver_profile_alerts_row",
                        onClick = onOpenNotifications
                    )
                }
            }

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("driver_logout_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, SecondaryRed),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = SecondaryRed
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out of Driver Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Log Out of Driver Mode?", fontWeight = FontWeight.Bold) },
            text = { Text("You can switch back to Customer Mode or sign back in anytime. All local demo data stays saved.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_driver_logout")
                ) {
                    Text("Log Out", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }
}

@Composable
fun VerificationBadge(status: VerificationStatus, inverted: Boolean = false) {
    val (bg, fg) = if (inverted) {
        PureWhite.copy(alpha = 0.22f) to PureWhite
    } else {
        when (status) {
            VerificationStatus.APPROVED -> SuccessGreenLight to SuccessGreen
            VerificationStatus.PENDING -> WarningAmberLight to WarningAmber
            VerificationStatus.REJECTED -> SoftRoseSurface to SecondaryRed
        }
    }
    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Text(
            text = status.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun DriverStatCol(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryRed)
        Text(label, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
    }
}

@Composable
private fun DriverProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SoftRoseSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SecondaryText)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriverVehicleRegistrationScreen(
    driver: Driver?,
    vehicle: Vehicle?,
    onSave: (
        fullName: String,
        phone: String,
        address: String,
        category: VehicleCategory,
        modelText: String,
        vehicleNumber: String,
        vehicleColor: String,
        vehiclePhotoTag: String,
        licenseNumber: String,
        rcNumber: String,
        insuranceNumber: String,
        dlDoc: String,
        rcDoc: String,
        insuranceDoc: String
    ) -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember(driver) { mutableStateOf(driver?.fullName ?: "") }
    var phone by remember(driver) { mutableStateOf(driver?.phone ?: "") }
    var address by remember(driver) { mutableStateOf(driver?.address ?: "") }
    var category by remember(vehicle) { mutableStateOf(vehicle?.category ?: VehicleCategory.SEDAN) }
    var modelText by remember(vehicle) { mutableStateOf(vehicle?.let { "${it.make} ${it.model}" } ?: "") }
    var vehicleNumber by remember(vehicle) { mutableStateOf(vehicle?.registrationNumber ?: "") }
    var vehicleColor by remember(vehicle) { mutableStateOf(vehicle?.color ?: "") }
    var vehiclePhotoTag by remember(vehicle) { mutableStateOf(vehicle?.vehiclePhotoTag ?: "sedan_crimson") }
    var licenseNumber by remember(driver) { mutableStateOf(driver?.licenseNumber ?: "") }
    var rcNumber by remember(vehicle) { mutableStateOf(vehicle?.rcNumber ?: "") }
    var insuranceNumber by remember(vehicle) { mutableStateOf(vehicle?.insuranceNumber ?: "") }
    var dlDoc by remember(driver) { mutableStateOf(driver?.drivingLicenceDoc ?: "DEMO_DL_SAMPLE.pdf") }
    var rcDoc by remember(driver) { mutableStateOf(driver?.rcDoc ?: "DEMO_RC_SAMPLE.pdf") }
    var insuranceDoc by remember(driver) { mutableStateOf(driver?.insuranceDoc ?: "DEMO_INSURANCE_SAMPLE.pdf") }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Vehicle & DEMO Documents", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Verification Status Banner
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Verification Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        VerificationBadge(status = driver?.verificationStatus ?: VerificationStatus.PENDING)
                    }
                    Text(
                        text = when (driver?.verificationStatus) {
                            VerificationStatus.APPROVED -> "Your driver profile and vehicle are Approved for Customer search."
                            VerificationStatus.REJECTED -> driver.rejectionNote ?: "Documents rejected — re-upload DEMO files to resubmit for approval."
                            else -> "Pending verification — new drivers remain Pending until approved in the Admin Panel (Part 3)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }

            // Driver Profile Info
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Driver Profile Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Driver Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Dummy Mobile Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Vehicle Details
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Vehicle Registration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Vehicle Category", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VehicleCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                leadingIcon = { Icon(cat.iconVector(), contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(cat.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryRed,
                                    selectedLabelColor = PureWhite,
                                    selectedLeadingIconColor = PureWhite
                                )
                            )
                        }
                    }

                    // Demo Vehicle Photo Preview
                    Text("Vehicle Photo (DEMO Sample)", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clickable {
                                vehiclePhotoTag = if (vehiclePhotoTag == "sedan_crimson") "promo_city" else "sedan_crimson"
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(
                                    id = if (vehiclePhotoTag == "sedan_crimson") {
                                        R.drawable.img_vehicle_sedan_1796922266340
                                    } else {
                                        R.drawable.img_welcome_hero_1796922265480
                                    }
                                ),
                                contentDescription = "Demo vehicle photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "Tap to swap DEMO photo",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = modelText,
                        onValueChange = { modelText = it },
                        label = { Text("Vehicle Make & Model") },
                        placeholder = { Text("e.g., Honda City ZX") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth().testTag("veh_reg_model_input")
                    )
                    OutlinedTextField(
                        value = vehicleNumber,
                        onValueChange = { vehicleNumber = it },
                        label = { Text("Vehicle Number (Fictional)") },
                        placeholder = { Text("MH-12-RR-7703") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth().testTag("veh_reg_number_input")
                    )
                    OutlinedTextField(
                        value = vehicleColor,
                        onValueChange = { vehicleColor = it },
                        label = { Text("Vehicle Color") },
                        placeholder = { Text("Radiant Red") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // DEMO Document Uploads (Driving Licence, RC, Insurance)
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Driver & Vehicle Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        DemoPillBadge("DEMO FILES ONLY")
                    }

                    OutlinedTextField(
                        value = licenseNumber,
                        onValueChange = { licenseNumber = it },
                        label = { Text("Driving Licence Number (DEMO)") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DemoDocumentUploadRow(
                        title = "Driving Licence Copy (DEMO)",
                        fileName = dlDoc,
                        onPickSample = {
                            dlDoc = if (dlDoc.contains("FRONT")) "DEMO_DL_VERIFIED_2026.pdf" else "DEMO_DL_FRONT_SAMPLE.jpg"
                        }
                    )

                    HorizontalDivider(color = BorderGray)

                    OutlinedTextField(
                        value = rcNumber,
                        onValueChange = { rcNumber = it },
                        label = { Text("RC Number (DEMO)") },
                        leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DemoDocumentUploadRow(
                        title = "Registration Certificate / RC (DEMO)",
                        fileName = rcDoc,
                        onPickSample = {
                            rcDoc = if (rcDoc.contains("SMART")) "DEMO_RC_VERIFIED_2026.pdf" else "DEMO_RC_SMARTCARD.jpg"
                        }
                    )

                    HorizontalDivider(color = BorderGray)

                    OutlinedTextField(
                        value = insuranceNumber,
                        onValueChange = { insuranceNumber = it },
                        label = { Text("Insurance Policy Number (DEMO)") },
                        leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DemoDocumentUploadRow(
                        title = "Vehicle Insurance Policy (DEMO)",
                        fileName = insuranceDoc,
                        onPickSample = {
                            insuranceDoc = if (insuranceDoc.contains("POLICY")) "DEMO_INSURANCE_2026.pdf" else "DEMO_INSURANCE_POLICY.jpg"
                        }
                    )
                }
            }

            RedPrimaryButton(
                text = "Save Vehicle & Demo Documents",
                onClick = {
                    onSave(
                        fullName,
                        phone,
                        address,
                        category,
                        modelText,
                        vehicleNumber,
                        vehicleColor,
                        vehiclePhotoTag,
                        licenseNumber,
                        rcNumber,
                        insuranceNumber,
                        dlDoc,
                        rcDoc,
                        insuranceDoc
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_driver_vehicle_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DemoDocumentUploadRow(
    title: String,
    fileName: String,
    onPickSample: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LightBlushBackground,
        border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPickSample)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SoftRoseSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MainText)
                Text("Attached: $fileName", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
            }
            Text("Upload Sample", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimaryRed)
        }
    }
}
