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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.InquiryStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppInquiry
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedRouteCard
import com.example.ui.theme.BorderGray
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueLight
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenLight
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberLight

// ==================== 10. WHATSAPP INQUIRIES MANAGEMENT ====================

@Composable
fun AdminWhatsAppInquiriesScreen(
    inquiries: List<WhatsAppInquiry>,
    whatsappBusinessNumber: String,
    onUpdateInquiry: (String, InquiryStatus, String?) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var contactInquiry by remember { mutableStateOf<WhatsAppInquiry?>(null) }

    val filtered = remember(inquiries, filter) {
        inquiries.filter { item ->
            when (filter) {
                "Pending" -> item.status == InquiryStatus.PENDING
                "In Progress" -> item.status == InquiryStatus.IN_PROGRESS
                "Resolved" -> item.status == InquiryStatus.RESOLVED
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
        item {
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DemoPillBadge("DEMO WHATSAPP DESK • API READY")
                    Text("Business Support Line: $whatsappBusinessNumber", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
                    Text(
                        text = "Mock customer WhatsApp messages stored locally. Ready for future WhatsApp Business Cloud API webhook integration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
        }

        item {
            AdminFilterChipRow(
                options = listOf("All", "Pending", "In Progress", "Resolved"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }

        items(filtered, key = { it.id }) { inquiry ->
            val (bg, fg) = when (inquiry.status) {
                InquiryStatus.PENDING -> WarningAmberLight to WarningAmber
                InquiryStatus.IN_PROGRESS -> InfoBlueLight to InfoBlue
                InquiryStatus.RESOLVED -> SuccessGreenLight to SuccessGreen
            }
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${inquiry.customerName} (${inquiry.id})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Phone, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(inquiry.phone, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            }
                        }
                        AdminStatusBadge(inquiry.status.label, bg, fg)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightBlushBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = inquiry.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MainText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    if (!inquiry.adminNote.isNullOrBlank()) {
                        Text("Admin Note: ${inquiry.adminNote}", style = MaterialTheme.typography.labelSmall, color = PrimaryRed, fontWeight = FontWeight.SemiBold)
                    }

                    Text(formatAdminDateTime(inquiry.createdAt), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    HorizontalDivider(color = BorderGray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InquiryStatus.entries.forEach { st ->
                            val active = inquiry.status == st
                            OutlinedButton(
                                onClick = { onUpdateInquiry(inquiry.id, st, inquiry.adminNote) },
                                border = BorderStroke(1.dp, if (active) PrimaryRed else BorderGray),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (active) SoftRoseSurface else PureWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) PrimaryRed else MainText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { contactInquiry = inquiry },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_whatsapp_contact_${inquiry.id}")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp Contact (Demo Action)", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    contactInquiry?.let { inq ->
        var demoReply by remember(inq.id) {
            mutableStateOf("Hi ${inq.customerName}, thanks for contacting RedRoute support! We're assisting with your request now.")
        }
        AlertDialog(
            onDismissRequest = { contactInquiry = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Column {
                    DemoPillBadge("SIMULATED WHATSAPP DISPATCH")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Message ${inq.customerName}", fontWeight = FontWeight.Bold)
                    Text(inq.phone, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Compose a demo WhatsApp reply (no real WhatsApp message is sent):", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    OutlinedTextField(
                        value = demoReply,
                        onValueChange = { demoReply = it },
                        label = { Text("Demo Reply Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateInquiry(inq.id, InquiryStatus.IN_PROGRESS, "Demo WhatsApp sent: $demoReply")
                        contactInquiry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Log Demo Reply", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { contactInquiry = null }) { Text("Close", color = SecondaryText) }
            }
        )
    }
}

// ==================== 11. SUPPORT AND COMPLAINTS ====================

@Composable
fun AdminSupportTicketsScreen(
    tickets: List<SupportTicket>,
    onUpdateTicket: (String, TicketStatus, String) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var selectedTicket by remember { mutableStateOf<SupportTicket?>(null) }

    val filtered = remember(tickets, filter) {
        tickets.filter { t ->
            when (filter) {
                "Customer" -> t.userRole == UserRole.CUSTOMER
                "Driver" -> t.userRole == UserRole.DRIVER
                "Pending" -> t.status == TicketStatus.OPEN
                "In Progress" -> t.status == TicketStatus.IN_PROGRESS
                "Resolved" -> t.status == TicketStatus.RESOLVED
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
        item {
            AdminFilterChipRow(
                options = listOf("All", "Customer", "Driver", "Pending", "In Progress", "Resolved"),
                selectedOption = filter,
                onSelect = { filter = it }
            )
        }
        item {
            Text(
                text = "Showing ${filtered.size} of ${tickets.size} support complaints",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }

        items(filtered, key = { it.id }) { ticket ->
            val (bg, fg) = when (ticket.status) {
                TicketStatus.OPEN -> SoftRoseSurface to PrimaryRed
                TicketStatus.IN_PROGRESS -> WarningAmberLight to WarningAmber
                TicketStatus.RESOLVED -> SuccessGreenLight to SuccessGreen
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
                                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${ticket.id} • ${ticket.userName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText)
                            }
                            Text(
                                text = "${ticket.userRole.name.lowercase().replaceFirstChar { it.uppercase() }} Complaint" +
                                    (ticket.bookingId?.let { " • Booking $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        AdminStatusBadge(
                            label = if (ticket.status == TicketStatus.OPEN) "Pending" else ticket.status.label,
                            bgColor = bg,
                            fgColor = fg
                        )
                    }

                    Text(ticket.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                    Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = SecondaryText)

                    if (!ticket.adminResponse.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SuccessGreenLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Admin Response:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                Text(ticket.adminResponse, style = MaterialTheme.typography.bodySmall, color = MainText)
                            }
                        }
                    }

                    Text("Submitted ${formatAdminDateTime(ticket.createdAt)}", style = MaterialTheme.typography.labelSmall, color = SecondaryText)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { selectedTicket = ticket },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_respond_ticket_${ticket.id}")
                        ) {
                            Text("Respond / Update", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        if (ticket.status != TicketStatus.RESOLVED) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateTicket(
                                        ticket.id,
                                        TicketStatus.RESOLVED,
                                        ticket.adminResponse ?: "Resolved by RedRoute Admin Support."
                                    )
                                },
                                border = BorderStroke(1.dp, SuccessGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Mark Resolved", color = SuccessGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTicket?.let { tkt ->
        var chosenStatus by remember(tkt.id) { mutableStateOf(tkt.status) }
        var replyText by remember(tkt.id) { mutableStateOf(tkt.adminResponse ?: "") }
        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Column {
                    Text("Ticket ${tkt.id}", fontWeight = FontWeight.Bold)
                    Text(tkt.subject, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Status:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    AdminFilterChipRow(
                        options = listOf("Pending", "In Progress", "Resolved"),
                        selectedOption = if (chosenStatus == TicketStatus.OPEN) "Pending" else chosenStatus.label,
                        onSelect = { label ->
                            chosenStatus = when (label) {
                                "Pending" -> TicketStatus.OPEN
                                "In Progress" -> TicketStatus.IN_PROGRESS
                                else -> TicketStatus.RESOLVED
                            }
                        }
                    )
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Admin Response") },
                        placeholder = { Text("Write an update for ${tkt.userName}...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTicket(tkt.id, chosenStatus, replyText)
                        selectedTicket = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    Text("Save & Notify", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTicket = null }) { Text("Cancel", color = SecondaryText) }
            }
        )
    }
}
