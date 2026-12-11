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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.ChatConversationSummary
import com.example.data.model.Message
import com.example.data.model.NotificationType
import com.example.data.model.UserRole
import com.example.ui.components.CustomerInitialsAvatar
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatTimeOnly
import com.example.ui.theme.BorderGray
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun DriverChatListScreen(
    conversations: List<ChatConversationSummary>,
    onOpenThread: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Customer Chats", onBack = onBack) }
    ) { innerPadding ->
        if (conversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = null,
                            tint = PrimaryRed.copy(alpha = 0.65f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No rider messages yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Accept a ride request to message your rider.", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(conversations, key = { it.bookingId }) { item ->
                    RedRouteCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_chat_item_${item.bookingId}"),
                        onClick = { onOpenThread(item.bookingId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomerInitialsAvatar(fullName = item.counterpartName, size = 48.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.counterpartName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MainText)
                                    Text(formatTimeOnly(item.lastTimestamp), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                                }
                                Text(
                                    text = "${item.bookingCode} • ${item.vehicleLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryRed,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.lastMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (item.unreadCount > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryRed),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${item.unreadCount}", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                        }
                                    }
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
fun DriverChatThreadScreen(
    bundle: BookingDetailsBundle?,
    messages: List<Message>,
    onSendMessage: (String) -> Unit,
    onMarkRead: () -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val customer = bundle?.customer

    LaunchedEffect(bundle?.booking?.id) { onMarkRead() }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    val quickReplies = listOf(
        "On my way in 2 mins",
        "I have arrived at pickup",
        "Starting trip now",
        "Thank you for riding!"
    )

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = customer?.fullName ?: "Rider Chat",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(quickReplies) { reply ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SoftRoseSurface,
                                border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.25f)),
                                modifier = Modifier.clickable { onSendMessage(reply) }
                            ) {
                                Text(
                                    text = reply,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryRed,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Message ${customer?.fullName?.substringBefore(" ") ?: "rider"}...") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                unfocusedBorderColor = BorderGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("driver_chat_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = PrimaryRed,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    if (inputText.isNotBlank()) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                }
                                .testTag("driver_chat_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            bundle?.booking?.let { b ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        Text(
                            text = "Booking ${b.bookingCode} • ${b.pickupAddress.substringBefore(",")} → ${b.destinationAddress.substringBefore(",")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isDriver = msg.senderRole == UserRole.DRIVER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isDriver) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isDriver) 18.dp else 4.dp,
                            bottomEnd = if (isDriver) 4.dp else 18.dp
                        ),
                        color = if (isDriver) PrimaryRed else PureWhite,
                        border = if (isDriver) null else BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDriver) PureWhite else MainText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTimeOnly(msg.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDriver) PureWhite.copy(alpha = 0.78f) else SecondaryText,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverNotificationsScreen(
    notifications: List<AppNotification>,
    onNotificationClick: (AppNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = "Driver Notifications",
                onBack = onBack,
                actions = {
                    if (notifications.any { !it.isRead }) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Read All", color = PrimaryRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = PrimaryRed.copy(alpha = 0.6f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No notifications yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    val (icon, tint) = when (notif.type) {
                        NotificationType.BOOKING -> Icons.Filled.DirectionsCar to PrimaryRed
                        NotificationType.SUBSCRIPTION -> Icons.Filled.CardMembership to WarningAmber
                        NotificationType.APPROVAL -> Icons.Filled.VerifiedUser to SuccessGreen
                        NotificationType.MESSAGE -> Icons.Filled.ChatBubbleOutline to SuccessGreen
                        NotificationType.PROMO, NotificationType.SYSTEM -> Icons.Filled.SupportAgent to PrimaryRed
                    }
                    RedRouteCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNotificationClick(notif) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (notif.isRead) PureWhite else SoftRoseSurface.copy(alpha = 0.45f))
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MainText, modifier = Modifier.weight(1f))
                                    if (!notif.isRead) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PrimaryRed))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(formatDateTime(notif.timestamp), style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                            }
                        }
                    }
                }
            }
        }
    }
}
