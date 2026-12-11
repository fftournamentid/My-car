package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DemoSeedData
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.Customer
import com.example.data.model.PopularDestination
import com.example.data.model.PromoBanner
import com.example.data.model.VehicleCategory
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.CustomerInitialsAvatar
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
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
import com.example.ui.viewmodel.SearchFilterState
import java.util.Calendar

@Composable
fun CustomerHomeScreen(
    customer: Customer?,
    searchState: SearchFilterState,
    bookings: List<BookingDetailsBundle>,
    onPickupChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onSwapLocations: () -> Unit,
    onSearchVehicles: (VehicleCategory?) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenBookingDetail: (String) -> Unit,
    onOpenBookingProgress: (String) -> Unit,
    onOpenHelpSupport: () -> Unit
) {
    var editingField by remember { mutableStateOf<String?>(null) }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val activeBooking = bookings.firstOrNull { it.booking.status.isActive() }
    val recentBookings = bookings.take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Overlapping Crimson Header + Elevated Booking Location Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryRed, SecondaryRed, DeepCrimson)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting,",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                            Text(
                                text = customer?.fullName ?: "RedRoute Rider",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = PureWhite.copy(alpha = 0.9f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Metro Central • Demo Fleet Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onOpenProfile() }
                                .testTag("home_profile_icon")
                        ) {
                            Box(
                                modifier = Modifier.padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CustomerInitialsAvatar(
                                    fullName = customer?.fullName ?: "RR",
                                    size = 44.dp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Pickup & Destination Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, BorderGray),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LocationSelectorField(
                                        label = "PICKUP LOCATION",
                                        value = searchState.pickup,
                                        dotColor = SuccessGreen,
                                        testTag = "home_pickup_selector",
                                        onClick = { editingField = "pickup" }
                                    )
                                    HorizontalDivider(color = BorderGray)
                                    LocationSelectorField(
                                        label = "DESTINATION",
                                        value = searchState.destination,
                                        dotColor = PrimaryRed,
                                        testTag = "home_destination_selector",
                                        onClick = { editingField = "destination" }
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = SoftRoseSurface,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clickable { onSwapLocations() }
                                        .testTag("home_swap_locations_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.SwapVert,
                                            contentDescription = "Swap pickup and destination",
                                            tint = PrimaryRed
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            RedPrimaryButton(
                                text = "Search Vehicles",
                                onClick = { onSearchVehicles(null) },
                                icon = Icons.Filled.Search,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_search_vehicles_button"
                            )
                        }
                    }
                }
            }
        }

        // Live Active Booking Banner (if any)
        if (activeBooking != null) {
            item {
                Card(
                    onClick = { onOpenBookingProgress(activeBooking.booking.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_active_booking_banner"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.5.dp, PrimaryRed),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BookingStatusPill(activeBooking.booking.status)
                                Text(
                                    text = activeBooking.booking.bookingCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryText
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${activeBooking.driver?.fullName ?: "Driver"} • ${activeBooking.vehicle?.model ?: activeBooking.booking.vehicleCategory.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                            Text(
                                text = "Tap to open live simulated tracking",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryRed
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Track ride",
                            tint = PrimaryRed
                        )
                    }
                }
            }
        }

        // Vehicle Categories
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(
                    title = "Choose Your Ride",
                    actionLabel = "View All",
                    onActionClick = { onSearchVehicles(null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(VehicleCategory.entries) { category ->
                        VehicleCategoryCard(
                            category = category,
                            onClick = { onSearchVehicles(category) }
                        )
                    }
                }
            }
        }

        // Promotional Banners
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(
                    title = "Offers For You",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DemoSeedData.promoBanners) { promo ->
                        PromoBannerCard(
                            promo = promo,
                            onClick = { onSearchVehicles(null) }
                        )
                    }
                }
            }
        }

        // Popular Destinations
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Popular Destinations")
                DemoSeedData.popularDestinations.take(4).forEach { destination ->
                    PopularDestinationRow(
                        destination = destination,
                        onClick = {
                            onDestinationChange("${destination.name}, ${destination.area}")
                            onSearchVehicles(null)
                        }
                    )
                }
            }
        }

        // Recent Bookings
        if (recentBookings.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Recent Bookings",
                        actionLabel = "All Rides",
                        onActionClick = onOpenBookings
                    )
                    recentBookings.forEach { bundle ->
                        RedRouteCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (bundle.booking.status.isActive()) {
                                    onOpenBookingProgress(bundle.booking.id)
                                } else {
                                    onOpenBookingDetail(bundle.booking.id)
                                }
                            }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = bundle.booking.bookingCode,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MainText
                                        )
                                        BookingStatusPill(bundle.booking.status)
                                    }
                                    Text(
                                        text = formatCurrency(bundle.booking.fareAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                RouteSummaryBlock(
                                    pickup = bundle.booking.pickupAddress,
                                    destination = bundle.booking.destinationAddress
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${bundle.booking.vehicleCategory.displayName} • ${formatDateTime(bundle.booking.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Booking Assistance
        item {
            Card(
                onClick = onOpenHelpSupport,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_booking_assistance_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftRoseSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HeadsetMic,
                            contentDescription = "Booking assistance",
                            tint = PrimaryRed,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Need Booking Assistance?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "24×7 simulated ride desk, fare queries & safety help",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryRed
                    )
                }
            }
        }
    }

    // Location Picker Dialog
    if (editingField != null) {
        val isPickup = editingField == "pickup"
        LocationPickerDialog(
            title = if (isPickup) "Select Pickup Location" else "Select Destination",
            currentValue = if (isPickup) searchState.pickup else searchState.destination,
            suggestions = if (isPickup) {
                listOfNotNull(customer?.homeAddress, customer?.workAddress) + DemoSeedData.pickupSuggestions
            } else {
                DemoSeedData.popularDestinations.map { "${it.name}, ${it.area}" } + DemoSeedData.pickupSuggestions
            }.distinct(),
            onSelect = { chosen ->
                if (isPickup) onPickupChange(chosen) else onDestinationChange(chosen)
                editingField = null
            },
            onDismiss = { editingField = null }
        )
    }
}

@Composable
private fun LocationSelectorField(
    label: String,
    value: String,
    dotColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value.ifBlank { "Tap to choose location" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VehicleCategoryCard(
    category: VehicleCategory,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(118.dp)
            .testTag("category_card_${category.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftRoseSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.iconVector(),
                    contentDescription = category.displayName,
                    tint = PrimaryRed,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
            Text(
                text = "From ${formatCurrency(category.baseFare)}",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryRed,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PromoBannerCard(
    promo: PromoBanner,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(284.dp)
            .height(148.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_promo_banner_1796922265544),
                contentDescription = promo.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                DeepCrimson.copy(alpha = 0.92f),
                                PrimaryRed.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = promo.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Column {
                    Text(
                        text = promo.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = promo.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PureWhite
                    ) {
                        Text(
                            text = "CODE: ${promo.code}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularDestinationRow(
    destination: PopularDestination,
    onClick: () -> Unit
) {
    RedRouteCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SoftRoseSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    tint = PrimaryRed,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = destination.area,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = LightBlushBackground
            ) {
                Text(
                    text = "${destination.distanceHintKm} km",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryRed,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LocationPickerDialog(
    title: String,
    currentValue: String,
    suggestions: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(currentValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Enter address or landmark") },
                    leadingIcon = { Icon(Icons.Filled.MyLocation, contentDescription = null, tint = PrimaryRed) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryRed,
                        focusedLabelColor = PrimaryRed
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Quick Demo Suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryText,
                    fontWeight = FontWeight.SemiBold
                )
                suggestions.take(5).forEach { address ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightBlushBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(address) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = PrimaryRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MainText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (input.isNotBlank()) onSelect(input.trim()) }) {
                Text("Confirm", color = PrimaryRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        }
    )
}
