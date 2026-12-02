package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ActiveTrackerTarget
import com.example.data.GpsTelemetry
import com.example.data.RouteStop
import com.example.data.TrackerKind
import com.example.data.VoiceLanguage
import com.example.platform.GeoMath
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveOnBoardTrackerSheet(
    target: ActiveTrackerTarget,
    gpsTelemetry: GpsTelemetry,
    voiceLanguage: VoiceLanguage,
    onSelectVoiceLanguage: (VoiceLanguage) -> Unit,
    onRequestStartGps: () -> Unit,
    onMarkPermissionDenied: () -> Unit,
    onAnnounceStop: (RouteStop, Boolean) -> Unit,
    onStopVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isBus = target.kind == TrackerKind.GOVT_BUS

    var autoAnnounce by remember { mutableStateOf(true) }
    var manualStopIndex by remember(target.id) { mutableIntStateOf(0) }
    var useGpsAutoMatch by remember(target.id) { mutableStateOf(true) }
    var lastAutoAnnouncedIndex by remember(target.id) { mutableIntStateOf(-1) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) {
            onRequestStartGps()
        } else {
            onMarkPermissionDenied()
        }
    }

    LaunchedEffect(target.id) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            onRequestStartGps()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Match GPS location against corridor stops via Haversine formula
    val gpsNearestPair: Pair<Int, Double>? = remember(gpsTelemetry.latitude, gpsTelemetry.longitude, target.stops) {
        val lat = gpsTelemetry.latitude
        val lon = gpsTelemetry.longitude
        if (lat != null && lon != null && target.stops.isNotEmpty()) {
            GeoMath.findNearestStopIndex(lat, lon, target.stops)
        } else {
            null
        }
    }

    val isWithinCorridor = gpsNearestPair != null && gpsNearestPair.second <= 35.0
    val currentStopIdx = if (useGpsAutoMatch && isWithinCorridor) {
        gpsNearestPair!!.first
    } else {
        manualStopIndex.coerceIn(0, (target.stops.size - 1).coerceAtLeast(0))
    }

    val nextStopIdx = (currentStopIdx + 1).coerceAtMost((target.stops.size - 1).coerceAtLeast(0))
    val currentStop = target.stops.getOrNull(currentStopIdx)
    val nextStop = target.stops.getOrNull(nextStopIdx)
    val progressFraction = if (target.stops.size > 1) {
        currentStopIdx.toFloat() / (target.stops.size - 1).toFloat()
    } else 1f

    // Calculate live ETA to next stop
    val distanceToNextKm = remember(currentStop, nextStop, gpsTelemetry) {
        if (nextStop == null) 0.0
        else if (gpsTelemetry.latitude != null && gpsTelemetry.longitude != null && isWithinCorridor) {
            GeoMath.haversineKm(gpsTelemetry.latitude, gpsTelemetry.longitude, nextStop.latitude, nextStop.longitude)
        } else {
            (nextStop.distanceKm - (currentStop?.distanceKm ?: 0.0)).coerceAtLeast(0.0)
        }
    }
    val effectiveSpeedKmh = when {
        gpsTelemetry.hasFix && gpsTelemetry.speedKmh > 5f -> gpsTelemetry.speedKmh
        target.kind == TrackerKind.EXPRESS_TRAIN -> 68f
        target.kind == TrackerKind.LOCAL_TRAIN -> 42f
        else -> 34f
    }
    val etaMinutesNext = if (distanceToNextKm <= 0.1) 0 else ((distanceToNextKm / effectiveSpeedKmh) * 60).toInt().coerceAtLeast(1)

    LaunchedEffect(nextStopIdx, autoAnnounce) {
        if (autoAnnounce && nextStop != null && nextStopIdx != lastAutoAnnouncedIndex && currentStopIdx > 0) {
            lastAutoAnnouncedIndex = nextStopIdx
            onAnnounceStop(nextStop, isBus)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = target.codeNumber,
                                fontFamily = MonoCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = target.kind.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalSaffron,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = target.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${target.titleBn} • ${target.subtitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_tracker_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Live Tracker")
                }
            }

            // GPS Telemetry & Speed / ETA Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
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
                            Icon(
                                imageVector = if (gpsTelemetry.hasFix) Icons.Filled.GpsFixed else Icons.Filled.GpsNotFixed,
                                contentDescription = "GPS Status",
                                tint = if (gpsTelemetry.hasFix) SignalEmerald else SignalSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when {
                                    isWithinCorridor -> "Live GPS Locked on Corridor"
                                    gpsTelemetry.hasFix -> "GPS Active (${String.format(Locale.ENGLISH, "%.1f", gpsNearestPair?.second ?: 0.0)} km away • Manual Step Ready)"
                                    else -> gpsTelemetry.providerLabel
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!gpsTelemetry.isPermissionGranted) {
                            OutlinedButton(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            ) {
                                Text("Enable GPS", fontSize = 11.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryStatItem(
                            icon = Icons.Filled.Speed,
                            label = if (gpsTelemetry.hasFix && gpsTelemetry.speedKmh > 1f) "GPS Speed" else "Est. Speed",
                            value = "${effectiveSpeedKmh.toInt()} km/h"
                        )
                        TelemetryStatItem(
                            icon = Icons.Filled.MyLocation,
                            label = "Next Stop Dist",
                            value = String.format(Locale.ENGLISH, "%.1f km", distanceToNextKm)
                        )
                        TelemetryStatItem(
                            icon = Icons.Filled.NotificationsActive,
                            label = "ETA Next",
                            value = if (etaMinutesNext == 0) "Arriving" else "$etaMinutesNext min"
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SignalEmerald,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Bengali / English Voice Station Announcer Panel
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Voice Announcer",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Voice Announcer (বাংলা / EN)",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Auto", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = autoAnnounce,
                                onCheckedChange = { autoAnnounce = it }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VoiceLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = voiceLanguage == lang,
                                onClick = { onSelectVoiceLanguage(lang) },
                                label = { Text(lang.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                nextStop?.let { onAnnounceStop(it, isBus) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("announce_next_stop_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Announce: ${nextStop?.nameEn ?: "Stop"}",
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onStopVoice,
                            modifier = Modifier.testTag("stop_voice_button")
                        ) {
                            Icon(Icons.Filled.StopCircle, contentDescription = "Stop Voice", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Route Progress Timeline (tap any station to mark current position on-board)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tap any ${if (isBus) "bus stop" else "station"} to update on-board position",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (currentStopIdx < target.stops.lastIndex) {
                    Text(
                        text = "Next Stop →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                useGpsAutoMatch = false
                                manualStopIndex = (currentStopIdx + 1).coerceAtMost(target.stops.lastIndex)
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("advance_stop_button")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(target.stops) { idx, stop ->
                    val isPassed = idx < currentStopIdx
                    val isCurrent = idx == currentStopIdx
                    val isNext = idx == nextStopIdx && idx != currentStopIdx

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    isNext -> SignalSaffron.copy(alpha = 0.12f)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable {
                                useGpsAutoMatch = false
                                manualStopIndex = idx
                                onAnnounceStop(stop, isBus)
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> SignalEmerald
                                        isPassed -> MaterialTheme.colorScheme.primary
                                        isNext -> SignalSaffron
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stop.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isCurrent || isNext) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = stop.code,
                                    fontFamily = MonoCodeFontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${stop.nameBn} • ${stop.distanceKm.toInt()} km${if (!isBus) " • ${stop.platformHint}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stop.scheduledTime,
                                fontFamily = MonoCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = when {
                                    isCurrent -> "ON BOARD"
                                    isPassed -> "Passed"
                                    isNext -> "NEXT STOP"
                                    else -> "Upcoming"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    isCurrent -> SignalEmerald
                                    isNext -> SignalSaffron
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    if (idx < target.stops.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 34.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            fontFamily = MonoCodeFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
