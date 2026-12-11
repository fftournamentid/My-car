package com.example.ui.screens.customer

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.Customer
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserSession
import com.example.ui.components.CustomerInitialsAvatar
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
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
fun ProfileScreen(
    customer: Customer?,
    bookings: List<BookingDetailsBundle>,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelpSupport: () -> Unit,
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
        // Profile Header Banner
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
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PureWhite,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(modifier = Modifier.padding(3.dp), contentAlignment = Alignment.Center) {
                        CustomerInitialsAvatar(fullName = customer?.fullName ?: "RR", size = 66.dp)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer?.fullName ?: "Demo Customer",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = customer?.email ?: "customer@demo.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PureWhite.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = customer?.phone ?: "+91 98201 44210",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Booking Statistics Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn(
                        value = "${(customer?.totalRides ?: 0).coerceAtLeast(bookings.size)}",
                        label = "Total Rides"
                    )
                    StatColumn(
                        value = formatCurrency(customer?.totalSpent ?: 0.0),
                        label = "Demo Spent"
                    )
                    StatColumn(
                        value = String.format(Locale.US, "%.1f ★", customer?.rating ?: 5.0),
                        label = "Rider Rating"
                    )
                }
            }

            // Saved Places
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Saved Locations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Home", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text(customer?.homeAddress ?: "Not set", style = MaterialTheme.typography.bodyMedium, color = MainText)
                        }
                    }
                    HorizontalDivider(color = BorderGray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Work, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Work", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            Text(customer?.workAddress ?: "Not set", style = MaterialTheme.typography.bodyMedium, color = MainText)
                        }
                    }
                }
            }

            // Account Actions
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Filled.Edit,
                        title = "Edit Profile",
                        subtitle = "Update name, phone & saved locations",
                        testTag = "profile_edit_row",
                        onClick = onEditProfile
                    )
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuRow(
                        icon = Icons.Filled.Settings,
                        title = "Settings",
                        subtitle = "Notifications & demo booking preferences",
                        testTag = "profile_settings_row",
                        onClick = onOpenSettings
                    )
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuRow(
                        icon = Icons.Filled.HeadsetMic,
                        title = "Help & Support",
                        subtitle = "Booking assistance & support tickets",
                        testTag = "profile_help_row",
                        onClick = onOpenHelpSupport
                    )
                }
            }

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_logout_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, SecondaryRed),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = SecondaryRed
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Log Out of RedRoute?", fontWeight = FontWeight.Bold, color = MainText) },
            text = {
                Text(
                    text = "Your local bookings, profile edits, and chats will stay saved when you sign back in.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Log Out", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = SecondaryText)
                }
            }
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryRed
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText
        )
    }
}

@Composable
private fun ProfileMenuRow(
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
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SecondaryText)
    }
}

@Composable
fun EditProfileScreen(
    customer: Customer?,
    onSave: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(customer) { mutableStateOf(customer?.fullName ?: "") }
    var phone by remember(customer) { mutableStateOf(customer?.phone ?: "") }
    var home by remember(customer) { mutableStateOf(customer?.homeAddress ?: "") }
    var work by remember(customer) { mutableStateOf(customer?.workAddress ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Edit Profile", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Personal Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    error?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = SecondaryRed)
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                    )
                    OutlinedTextField(
                        value = customer?.email ?: "",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Email ID (Demo Account)") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; error = null },
                        label = { Text("Demo Phone Number") },
                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone_input")
                    )
                    OutlinedTextField(
                        value = home,
                        onValueChange = { home = it },
                        label = { Text("Home Address") },
                        leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = work,
                        onValueChange = { work = it },
                        label = { Text("Work Address") },
                        leadingIcon = { Icon(Icons.Filled.Work, contentDescription = null, tint = PrimaryRed) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    RedPrimaryButton(
                        text = "Save Profile Changes",
                        onClick = {
                            if (name.trim().length < 2) {
                                error = "Full name cannot be empty."
                            } else {
                                onSave(name, phone, home, work)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_profile_button"
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    session: UserSession,
    onUpdateSettings: (Boolean, Boolean, Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Settings", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SettingToggleRow(
                        title = "Ride Status Alerts",
                        subtitle = "In-app notifications when simulated booking steps update",
                        checked = session.pushNotificationsEnabled,
                        onCheckedChange = {
                            onUpdateSettings(it, session.promoAlertsEnabled, session.autoAdvanceDemoBooking)
                        }
                    )
                    HorizontalDivider(color = BorderGray)
                    SettingToggleRow(
                        title = "Promotional Offers",
                        subtitle = "Demo discount codes and ride deals",
                        checked = session.promoAlertsEnabled,
                        onCheckedChange = {
                            onUpdateSettings(session.pushNotificationsEnabled, it, session.autoAdvanceDemoBooking)
                        }
                    )
                    HorizontalDivider(color = BorderGray)
                    SettingToggleRow(
                        title = "Auto-Advance Demo Trips",
                        subtitle = "Automatically transition bookings from Searching to Completed",
                        checked = session.autoAdvanceDemoBooking,
                        onCheckedChange = {
                            onUpdateSettings(session.pushNotificationsEnabled, session.promoAlertsEnabled, it)
                        }
                    )
                }
            }

            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DemoPillBadge("REDROUTE v1.0 • PART 1")
                    Text("Local Persistence Active", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "All demo accounts, bookings, messages, tickets, and profile updates are stored locally in Room SQLite and survive app restarts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = PrimaryRed
            )
        )
    }
}

@Composable
fun HelpSupportScreen(
    tickets: List<SupportTicket>,
    onSubmitTicket: (String?, String, String) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var bookingRef by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var submittedBanner by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Help & Support", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DemoPillBadge("24×7 DEMO ASSISTANCE")
                        Text("Submit a Support Ticket", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (submittedBanner) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessGreenLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Ticket logged locally! Our simulated support team will review it.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it; submittedBanner = false },
                            label = { Text("Subject") },
                            placeholder = { Text("e.g., Fare question or pickup help") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                        )
                        OutlinedTextField(
                            value = bookingRef,
                            onValueChange = { bookingRef = it },
                            label = { Text("Booking ID (Optional)") },
                            placeholder = { Text("e.g., RR-84219") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Describe your issue") },
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("support_desc_input")
                        )
                        RedPrimaryButton(
                            text = "Submit Support Ticket",
                            onClick = {
                                if (subject.isNotBlank() && description.isNotBlank()) {
                                    onSubmitTicket(bookingRef.ifBlank { null }, subject, description)
                                    subject = ""
                                    bookingRef = ""
                                    description = ""
                                    submittedBanner = true
                                }
                            },
                            enabled = subject.isNotBlank() && description.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_support_ticket_button"
                        )
                    }
                }
            }

            if (tickets.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Support Tickets (${tickets.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                }
                items(tickets, key = { it.id }) { ticket ->
                    val (bg, fg) = when (ticket.status) {
                        TicketStatus.RESOLVED -> SuccessGreenLight to SuccessGreen
                        TicketStatus.IN_PROGRESS -> WarningAmberLight to WarningAmber
                        TicketStatus.OPEN -> SoftRoseSurface to PrimaryRed
                    }
                    RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ticket.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
                                Surface(shape = RoundedCornerShape(999.dp), color = bg) {
                                    Text(
                                        text = ticket.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            if (!ticket.adminResponse.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SoftRoseSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Support Response",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryRed
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = ticket.adminResponse,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MainText
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${ticket.id} • ${formatDateTime(ticket.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}
