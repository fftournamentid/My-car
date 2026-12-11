package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.VehicleCategory
import com.example.data.model.VehicleWithDriver
import com.example.ui.components.DriverAvatar
import com.example.ui.components.RatingPill
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteCard
import com.example.ui.components.RedRouteTopBar
import com.example.ui.components.RouteSummaryBlock
import com.example.ui.components.VehicleVisualCardThumb
import com.example.ui.components.formatCurrency
import com.example.ui.components.iconVector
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
import com.example.ui.viewmodel.SearchFilterState
import com.example.ui.viewmodel.VehicleSortOption

@Composable
fun VehicleSearchScreen(
    searchState: SearchFilterState,
    vehicles: List<VehicleWithDriver>,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (VehicleCategory?) -> Unit,
    onToggleAcOnly: () -> Unit,
    onSortSelected: (VehicleSortOption) -> Unit,
    onVehicleClick: (String) -> Unit,
    onQuickBook: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = "Available Vehicles",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Route Summary Card
            item {
                RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        RouteSummaryBlock(
                            pickup = searchState.pickup,
                            destination = searchState.destination
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val estDist = vehicles.firstOrNull()?.tripDistanceKm ?: 6.4
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimated route • $estDist km",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryText
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SuccessGreenLight
                            ) {
                                Text(
                                    text = "${vehicles.size} verified vehicles",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Search Input
            item {
                OutlinedTextField(
                    value = searchState.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search driver, car model, or reg number...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = PrimaryRed) },
                    trailingIcon = {
                        if (searchState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = PrimaryRed,
                        unfocusedBorderColor = BorderGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_search_input")
                )
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = searchState.selectedCategory == null,
                            onClick = { onCategorySelected(null) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryRed,
                                selectedLabelColor = PureWhite,
                                containerColor = PureWhite
                            ),
                            modifier = Modifier.testTag("filter_cat_all")
                        )
                    }
                    items(VehicleCategory.entries) { category ->
                        FilterChip(
                            selected = searchState.selectedCategory == category,
                            onClick = {
                                onCategorySelected(
                                    if (searchState.selectedCategory == category) null else category
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.iconVector(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(category.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryRed,
                                selectedLabelColor = PureWhite,
                                selectedLeadingIconColor = PureWhite,
                                containerColor = PureWhite
                            ),
                            modifier = Modifier.testTag("filter_cat_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Sort & AC Filter Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = searchState.acOnly,
                            onClick = onToggleAcOnly,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AcUnit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("AC Only") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftRoseSurface,
                                selectedLabelColor = SecondaryRed,
                                selectedLeadingIconColor = PrimaryRed,
                                containerColor = PureWhite
                            ),
                            modifier = Modifier.testTag("filter_ac_only")
                        )
                    }
                    items(VehicleSortOption.entries) { option ->
                        FilterChip(
                            selected = searchState.sortOption == option,
                            onClick = { onSortSelected(option) },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftRoseSurface,
                                selectedLabelColor = SecondaryRed,
                                containerColor = PureWhite
                            )
                        )
                    }
                }
            }

            // Empty State or Vehicle Cards
            if (vehicles.isEmpty()) {
                item {
                    RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = PrimaryRed.copy(alpha = 0.6f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching vehicles found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing your search or turning off the AC filter to see all verified demo rides.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            } else {
                items(vehicles, key = { it.vehicle.id }) { item ->
                    VehicleListingCard(
                        item = item,
                        onCardClick = { onVehicleClick(item.vehicle.id) },
                        onBookClick = { onQuickBook(item.vehicle.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleListingCard(
    item: VehicleWithDriver,
    onCardClick: () -> Unit,
    onBookClick: () -> Unit
) {
    RedRouteCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vehicle_card_${item.vehicle.id}"),
        onClick = onCardClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                VehicleVisualCardThumb(
                    category = item.vehicle.category,
                    modifier = Modifier.size(width = 104.dp, height = 84.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.vehicle.make} ${item.vehicle.model}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MainText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.vehicle.registrationNumber} • ${item.vehicle.color}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(item.estimatedFare),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryRed
                            )
                            Text(
                                text = "Est. fare",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetaInfoChip(
                            icon = Icons.Filled.AccessTime,
                            text = "${item.vehicle.etaMinutes} min"
                        )
                        MetaInfoChip(
                            icon = Icons.Filled.NearMe,
                            text = "${item.vehicle.distanceKm} km"
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SuccessGreenLight
                        ) {
                            Text(
                                text = "Available",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderGray)
            Spacer(modifier = Modifier.height(10.dp))

            // Driver Row + Quick Book Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DriverAvatar(driver = item.driver, size = 40.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.driver.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Approved partner",
                            tint = SuccessGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RatingPill(rating = item.driver.rating)
                        Text(
                            text = "${item.driver.totalTrips} trips • ${item.vehicle.seats} seats",
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                    }
                }
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("quick_book_${item.vehicle.id}")
                ) {
                    Text(
                        text = "Book",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaInfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryRed,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MainText
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleDetailScreen(
    item: VehicleWithDriver?,
    pickup: String,
    destination: String,
    onContinueToBook: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = LightBlushBackground,
        topBar = {
            RedRouteTopBar(
                title = item?.let { "${it.vehicle.make} ${it.vehicle.model}" } ?: "Vehicle Details",
                onBack = onBack
            )
        },
        bottomBar = {
            if (item != null) {
                Surface(
                    color = PureWhite,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Estimated Fare",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                            Text(
                                text = formatCurrency(item.estimatedFare),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryRed
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        RedPrimaryButton(
                            text = "Continue to Book",
                            onClick = onContinueToBook,
                            modifier = Modifier.weight(1f),
                            testTag = "vehicle_detail_book_button"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Vehicle not available.", color = SecondaryText)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Vehicle Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(
                                Brush.linearGradient(listOf(SoftRoseSurface, LightBlushBackground))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.vehicle.category == VehicleCategory.SEDAN ||
                            item.vehicle.category == VehicleCategory.HATCHBACK ||
                            item.vehicle.category == VehicleCategory.SUV
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vehicle_sedan_1796922266340),
                                contentDescription = "${item.vehicle.make} ${item.vehicle.model}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = item.vehicle.category.iconVector(),
                                contentDescription = item.vehicle.category.displayName,
                                tint = PrimaryRed,
                                modifier = Modifier.size(96.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryRed
                        ) {
                            Text(
                                text = item.vehicle.category.displayName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = PureWhite
                        ) {
                            Text(
                                text = item.vehicle.registrationNumber,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MainText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${item.vehicle.make} ${item.vehicle.model} (${item.vehicle.year})",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "${item.vehicle.color} • ${item.vehicle.category.subtitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SpecBadge(
                                icon = Icons.Filled.AirlineSeatReclineNormal,
                                label = "${item.vehicle.seats} Seats",
                                modifier = Modifier.weight(1f)
                            )
                            SpecBadge(
                                icon = Icons.Filled.AccessTime,
                                label = "${item.vehicle.etaMinutes} min ETA",
                                modifier = Modifier.weight(1f)
                            )
                            SpecBadge(
                                icon = Icons.Filled.NearMe,
                                label = "${item.vehicle.distanceKm} km away",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item.vehicle.features.forEach { feature ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = LightBlushBackground,
                                    border = BorderStroke(1.dp, BorderGray)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = feature,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MainText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Driver Profile Card
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Verified Driver Partner",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DriverAvatar(driver = item.driver, size = 56.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.driver.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MainText
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RatingPill(rating = item.driver.rating)
                                Text(
                                    text = "${item.driver.totalTrips} trips • ${item.driver.yearsExperience} yrs exp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = item.driver.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "License ID: ${item.driver.licenseNumber} • Active Subscription Verified",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Route & Fare Breakdown
            RedRouteCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Route & Upfront Fare Estimate",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    RouteSummaryBlock(pickup = pickup, destination = destination)
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = BorderGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    FareLineRow("Base Fare", formatCurrency(item.vehicle.baseFare))
                    Spacer(modifier = Modifier.height(6.dp))
                    FareLineRow(
                        "Distance Charge (${item.tripDistanceKm} km × ₹${item.vehicle.perKmRate})",
                        formatCurrency(item.vehicle.perKmRate * item.tripDistanceKm)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = BorderGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Estimated Total (Demo)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = formatCurrency(item.estimatedFare),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = LightBlushBackground
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MainText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FareLineRow(label: String, amount: String, highlightColor: androidx.compose.ui.graphics.Color = MainText) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = highlightColor
        )
    }
}
