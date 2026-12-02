package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExtendedTransitData
import com.example.data.FerryRegion
import com.example.data.FerryRouteDetailed
import com.example.data.GpsTelemetry
import com.example.data.WeatherAlertData
import com.example.platform.GeoMath
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale

@Composable
fun FerryGhatTab(
    isOnline: Boolean,
    gpsTelemetry: GpsTelemetry,
    weatherAlert: WeatherAlertData?,
    weatherLoading: Boolean,
    alertFerryIds: Set<String>,
    onRefreshWeather: () -> Unit,
    onToggleFerryAlert: (FerryRouteDetailed) -> Unit,
    onOpenCrossingTracker: (FerryRouteDetailed) -> Unit,
    onFocusOnSatelliteMap: (String, Double, Double) -> Unit
) {
    var selectedRegion by remember { mutableStateOf(FerryRegion.ALL) }

    // Auto-fetch Open-Meteo live coastal weather when online
    LaunchedEffect(isOnline) {
        if (isOnline && weatherAlert == null) {
            onRefreshWeather()
        }
    }

    val filteredFerries = remember(selectedRegion) {
        ExtendedTransitData.ferryRoutes.filter {
            selectedRegion == FerryRegion.ALL || it.region == selectedRegion
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ferry_ghat_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Auto-Fetching Live Weather, Morning Fog & Coastal Wind Alert Card (Open-Meteo API + Offline Tide Safety)
        item {
            CoastalWeatherAndTideCard(
                isOnline = isOnline,
                weatherAlert = weatherAlert,
                isLoading = weatherLoading,
                onRefresh = onRefreshWeather
            )
        }

        // Region Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FerryRegion.entries) { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(region.label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("ferry_region_${region.name}")
                    )
                }
            }
        }

        // Ferry Listings
        items(filteredFerries, key = { it.id }) { ferry ->
            FerryDetailedCard(
                ferry = ferry,
                gpsTelemetry = gpsTelemetry,
                isAlertOn = alertFerryIds.contains(ferry.id),
                onToggleAlert = { onToggleFerryAlert(ferry) },
                onTrackCrossing = { onOpenCrossingTracker(ferry) },
                onOpenMap = {
                    val start = ferry.stops.first()
                    onFocusOnSatelliteMap(ferry.ghatFrom, start.latitude, start.longitude)
                }
            )
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun CoastalWeatherAndTideCard(
    isOnline: Boolean,
    weatherAlert: WeatherAlertData?,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    val isHighRisk = weatherAlert?.coastalWindAlert?.contains("Warning") == true ||
        weatherAlert?.fogAlertLevel?.contains("Dense") == true

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighRisk) Color(0xFF7F1D1D).copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(
            1.2.dp,
            if (isHighRisk) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("coastal_weather_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isHighRisk) Icons.Filled.Warning else Icons.Filled.Waves,
                        contentDescription = "Weather Alert",
                        tint = if (isHighRisk) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = if (weatherAlert != null) "Live Coastal Weather & Fog Alert"
                            else "Safe Tidal Crossing Guidelines (Offline)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = weatherAlert?.let { "${it.locationLabel} • Open-Meteo (${it.fetchedAt})" }
                                ?: if (isOnline) "Tap refresh to fetch Open-Meteo coastal telemetry"
                                else "Offline Mode • Hooghly & Bay of Bengal Safety Rules",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else if (isOnline) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_weather_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh Live Weather")
                    }
                }
            }

            if (weatherAlert != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherMetricBadge(
                        icon = Icons.Filled.Cloud,
                        label = weatherAlert.conditionText,
                        value = "${String.format(Locale.ENGLISH, "%.1f", weatherAlert.temperatureC)}°C • ${weatherAlert.humidityPct}%"
                    )
                    WeatherMetricBadge(
                        icon = Icons.Filled.Air,
                        label = "Wind / Gusts",
                        value = "${weatherAlert.windSpeedKmh.toInt()}/${weatherAlert.windGustsKmh.toInt()} km/h"
                    )
                    WeatherMetricBadge(
                        icon = Icons.Filled.Visibility,
                        label = "Visibility",
                        value = "${String.format(Locale.ENGLISH, "%.1f", weatherAlert.visibilityKm)} km"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "• Morning Fog Status: ${weatherAlert.fogAlertLevel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "• Coastal Wind Alert: ${weatherAlert.coastalWindAlert}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isHighRisk) Color(0xFFDC2626) else SignalEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                ) {
                    Text(
                        text = "• Low-Tide Windows: Kakdwip Lot 8–Kachuberia vessels pause 60–90 mins during extreme neap low tide.\n" +
                            "• Morning Fog (Nov–Feb): Services may delay between 05:30–07:30 AM until river visibility > 500m.\n" +
                            "• Coastal Squalls: Prefer steel WBTC barges over small country boats when wind gusts exceed 25 km/h. Always board inside guard rails.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text(value, fontFamily = MonoCodeFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun FerryDetailedCard(
    ferry: FerryRouteDetailed,
    gpsTelemetry: GpsTelemetry,
    isAlertOn: Boolean,
    onToggleAlert: () -> Unit,
    onTrackCrossing: () -> Unit,
    onOpenMap: () -> Unit
) {
    // Compute live GPS crossing progress fraction if user is near the river crossing
    val startStop = ferry.stops.first()
    val endStop = ferry.stops.last()
    val totalCrossingKm = GeoMath.haversineKm(startStop.latitude, startStop.longitude, endStop.latitude, endStop.longitude)
        .coerceAtLeast(0.5)

    val liveProgress: Pair<Float, String> = remember(gpsTelemetry.latitude, gpsTelemetry.longitude, ferry.id) {
        val lat = gpsTelemetry.latitude
        val lon = gpsTelemetry.longitude
        if (lat != null && lon != null) {
            val distFromStart = GeoMath.haversineKm(lat, lon, startStop.latitude, startStop.longitude)
            val distFromEnd = GeoMath.haversineKm(lat, lon, endStop.latitude, endStop.longitude)
            if (distFromStart <= totalCrossingKm + 3.0 && distFromEnd <= totalCrossingKm + 3.0) {
                val frac = (distFromStart / (distFromStart + distFromEnd).coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
                frac to "Live GPS On Vessel • ${(frac * 100).toInt()}% crossed"
            } else {
                0f to "GPS ${String.format(Locale.ENGLISH, "%.1f", distFromStart)} km from ${ferry.ghatFrom}"
            }
        } else {
            0f to "Crossing Distance: ${String.format(Locale.ENGLISH, "%.1f", totalCrossingKm)} km • Tap Track GPS"
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ferry_card_${ferry.id}")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = ferry.region.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = SignalEmerald.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = ferry.fareInr,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = SignalEmerald,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleAlert,
                    modifier = Modifier.testTag("ferry_alert_${ferry.id}")
                ) {
                    Icon(
                        imageVector = if (isAlertOn) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = "Daily Ferry Alert",
                        tint = if (isAlertOn) SignalSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column {
                Text(
                    text = "${ferry.ghatFrom} ↔ ${ferry.ghatTo}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ferry.routeBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = SignalSaffron)
                    Text("Crossing: ${ferry.crossingDuration}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                Text("${ferry.firstVessel} – ${ferry.lastVessel}", fontFamily = MonoCodeFontFamily, fontSize = 11.sp)
            }

            Text(
                text = "Frequency: ${ferry.frequency} • ${ferry.tidalAdvisory}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Live GPS Crossing Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = liveProgress.second,
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LinearProgressIndicator(
                    progress = { liveProgress.first },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SignalEmerald,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTrackCrossing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ferry_track_${ferry.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Live GPS Crossing", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onOpenMap,
                    modifier = Modifier.testTag("ferry_map_${ferry.id}")
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Satellite", fontSize = 12.sp)
                }
            }
        }
    }
}
