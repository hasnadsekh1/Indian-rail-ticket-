package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExtendedTransitData
import com.example.data.HotelCategory
import com.example.data.IndianState
import com.example.data.StayOrSpotItem
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron

@Composable
fun HotelsSpotsTab(
    selectedState: IndianState,
    isOnline: Boolean,
    liveOsmHotels: List<StayOrSpotItem>,
    isLoadingLive: Boolean,
    onRefreshLiveHotels: () -> Unit,
    onViewOnSatelliteMap: (String, Double, Double) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(HotelCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(isOnline) {
        if (isOnline && liveOsmHotels.isEmpty()) {
            onRefreshLiveHotels()
        }
    }

    val combinedList = remember(liveOsmHotels, selectedCategory, searchQuery, selectedState) {
        val merged = liveOsmHotels + ExtendedTransitData.staysAndSpots
        merged.filter { item ->
            val matchesCat = selectedCategory == HotelCategory.ALL || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                item.nameEn.lowercase().contains(q) ||
                item.nameBn.lowercase().contains(q) ||
                item.cityRegion.lowercase().contains(q) ||
                item.highlights.lowercase().contains(q)
            matchesCat && matchesSearch
        }.sortedByDescending { it.isLiveOsm || it.stateId == selectedState.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hotels_spots_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live OpenStreetMap Nearby Hotels Sync Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (liveOsmHotels.isNotEmpty()) {
                                "OpenStreetMap Live Nearby: ${liveOsmHotels.size} Stays Found"
                            } else if (isOnline) {
                                "Auto-Fetching Nearby Hotels (OSM Overpass)"
                            } else {
                                "Offline Verified Directory (WB & India)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kolkata, Bakkhali, Digha, Sundarbans, Santiniketan, Darjeeling & Pan-India",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isLoadingLive) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else if (isOnline) {
                        IconButton(
                            onClick = onRefreshLiveHotels,
                            modifier = Modifier.testTag("refresh_osm_hotels_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Fetch Live Nearby Hotels")
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Bakkhali, Digha, IRCTC, Dharmashala, Darjeeling...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Hotels and Spots") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hotels_search_input")
            )
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HotelCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("hotel_cat_${cat.name}")
                    )
                }
            }
        }

        // Listings
        items(combinedList, key = { it.id }) { item ->
            StayOrSpotCard(
                item = item,
                onCall = { ExternalLinksHelper.dialPhone(context, item.phone) },
                onViewSatellite = { onViewOnSatelliteMap(item.nameEn, item.latitude, item.longitude) }
            )
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun StayOrSpotCard(
    item: StayOrSpotItem,
    onCall: () -> Unit,
    onViewSatellite: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (item.category == HotelCategory.FEATURED || item.isLiveOsm) 1.3.dp else 1.dp,
            color = when {
                item.isLiveOsm -> SignalEmerald
                item.category == HotelCategory.FEATURED -> SignalSaffron
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stay_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = when {
                        item.isLiveOsm -> SignalEmerald
                        item.category == HotelCategory.FEATURED -> SignalSaffron
                        item.category == HotelCategory.GOVT_IRCTC -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (item.category == HotelCategory.FEATURED) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = if (item.isLiveOsm) "LIVE OSM NEARBY" else item.category.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isLiveOsm || item.category == HotelCategory.FEATURED || item.category == HotelCategory.GOVT_IRCTC) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }

                Text(
                    text = item.cityRegion,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                Text(item.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(item.nameBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.tariffRange,
                    fontFamily = MonoCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SignalEmerald
                )
                Text(
                    text = item.nearestHub,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = item.highlights,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Call Desk", fontSize = 12.sp)
                }

                Button(
                    onClick = onViewSatellite,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("view_satellite_${item.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Satellite Route", fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}
