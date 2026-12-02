package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GpsTelemetry
import com.example.data.MedicalId
import com.example.platform.ClipboardHelper
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SosMedicalIdTab(
    medicalId: MedicalId,
    gpsTelemetry: GpsTelemetry,
    isSirenActive: Boolean,
    onToggleSiren: () -> Unit,
    onStopSiren: () -> Unit,
    onSaveMedicalId: (MedicalId) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var name by remember(medicalId) { mutableStateOf(medicalId.fullName) }
    var blood by remember(medicalId) { mutableStateOf(medicalId.bloodGroup) }
    var contactName by remember(medicalId) { mutableStateOf(medicalId.emergencyContactName) }
    var contactPhone by remember(medicalId) { mutableStateOf(medicalId.emergencyPhone) }
    var allergies by remember(medicalId) { mutableStateOf(medicalId.allergies) }
    var notes by remember(medicalId) { mutableStateOf(medicalId.medicalNotes) }
    var showEditForm by remember(medicalId) { mutableStateOf(medicalId.fullName.isBlank()) }
    var isStrobeFlashActive by remember { mutableStateOf(false) }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val lat = gpsTelemetry.latitude ?: 22.5656
    val lon = gpsTelemetry.longitude ?: 88.3705
    val speedKmh = gpsTelemetry.speedKmh.toInt()

    fun shareSafeArrival() {
        val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
        val msg = "✅ I Reached Safely! ($stamp)\n" +
            "Location: https://maps.google.com/?q=$lat,$lon\n" +
            "Sent via Indian Travel Tracker (Dev: Hasnad Sekh)"
        ClipboardHelper.copyText(context, "Safe Arrival Check-In", msg, showToast = false)
        onShowMessage("Safe Arrival message copied & opening WhatsApp!")
        ExternalLinksHelper.shareWhatsApp(context, contactPhone, msg)
    }

    fun shareLiveLocationSpeedEta() {
        val stamp = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
        val etaNote = if (speedKmh > 5) "Moving at $speedKmh km/h" else "Stationary / Boarding"
        val msg = "📍 Live Travel Tracking Update ($stamp)\n" +
            "Live GPS: https://maps.google.com/?q=$lat,$lon\n" +
            "Speed & Status: $etaNote\n" +
            "Tracked via Indian Travel Tracker • Dev: Hasnad Sekh"
        ClipboardHelper.copyText(context, "Live GPS Location", msg, showToast = false)
        onShowMessage("Live GPS & Speed copied (offline fallback) — opening WhatsApp!")
        ExternalLinksHelper.shareWhatsApp(context, contactPhone, msg)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sos_medical_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. EMERGENCY SIREN & BRIGHT WHITE/RED FLASHLIGHT STROBE
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D).copy(alpha = 0.16f)),
                border = BorderStroke(1.5.dp, Color(0xFFDC2626)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sos_siren_flashlight_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFDC2626))
                        Column {
                            Text("Emergency SOS Siren & Screen Flashlight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("বিপদে জোরে সাইরেন ও ফ্ল্যাশলাইট চালু করুন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onToggleSiren,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sos_siren_toggle_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSirenActive) Color(0xFF111827) else Color(0xFFDC2626)
                            )
                        ) {
                            Icon(
                                imageVector = if (isSirenActive) Icons.Filled.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSirenActive) "STOP SIREN" else "SOS SIREN", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { isStrobeFlashActive = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sos_flashlight_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                        ) {
                            Icon(Icons.Filled.FlashlightOn, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WHITE/RED FLASH", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 2. SAFE-ARRIVAL & LIVE WHATSAPP SHARE
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SignalEmerald.copy(alpha = 0.12f)),
                border = BorderStroke(1.2.dp, SignalEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("safe_arrival_share_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Safe-Arrival & Live WhatsApp Tracking", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { shareSafeArrival() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("safe_arrival_checkin_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("I Reached Safely (Auto Check-In)")
                    }
                    OutlinedButton(
                        onClick = { shareLiveLocationSpeedEta() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_live_whatsapp_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Live Location, Speed & ETA (WhatsApp)", fontSize = 12.sp)
                    }
                    Text(
                        text = "Includes offline clipboard copy fallback • Credited to Dev: Hasnad Sekh",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. ONE-TAP EMERGENCY HELPLINES (139, 112, 108, 1091, 1554, 1363 + RailMadad)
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
                    Text("One-Tap National & Rail Emergency Helplines", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HelplineDialButton("Railway 139", "139", Color(0xFF0B3D91), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "139") }
                        HelplineDialButton("Police 112", "112", Color(0xFFDC2626), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "112") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HelplineDialButton("Ambulance 108", "108", Color(0xFFB91C1C), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "108") }
                        HelplineDialButton("Women 1091", "1091", Color(0xFFBE185D), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "1091") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HelplineDialButton("Coast Guard 1554", "1554", Color(0xFF0284C7), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "1554") }
                        HelplineDialButton("Tourist 1363", "1363", Color(0xFF00897B), Modifier.weight(1f)) { ExternalLinksHelper.dialPhone(context, "1363") }
                    }
                    OutlinedButton(
                        onClick = { ExternalLinksHelper.openUrl(context, "https://railmadad.indianrailways.gov.in/") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("railmadad_portal_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Official RailMadad Portal")
                    }
                }
            }
        }

        // 4. OFFLINE EMERGENCY MEDICAL ID / ICE DISPLAY CARD (LARGE BOLD TEXT)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ice_medical_id_card")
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = Color(0xFFDC2626))
                            Text("EMERGENCY MEDICAL ID / ICE", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showEditForm = !showEditForm },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showEditForm) "Hide Edit" else "Edit", fontSize = 11.sp)
                        }
                    }

                    // Large Bold Readable ICE Display
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = medicalId.fullName.ifBlank { "Tap Edit to Add Passenger Name" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Allergies: ${medicalId.allergies.ifBlank { "None listed" }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFDC2626)
                                )
                                if (medicalId.medicalNotes.isNotBlank()) {
                                    Text(
                                        text = "Notes: ${medicalId.medicalNotes}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = "ICE Contact: ${medicalId.emergencyContactName.ifBlank { "Not set" }} ${medicalId.emergencyPhone}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDC2626)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("BLOOD", fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
                                    Text(
                                        text = medicalId.bloodGroup,
                                        fontFamily = MonoCodeFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (medicalId.emergencyPhone.isNotBlank()) {
                        Button(
                            onClick = { ExternalLinksHelper.dialPhone(context, medicalId.emergencyPhone) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call ICE Now: ${medicalId.emergencyPhone}", fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = showEditForm) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Select Blood Group:", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(bloodGroups) { bg ->
                                    FilterChip(selected = blood == bg, onClick = { blood = bg }, label = { Text(bg) })
                                }
                            }
                            OutlinedTextField(
                                value = contactName,
                                onValueChange = { contactName = it },
                                label = { Text("Emergency Contact Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = contactPhone,
                                onValueChange = { contactPhone = it },
                                label = { Text("Emergency Phone / WhatsApp") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = allergies,
                                onValueChange = { allergies = it },
                                label = { Text("Allergies / Medical Conditions") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Medications / Doctor Note") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onSaveMedicalId(
                                        MedicalId(
                                            fullName = name.trim(),
                                            bloodGroup = blood,
                                            emergencyContactName = contactName.trim(),
                                            emergencyPhone = contactPhone.trim(),
                                            allergies = allergies.trim(),
                                            medicalNotes = notes.trim()
                                        )
                                    )
                                    showEditForm = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_medical_id_button")
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Medical ID Offline")
                            }
                        }
                    }
                }
            }
        }

        item { DeveloperFooterCard() }
    }

    // Full-screen Max-Brightness White/Red SOS Flashing Screen Flashlight Overlay
    if (isStrobeFlashActive) {
        StrobeFlashlightOverlay(
            isSirenActive = isSirenActive,
            onDismiss = {
                isStrobeFlashActive = false
                onStopSiren()
            }
        )
    }
}

@Composable
private fun HelplineDialButton(
    label: String,
    number: String,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.testTag("sos_call_$number"),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun StrobeFlashlightOverlay(
    isSirenActive: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isRedPhase by remember { mutableStateOf(false) }

    // Temporarily boost screen brightness to 100% while SOS screen flashlight is active
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val prevBrightness = window?.attributes?.screenBrightness ?: -1f
        window?.let { w ->
            val attrs = w.attributes
            attrs.screenBrightness = 1.0f
            w.attributes = attrs
        }
        onDispose {
            window?.let { w ->
                val attrs = w.attributes
                attrs.screenBrightness = prevBrightness
                w.attributes = attrs
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(320L)
            isRedPhase = !isRedPhase
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isRedPhase) Color(0xFFDC2626) else Color.White)
                .clickable(onClick = onDismiss)
                .testTag("sos_strobe_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "SOS EMERGENCY SIGNAL",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isRedPhase) Color.White else Color.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isSirenActive) "Siren + Max Brightness Flash Active" else "Max Brightness White/Red Strobe Active",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isRedPhase) Color.White else Color.Black
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("TAP ANYWHERE TO STOP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
