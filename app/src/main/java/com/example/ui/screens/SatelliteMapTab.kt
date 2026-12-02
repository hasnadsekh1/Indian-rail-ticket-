package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.AmenityCategory
import com.example.data.ExtendedTransitData
import com.example.data.GpsTelemetry
import com.example.data.GroupCompanion
import com.example.data.MapAmenityPin
import com.example.data.MapFocusTarget
import com.example.platform.ExternalLinksHelper
import com.example.platform.GeoMath
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private enum class MapLayerMode(val label: String) {
    SATELLITE_HYBRID("Satellite + Labels"),
    STANDARD_STREET("Street Map"),
    OFFLINE_RADAR("Offline GPS Radar")
}

private data class WakeUpPreset(val label: String, val lat: Double, val lon: Double)

private val wakeUpPresets = listOf(
    WakeUpPreset("Sealdah (SDAH)", 22.5656, 88.3705),
    WakeUpPreset("Howrah (HWH)", 22.5839, 88.3426),
    WakeUpPreset("Kakdwip (KWDP)", 21.8763, 88.1852),
    WakeUpPreset("Namkhana (NMKA)", 21.7689, 88.2314),
    WakeUpPreset("Diamond Harbour", 22.1927, 88.1895),
    WakeUpPreset("New Jalpaiguri (NJP)", 26.6845, 88.4426)
)

@Composable
fun SatelliteMapTab(
    isOnline: Boolean,
    gpsTelemetry: GpsTelemetry,
    mapFocusTarget: MapFocusTarget?,
    liveOsmAmenities: List<MapAmenityPin>,
    groupRoomId: String,
    groupUserName: String,
    groupCompanions: List<GroupCompanion>,
    onRequestGps: () -> Unit,
    onPermissionDenied: () -> Unit,
    onRefreshAmenities: (AmenityCategory) -> Unit,
    onJoinOrCreateRoom: (String, String) -> Unit,
    onAddCompanion: (String, String, Double, Double) -> Unit,
    onRemoveCompanion: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onTriggerWakeUpAlarm: (String) -> Unit
) {
    val context = LocalContext.current
    var layerMode by remember(isOnline) {
        mutableStateOf(if (isOnline) MapLayerMode.SATELLITE_HYBRID else MapLayerMode.OFFLINE_RADAR)
    }
    var selectedAmenity by remember { mutableStateOf(AmenityCategory.ALL) }

    // Group Radar inputs
    var roomInput by remember(groupRoomId) { mutableStateOf(groupRoomId) }
    var userNameInput by remember(groupUserName) { mutableStateOf(groupUserName) }
    var companionNameInput by remember { mutableStateOf("") }
    var companionNoteInput by remember { mutableStateOf("") }

    // 2 km Destination Proximity Wake-Up Alarm state
    var alarmEnabled by remember { mutableStateOf(false) }
    var selectedAlarmTarget by remember(mapFocusTarget) {
        mutableStateOf(
            mapFocusTarget?.let { WakeUpPreset(it.label, it.latitude, it.longitude) }
                ?: wakeUpPresets.first()
        )
    }
    var alarmAlreadyFired by remember(selectedAlarmTarget, alarmEnabled) { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) onRequestGps() else onPermissionDenied()
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        if (granted) onRequestGps()
    }

    val centerLat = mapFocusTarget?.latitude ?: gpsTelemetry.latitude ?: 22.5656
    val centerLon = mapFocusTarget?.longitude ?: gpsTelemetry.longitude ?: 88.3705
    val userLat = gpsTelemetry.latitude ?: 22.5656
    val userLon = gpsTelemetry.longitude ?: 88.3705

    val filteredPins = remember(selectedAmenity, liveOsmAmenities, centerLat, centerLon) {
        val combined = liveOsmAmenities + ExtendedTransitData.offlineStationAmenities
        combined.filter { pin ->
            selectedAmenity == AmenityCategory.ALL || pin.category == selectedAmenity
        }.sortedBy { GeoMath.haversineKm(centerLat, centerLon, it.latitude, it.longitude) }
    }

    // Monitor 2 km destination proximity wake-up alarm against live GPS
    val distanceToAlarmKm = remember(userLat, userLon, selectedAlarmTarget) {
        GeoMath.haversineKm(userLat, userLon, selectedAlarmTarget.lat, selectedAlarmTarget.lon)
    }

    LaunchedEffect(alarmEnabled, distanceToAlarmKm, gpsTelemetry.hasFix) {
        if (alarmEnabled && gpsTelemetry.hasFix && distanceToAlarmKm <= 2.0 && !alarmAlreadyFired) {
            alarmAlreadyFired = true
            onTriggerWakeUpAlarm(selectedAlarmTarget.label)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("satellite_map_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Layer Toggle Strip (Esri Satellite + Hybrid Labels ON by default, Street Map, Offline GPS Radar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MapLayerMode.entries.forEach { mode ->
                    FilterChip(
                        selected = layerMode == mode,
                        onClick = { layerMode = mode },
                        label = { Text(mode.label, fontSize = 11.sp, maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = when (mode) {
                                    MapLayerMode.SATELLITE_HYBRID -> Icons.Filled.Public
                                    MapLayerMode.STANDARD_STREET -> Icons.Filled.Layers
                                    MapLayerMode.OFFLINE_RADAR -> Icons.Filled.Radar
                                },
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.testTag("map_layer_${mode.name}")
                    )
                }
            }
        }

        // Interactive Map Card: Leaflet.js Esri Satellite (Default) OR Compose Canvas Offline GPS Radar
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("satellite_map_viewport")
            ) {
                Column {
                    if (isOnline && layerMode != MapLayerMode.OFFLINE_RADAR) {
                        LeafletSatelliteMapView(
                            centerLat = centerLat,
                            centerLon = centerLon,
                            userLat = userLat,
                            userLon = userLon,
                            focusLabel = mapFocusTarget?.label ?: "Active Hub",
                            isSatellite = layerMode == MapLayerMode.SATELLITE_HYBRID,
                            pins = filteredPins.take(18),
                            companions = groupCompanions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                        )
                    } else {
                        OfflineCanvasGpsRadar(
                            centerLat = centerLat,
                            centerLon = centerLon,
                            pins = filteredPins.take(12),
                            companions = groupCompanions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (mapFocusTarget != null) "Pinned: ${mapFocusTarget.label}"
                            else "${String.format(Locale.ENGLISH, "%.4f°N", centerLat)}, ${String.format(Locale.ENGLISH, "%.4f°E", centerLon)}",
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                ExternalLinksHelper.openMapsSatellite(
                                    context,
                                    centerLat,
                                    centerLon,
                                    mapFocusTarget?.label ?: "Live Location"
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Google Maps", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // One-Tap Station Amenities & Police / GRP Filter Pins
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Station Amenities & Police / GRP Locator (এক-ট্যাপ পিন)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AmenityCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedAmenity == cat,
                            onClick = {
                                selectedAmenity = cat
                                if (isOnline) onRefreshAmenities(cat)
                            },
                            label = { Text(cat.label, fontSize = 11.sp) },
                            modifier = Modifier.testTag("amenity_pin_${cat.id}")
                        )
                    }
                }
            }
        }

        // Top 5 Nearest Filtered Amenity Pins List
        items(filteredPins.take(5), key = { it.id }) { pin ->
            val dist = GeoMath.haversineKm(centerLat, centerLon, pin.latitude, pin.longitude)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (pin.category == AmenityCategory.POLICE_GRP) Color(0xFFDC2626).copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        ExternalLinksHelper.openMapsSatellite(context, pin.latitude, pin.longitude, pin.name)
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (pin.category == AmenityCategory.POLICE_GRP) Icons.Filled.LocalPolice else Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = if (pin.category == AmenityCategory.POLICE_GRP) Color(0xFFDC2626) else SignalEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(pin.name, style = MaterialTheme.typography.labelLarge)
                            Text("${pin.category.label} • ${pin.detail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        text = "${String.format(Locale.ENGLISH, "%.1f", dist)} km",
                        fontFamily = MonoCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Live Hardware GPS Speedometer (km/h) Card
        item {
            HardwareGpsSpeedometerCard(
                gpsTelemetry = gpsTelemetry,
                onRequestPermission = {
                    launcher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            )
        }

        // 2 km Destination Proximity Wake-Up Alarm Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (alarmEnabled) SignalSaffron.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.2.dp,
                    if (alarmEnabled) SignalSaffron else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("proximity_alarm_card")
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
                            Icon(Icons.Filled.Alarm, contentDescription = null, tint = SignalSaffron)
                            Column {
                                Text("2 km Destination Wake-Up Alarm", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Rings & speaks Bengali/English alert within 2 km of ${selectedAlarmTarget.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = alarmEnabled,
                            onCheckedChange = {
                                alarmEnabled = it
                                if (it) onRequestGps()
                            },
                            modifier = Modifier.testTag("proximity_alarm_switch")
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(wakeUpPresets) { preset ->
                            FilterChip(
                                selected = selectedAlarmTarget.label == preset.label,
                                onClick = { selectedAlarmTarget = preset },
                                label = { Text(preset.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Distance to ${selectedAlarmTarget.label}: ${String.format(Locale.ENGLISH, "%.2f", distanceToAlarmKm)} km",
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (distanceToAlarmKm <= 2.0) Color(0xFFDC2626) else SignalEmerald
                        )
                        OutlinedButton(
                            onClick = { onTriggerWakeUpAlarm(selectedAlarmTarget.label) },
                            modifier = Modifier.testTag("test_wakeup_alarm_button"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Test Alarm", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Group Trip / Friends Live Radar Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_trip_radar_card")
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Group Trip / Friends Live Radar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (groupRoomId.isNotBlank()) "Active Room: $groupRoomId (${groupCompanions.size} companions)"
                                    else "Create or join a Room ID to track group companions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (groupRoomId.isNotBlank()) {
                            OutlinedButton(
                                onClick = onLeaveRoom,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Leave", fontSize = 11.sp)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = roomInput,
                            onValueChange = { roomInput = it.uppercase() },
                            label = { Text("Room ID") },
                            placeholder = { Text("WB-7421") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = userNameInput,
                            onValueChange = { userNameInput = it },
                            label = { Text("Your Name") },
                            placeholder = { Text("Hasnad") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onJoinOrCreateRoom(roomInput, userNameInput) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("join_group_room_button")
                        ) {
                            Text(if (groupRoomId.isBlank()) "Create / Join Room" else "Update Room", fontSize = 12.sp)
                        }
                        if (groupRoomId.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val msg = "Join my Indian Travel Tracker Group Radar Room: $groupRoomId\n" +
                                        "My live GPS: https://maps.google.com/?q=$userLat,$userLon"
                                    ExternalLinksHelper.shareWhatsApp(context, "", msg)
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Invite", fontSize = 12.sp)
                            }
                        }
                    }

                    if (groupRoomId.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = companionNameInput,
                                onValueChange = { companionNameInput = it },
                                label = { Text("Friend Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = companionNoteInput,
                                onValueChange = { companionNoteInput = it },
                                label = { Text("Coach / Note") },
                                placeholder = { Text("Coach S4") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (companionNameInput.isNotBlank()) {
                                    // Place companion pin near active corridor/GPS for live group radar view
                                    val offsetLat = centerLat + ((groupCompanions.size + 1) * 0.0028)
                                    val offsetLon = centerLon + ((groupCompanions.size + 1) * 0.0021)
                                    onAddCompanion(companionNameInput, companionNoteInput, offsetLat, offsetLon)
                                    companionNameInput = ""
                                    companionNoteInput = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pin_companion_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pin Companion Check-In on Map & Radar")
                        }

                        groupCompanions.forEach { comp ->
                            val d = GeoMath.haversineKm(userLat, userLon, comp.latitude, comp.longitude)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${comp.name} (${comp.statusNote})", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "${String.format(Locale.ENGLISH, "%.2f", d)} km away • Updated ${comp.updatedAt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onRemoveCompanion(comp.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove Companion", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { DeveloperFooterCard() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LeafletSatelliteMapView(
    centerLat: Double,
    centerLon: Double,
    userLat: Double,
    userLon: Double,
    focusLabel: String,
    isSatellite: Boolean,
    pins: List<MapAmenityPin>,
    companions: List<GroupCompanion>,
    modifier: Modifier = Modifier
) {
    val htmlContent = remember(centerLat, centerLon, userLat, userLon, isSatellite, pins, companions, focusLabel) {
        buildLeafletHtml(centerLat, centerLon, userLat, userLon, focusLabel, isSatellite, pins, companions)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://unpkg.com/", htmlContent, "text/html", "UTF-8", null)
        }
    )
}

private fun buildLeafletHtml(
    centerLat: Double,
    centerLon: Double,
    userLat: Double,
    userLon: Double,
    focusLabel: String,
    isSatellite: Boolean,
    pins: List<MapAmenityPin>,
    companions: List<GroupCompanion>
): String {
    val safeLabel = focusLabel.replace("'", "\\'")
    val pinsJs = pins.joinToString("\n") { p ->
        val safeName = p.name.replace("'", "\\'")
        val safeDetail = p.detail.replace("'", "\\'")
        "L.circleMarker([${p.latitude},${p.longitude}],{radius:7,color:'#fff',weight:2,fillColor:'${p.category.markerHex}',fillOpacity:0.95}).addTo(map).bindPopup('<b>$safeName</b><br>${p.category.label}<br>$safeDetail');"
    }
    val compJs = companions.joinToString("\n") { c ->
        val safeName = c.name.replace("'", "\\'")
        val safeNote = c.statusNote.replace("'", "\\'")
        "L.circleMarker([${c.latitude},${c.longitude}],{radius:8,color:'#00E676',weight:2,fillColor:'#10B981',fillOpacity:1}).addTo(map).bindPopup('<b>Friend: $safeName</b><br>$safeNote');"
    }

    val tileSetup = if (isSatellite) {
        """
        L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', {
            maxZoom: 19, attribution: 'Esri Satellite'
        }).addTo(map);
        L.tileLayer('https://services.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}', {
            maxZoom: 19, opacity: 0.9
        }).addTo(map);
        """.trimIndent()
    } else {
        """
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19, attribution: 'OSM'
        }).addTo(map);
        """.trimIndent()
    }

    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>html,body,#map{margin:0;padding:0;width:100%;height:100%;background:#0A1120;}</style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            try {
              var map = L.map('map', {zoomControl: true}).setView([$centerLat, $centerLon], 14);
              $tileSetup
              L.circleMarker([$userLat, $userLon], {radius: 9, color: '#ffffff', weight: 3, fillColor: '#2563EB', fillOpacity: 1}).addTo(map).bindPopup('<b>You (Live GPS)</b>');
              L.marker([$centerLat, $centerLon]).addTo(map).bindPopup('<b>$safeLabel</b>');
              $pinsJs
              $compJs
            } catch (e) {
              document.getElementById('map').innerHTML = '<div style="color:#94A3B8;padding:18px;font-family:sans-serif;text-align:center;">Map tiles loading offline — switch to Offline GPS Radar above.</div>';
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}

@Composable
private fun OfflineCanvasGpsRadar(
    centerLat: Double,
    centerLon: Double,
    pins: List<MapAmenityPin>,
    companions: List<GroupCompanion>,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    Box(
        modifier = modifier
            .background(Color(0xFF04120E))
            .testTag("offline_gps_radar_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (size.minDimension / 2f) * 0.85f

            // Concentric radar rings (1 km, 2.5 km, 5 km)
            listOf(0.33f, 0.66f, 1.0f).forEach { frac ->
                drawCircle(
                    color = Color(0xFF00E676).copy(alpha = 0.25f),
                    radius = maxRadius * frac,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
            }
            // Crosshairs
            drawLine(Color(0xFF00E676).copy(alpha = 0.2f), Offset(center.x - maxRadius, center.y), Offset(center.x + maxRadius, center.y), 1f)
            drawLine(Color(0xFF00E676).copy(alpha = 0.2f), Offset(center.x, center.y - maxRadius), Offset(center.x, center.y + maxRadius), 1f)

            // Sweep beam
            val rad = Math.toRadians(sweepAngle.toDouble())
            val endX = center.x + (maxRadius * cos(rad)).toFloat()
            val endY = center.y + (maxRadius * sin(rad)).toFloat()
            drawLine(
                color = Color(0xFF00E676).copy(alpha = 0.75f),
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 3f
            )

            // Plot nearby Amenity / GRP pins by true bearing & capped 5 km radar scale
            pins.forEach { pin ->
                val distKm = GeoMath.haversineKm(centerLat, centerLon, pin.latitude, pin.longitude)
                val normR = ((distKm / 5.0).coerceIn(0.12, 0.95) * maxRadius).toFloat()
                val bearingRad = Math.toRadians(GeoMath.bearingDegrees(centerLat, centerLon, pin.latitude, pin.longitude) - 90.0)
                val px = center.x + (normR * cos(bearingRad)).toFloat()
                val py = center.y + (normR * sin(bearingRad)).toFloat()
                val pinColor = if (pin.category == AmenityCategory.POLICE_GRP) Color(0xFFEF4444) else Color(0xFFFFB300)
                drawCircle(color = pinColor, radius = 7f, center = Offset(px, py))
            }

            // Plot Group Companions
            companions.forEach { comp ->
                val distKm = GeoMath.haversineKm(centerLat, centerLon, comp.latitude, comp.longitude)
                val normR = ((distKm / 5.0).coerceIn(0.15, 0.9) * maxRadius).toFloat()
                val bearingRad = Math.toRadians(GeoMath.bearingDegrees(centerLat, centerLon, comp.latitude, comp.longitude) - 90.0)
                val px = center.x + (normR * cos(bearingRad)).toFloat()
                val py = center.y + (normR * sin(bearingRad)).toFloat()
                drawCircle(color = Color(0xFF38BDF8), radius = 9f, center = Offset(px, py))
            }

            // Center User Blip
            drawCircle(color = Color(0xFF00E676), radius = 10f, center = center)
            drawCircle(color = Color.White, radius = 4f, center = center)
        }

        // Compass & Legend overlays
        Text(
            text = "OFFLINE GPS RADAR (5 km) • N ↑",
            fontFamily = MonoCodeFontFamily,
            fontSize = 10.sp,
            color = Color(0xFF00E676),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        )
        Text(
            text = "● You  ● Amenities  ● Police/GRP  ● Friends",
            fontSize = 10.sp,
            color = Color(0xFFCBD5E1),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
        )
    }
}

@Composable
private fun HardwareGpsSpeedometerCard(
    gpsTelemetry: GpsTelemetry,
    onRequestPermission: () -> Unit
) {
    val speed = gpsTelemetry.speedKmh.coerceIn(0f, 160f)
    val sweepFraction = (speed / 140f).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gps_speedometer_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Radial Hardware GPS Speedometer Gauge
            Box(
                modifier = Modifier.size(106.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 14f, cap = StrokeCap.Round)
                    val arcSize = Size(size.width - 18f, size.height - 18f)
                    val topLeft = Offset(9f, 9f)
                    drawArc(
                        color = Color(0xFFCBD5E1).copy(alpha = 0.3f),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                    drawArc(
                        color = if (speed > 90f) Color(0xFFDC2626) else SignalEmerald,
                        startAngle = 140f,
                        sweepAngle = 260f * sweepFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${speed.toInt()}",
                        fontFamily = MonoCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("km/h", fontFamily = MonoCodeFontFamily, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(17.dp))
                    Text("Hardware GPS Speedometer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Provider: ${gpsTelemetry.providerLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Accuracy: ±${gpsTelemetry.accuracyMeters.toInt()}m • Alt: ${gpsTelemetry.altitudeMeters.toInt()}m",
                    fontFamily = MonoCodeFontFamily,
                    fontSize = 11.sp
                )
                if (!gpsTelemetry.isPermissionGranted) {
                    OutlinedButton(
                        onClick = onRequestPermission,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Enable Hardware GPS", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
