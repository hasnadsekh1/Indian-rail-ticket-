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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GpsTelemetry
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CabBikeTab(
    gpsTelemetry: GpsTelemetry,
    safeNightEnabled: Boolean,
    safeNightPhone: String,
    onSetSafeNight: (Boolean, String?) -> Unit,
    onRequestGps: () -> Unit
) {
    val context = LocalContext.current
    var pickupText by remember { mutableStateOf("Sealdah Station") }
    var dropText by remember { mutableStateOf("Howrah Junction / Esplanade") }
    var distanceKm by remember { mutableFloatStateOf(7.5f) }
    var nightPhoneInput by remember(safeNightPhone) { mutableStateOf(safeNightPhone) }
    var countdownSec by remember(safeNightEnabled) { mutableIntStateOf(600) } // 10 min = 600s
    var lastAlertDue by remember { mutableStateOf(false) }

    val activeLat = gpsTelemetry.latitude ?: 22.5656
    val activeLon = gpsTelemetry.longitude ?: 88.3705

    fun buildLiveShareText(): String {
        val mapsLink = "https://maps.google.com/?q=$activeLat,$activeLon"
        return "Safe Night Journey Live Check-In (Indian Travel Tracker by Hasnad Sekh)\n" +
            "Route: $pickupText -> $dropText (~${String.format(Locale.ENGLISH, "%.1f", distanceKm)} km)\n" +
            "Live GPS Location: $mapsLink\n" +
            "Speed: ${gpsTelemetry.speedKmh.toInt()} km/h"
    }

    // 10-minute automatic reminder countdown when Safe Night Journey is ON
    LaunchedEffect(safeNightEnabled) {
        if (safeNightEnabled) {
            countdownSec = 600
            lastAlertDue = false
            while (true) {
                delay(1000L)
                if (countdownSec > 0) {
                    countdownSec--
                } else {
                    lastAlertDue = true
                    ExternalLinksHelper.playProximityAlarmBeep()
                    ExternalLinksHelper.shareWhatsApp(context, nightPhoneInput, buildLiveShareText())
                    countdownSec = 600
                }
            }
        }
    }

    val bikeFare = (20 + (distanceKm * 7.5f)).roundToInt()
    val autoFare = (30 + (distanceKm * 12.5f)).roundToInt()
    val miniCabFare = (60 + (distanceKm * 15.5f)).roundToInt()
    val primeCabFare = (85 + (distanceKm * 20.0f)).roundToInt()
    val etaMin = (distanceKm * 2.8f).roundToInt().coerceAtLeast(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cab_bike_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Safe Night Journey Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (safeNightEnabled) Color(0xFF064E3B).copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (safeNightEnabled) SignalEmerald else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("safe_night_journey_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                imageVector = Icons.Filled.Security,
                                contentDescription = "Safe Night Journey",
                                tint = if (safeNightEnabled) SignalEmerald else SignalSaffron
                            )
                            Column {
                                Text(
                                    text = "Safe Night Journey (নিরাপদ রাতের যাত্রা)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Auto WhatsApp live location reminder every 10 mins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = safeNightEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) onRequestGps()
                                onSetSafeNight(enabled, nightPhoneInput.trim())
                            },
                            modifier = Modifier.testTag("safe_night_toggle")
                        )
                    }

                    OutlinedTextField(
                        value = nightPhoneInput,
                        onValueChange = { nightPhoneInput = it },
                        label = { Text("Trusted WhatsApp Phone (Family / Friend)") },
                        placeholder = { Text("e.g. 98300XXXXX") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (safeNightEnabled) {
                        val mins = countdownSec / 60
                        val secs = countdownSec % 60
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SignalEmerald.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lastAlertDue) "10-Min Check-In Triggered!" else "Next WhatsApp Share In:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SignalEmerald
                                )
                                Text(
                                    text = String.format(Locale.ENGLISH, "%02d:%02d", mins, secs),
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = SignalEmerald
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSetSafeNight(safeNightEnabled, nightPhoneInput.trim())
                            ExternalLinksHelper.shareWhatsApp(context, nightPhoneInput, buildLiveShareText())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_share_location_now"),
                        colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Live GPS Location on WhatsApp Now")
                    }
                }
            }
        }

        // Pickup & Drop Distance / Fare Estimator
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pickup & Drop Fare Estimator (ভাড়া ক্যালকুলেটর)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = pickupText,
                        onValueChange = { pickupText = it },
                        label = { Text("Pickup Point") },
                        trailingIcon = {
                            IconButton(onClick = {
                                onRequestGps()
                                pickupText = if (gpsTelemetry.hasFix) {
                                    "Live GPS (${String.format(Locale.ENGLISH, "%.4f", activeLat)}, ${String.format(Locale.ENGLISH, "%.4f", activeLon)})"
                                } else {
                                    "Current GPS Location"
                                }
                            }) {
                                Icon(Icons.Filled.MyLocation, contentDescription = "Use Live GPS")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = dropText,
                        onValueChange = { dropText = it },
                        label = { Text("Drop Destination") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Distance: ${String.format(Locale.ENGLISH, "%.1f", distanceKm)} km",
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Est. Ride: ~$etaMin min",
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 12.sp,
                            color = SignalEmerald
                        )
                    }

                    Slider(
                        value = distanceKm,
                        onValueChange = { distanceKm = it },
                        valueRange = 1f..60f,
                        modifier = Modifier.testTag("cab_distance_slider")
                    )

                    CabEstimateRow(Icons.Filled.TwoWheeler, "Bike Taxi (Rapido / Uber Moto)", "₹$bikeFare – ₹${bikeFare + 15}")
                    CabEstimateRow(Icons.Filled.ElectricRickshaw, "Auto / Reserve Toto", "₹$autoFare – ₹${autoFare + 25}")
                    CabEstimateRow(Icons.Filled.LocalTaxi, "Mini Cab / Yatri Sathi Non-AC", "₹$miniCabFare – ₹${miniCabFare + 35}")
                    CabEstimateRow(Icons.Filled.DirectionsCar, "Prime Sedan / AC SUV", "₹$primeCabFare – ₹${primeCabFare + 55}")
                }
            }
        }

        // One-Tap Booking Apps Passing Live GPS Coordinates
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "One-Tap Ride Booking (Passes Live GPS: ${String.format(Locale.ENGLISH, "%.3f", activeLat)}, ${String.format(Locale.ENGLISH, "%.3f", activeLon)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                ExternalLinksHelper.openUrl(
                                    context,
                                    "https://m.uber.com/ul/?action=setPickup&pickup[latitude]=$activeLat&pickup[longitude]=$activeLon"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("book_uber_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Uber", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                ExternalLinksHelper.openUrl(
                                    context,
                                    "https://book.olacabs.com/?lat=$activeLat&lng=$activeLon"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("book_ola_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D7C0F))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ola", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                ExternalLinksHelper.openUrl(
                                    context,
                                    "https://www.rapido.bike/?lat=$activeLat&lng=$activeLon"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("book_rapido_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                        ) {
                            Text("Rapido", fontSize = 12.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                ExternalLinksHelper.openUrl(
                                    context,
                                    "https://indrive.com/?lat=$activeLat&lon=$activeLon"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("book_indrive_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("inDrive", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                ExternalLinksHelper.openUrl(
                                    context,
                                    "https://yatrisathi.in/?lat=$activeLat&lng=$activeLon"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("book_yatrisathi_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Yatri Sathi", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun CabEstimateRow(icon: ImageVector, title: String, fare: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = fare,
                fontFamily = MonoCodeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = SignalEmerald
            )
        }
    }
}
