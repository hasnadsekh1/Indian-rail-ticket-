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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusOperator
import com.example.data.GovtBus
import com.example.data.IndianState
import com.example.data.MetroBusAndUtilityData
import com.example.data.RouteStop
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron

@Composable
fun GovtBusTab(
    selectedState: IndianState,
    onOpenBusTracker: (GovtBus) -> Unit,
    onAnnounceBusStop: (RouteStop) -> Unit
) {
    val context = LocalContext.current
    var selectedOperator by remember { mutableStateOf(BusOperator.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredBuses = remember(selectedOperator, searchQuery, selectedState) {
        MetroBusAndUtilityData.govtBuses.filter { bus ->
            val matchesOp = selectedOperator == BusOperator.ALL || bus.operator == selectedOperator
            val q = searchQuery.trim().lowercase()
            val matchesQ = q.isEmpty() ||
                bus.nameEn.lowercase().contains(q) ||
                bus.nameBn.lowercase().contains(q) ||
                bus.routeCode.lowercase().contains(q) ||
                bus.stops.any { it.nameEn.lowercase().contains(q) }
            matchesOp && matchesQ
        }.sortedByDescending { it.stateId == selectedState.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("govt_bus_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Yatri Sathi & WBTC Quick Links
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalLinksHelper.openUrl(context, "https://yatrisathi.in/") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("yatri_sathi_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Yatri Sathi App", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = { ExternalLinksHelper.openUrl(context, "https://online.sbstcbooking.co.in/") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sbstc_booking_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SBSTC / WBTC", fontSize = 12.sp)
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Bakkhali, Namkhana, Digha, Siliguri, Howrah...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Bus Routes") },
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
                    .testTag("bus_search_input")
            )
        }

        // Operator Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BusOperator.entries) { op ->
                    FilterChip(
                        selected = selectedOperator == op,
                        onClick = { selectedOperator = op },
                        label = { Text(op.fullName, fontSize = 12.sp) },
                        modifier = Modifier.testTag("bus_op_${op.code}")
                    )
                }
            }
        }

        // Bus Route Cards
        items(filteredBuses, key = { it.id }) { bus ->
            GovtBusCard(
                bus = bus,
                onTrackGps = { onOpenBusTracker(bus) },
                onQuickVoice = {
                    bus.stops.getOrNull(1)?.let { onAnnounceBusStop(it) }
                        ?: bus.stops.firstOrNull()?.let { onAnnounceBusStop(it) }
                }
            )
        }

        // Local Toto & Auto Fair Chart Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("toto_auto_fare_chart")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ElectricRickshaw,
                            contentDescription = "Toto Auto Fare Chart",
                            tint = SignalEmerald
                        )
                        Column {
                            Text(
                                text = "Local Toto & Auto Fair Price Chart",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "লোকাল টোটো ও অটো ভাড়ার তালিকা (South 24 Pgs • Kolkata • NJP)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    MetroBusAndUtilityData.totoAutoFares.forEachIndexed { idx, fare ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fare.routeEn,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${fare.routeBn} • ${fare.mode} (${fare.region})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = fare.sharedFare,
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SignalEmerald
                                )
                                Text(
                                    text = "Res: ${fare.reserveFare}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < MetroBusAndUtilityData.totoAutoFares.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun GovtBusCard(
    bus: GovtBus,
    onTrackGps: () -> Unit,
    onQuickVoice: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bus_card_${bus.id}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = when (bus.operator) {
                            BusOperator.WBTC -> MaterialTheme.colorScheme.primary
                            BusOperator.SBSTC -> SignalSaffron
                            BusOperator.NBSTC -> SignalEmerald
                            else -> MaterialTheme.colorScheme.secondary
                        }
                    ) {
                        Text(
                            text = bus.operator.code,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = bus.routeCode,
                        fontFamily = MonoCodeFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = bus.duration,
                    fontFamily = MonoCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SignalEmerald
                )
            }

            Column {
                Text(
                    text = bus.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bus.nameBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.DirectionsBus, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(bus.busType, style = MaterialTheme.typography.labelMedium)
                }
                Text(
                    text = bus.fareInr,
                    fontFamily = MonoCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Departures: ${bus.departureTimes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Stops: ${bus.stops.joinToString(" → ") { it.nameEn }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTrackGps,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bus_track_${bus.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live GPS ETA", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onQuickVoice,
                    modifier = Modifier.testTag("bus_voice_${bus.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Announce Stop", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Voice Stop", fontSize = 12.sp)
                }
            }
        }
    }
}
