package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ExtendedTransitData
import com.example.data.FirstAidTopic
import com.example.data.GpsTelemetry
import com.example.data.HospitalDetail
import com.example.data.PharmacyItem
import com.example.platform.ExternalLinksHelper
import com.example.platform.GeoMath
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale

@Composable
fun HospitalsBloodTab(
    isOnline: Boolean,
    gpsTelemetry: GpsTelemetry,
    liveOsmHospitals: List<HospitalDetail>,
    liveOsmPharmacies: List<PharmacyItem>,
    isLoadingLive: Boolean,
    onRequestGps: () -> Unit,
    onPermissionDenied: () -> Unit,
    onFindNearestNow: () -> Unit,
    onViewOnSatelliteMap: (String, Double, Double) -> Unit
) {
    val context = LocalContext.current
    var selectedBloodGroup by remember { mutableStateOf("All") }
    var sortByGpsActive by remember { mutableStateOf(false) }
    var expandedFirstAidId by remember { mutableStateOf<String?>("fa_snake") }

    val bloodFilters = listOf("All", "A+", "B+", "O+", "AB+", "O-")

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) {
            onRequestGps()
            sortByGpsActive = true
            onFindNearestNow()
        } else {
            onPermissionDenied()
        }
    }

    val refLat = gpsTelemetry.latitude ?: 22.5656
    val refLon = gpsTelemetry.longitude ?: 88.3705

    val sortedHospitals = remember(liveOsmHospitals, selectedBloodGroup, sortByGpsActive, refLat, refLon) {
        val all = liveOsmHospitals + ExtendedTransitData.hospitalsDetailed
        all.filter { h ->
            selectedBloodGroup == "All" || h.bloodGroupsAvailable.contains(selectedBloodGroup)
        }.map { h ->
            h to GeoMath.haversineKm(refLat, refLon, h.latitude, h.longitude)
        }.let { paired ->
            if (sortByGpsActive || gpsTelemetry.hasFix) paired.sortedBy { it.second } else paired
        }
    }

    val allPharmacies = remember(liveOsmPharmacies, refLat, refLon) {
        (liveOsmPharmacies + ExtendedTransitData.pharmacies24x7).sortedBy {
            GeoMath.haversineKm(refLat, refLon, it.latitude, it.longitude)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hospitals_blood_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // One-Tap "Find Nearest Hospital Now (GPS)" Hero Button + Ambulance 108
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D).copy(alpha = 0.12f)),
                border = BorderStroke(1.5.dp, Color(0xFFDC2626))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onRequestGps()
                                sortByGpsActive = true
                                onFindNearestNow()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("find_nearest_hospital_gps_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        if (isLoadingLive) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find Nearest Hospital Now (GPS + Live OSM)")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { ExternalLinksHelper.dialPhone(context, "108") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Ambulance 108", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { ExternalLinksHelper.openUrl(context, "https://www.eraktkosh.in/") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Bloodtype, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("e-RaktKosh", fontSize = 12.sp)
                        }
                    }

                    Text(
                        text = if (gpsTelemetry.hasFix) {
                            "Sorted by exact distance from Live GPS • ${liveOsmHospitals.size} live OSM hospitals added"
                        } else if (isOnline) {
                            "Tap button above to lock GPS & fetch live nearby hospitals via OpenStreetMap Overpass"
                        } else {
                            "Offline Mode • Showing verified 24x7 Govt Medical Colleges & Trauma Centers"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Emergency Blood Bank & Donor Filter (A+, B+, O+, AB+, O-)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Emergency Blood Bank & Donor Filter (ব্লাড ব্যাংক ফিল্টার)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(bloodFilters) { group ->
                        FilterChip(
                            selected = selectedBloodGroup == group,
                            onClick = { selectedBloodGroup = group },
                            label = {
                                Text(
                                    text = if (group == "All") "All Groups" else group,
                                    fontFamily = if (group == "All") null else MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("blood_filter_$group")
                        )
                    }
                }
            }
        }

        // Hospital & Blood Bank Cards
        items(sortedHospitals, key = { it.first.id }) { (hosp, distKm) ->
            HospitalCardDetailed(
                hospital = hosp,
                distanceKm = distKm,
                onCall = { ExternalLinksHelper.dialPhone(context, hosp.emergencyPhone) },
                onRoute = { onViewOnSatelliteMap(hosp.nameEn, hosp.latitude, hosp.longitude) }
            )
        }

        // 24x7 Pharmacy / Medical Store Finder
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("pharmacy_24x7_section")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.LocalPharmacy, contentDescription = null, tint = SignalEmerald)
                        Column {
                            Text("24x7 Pharmacy & Fair Price Medical Stores", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("২৪x৭ ওষুধের দোকান ও সরকারি ন্যায্যমূল্যের ফার্মেসি", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    allPharmacies.take(8).forEachIndexed { idx, ph ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ph.nameEn, style = MaterialTheme.typography.labelLarge)
                                Text("${ph.area} • ${ph.hours}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(
                                onClick = { onViewOnSatelliteMap(ph.nameEn, ph.latitude, ph.longitude) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Map", fontSize = 11.sp)
                            }
                        }
                        if (idx < allPharmacies.take(8).lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        // Offline Bengali First-Aid Guide (Snakebite, Bleeding, Fainting, Heatstroke)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = SignalSaffron)
                    Column {
                        Text("Offline Bengali First-Aid Guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("জরুরি প্রাথমিক চিকিৎসা গাইড (অফলাইনে কাজ করে)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                ExtendedTransitData.bengaliFirstAidTopics.forEach { topic ->
                    FirstAidAccordionCard(
                        topic = topic,
                        expanded = expandedFirstAidId == topic.id,
                        onToggle = {
                            expandedFirstAidId = if (expandedFirstAidId == topic.id) null else topic.id
                        }
                    )
                }
            }
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun HospitalCardDetailed(
    hospital: HospitalDetail,
    distanceKm: Double,
    onCall: () -> Unit,
    onRoute: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (hospital.isLiveOsm) SignalEmerald else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (hospital.isLiveOsm) SignalEmerald else Color(0xFFDC2626).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = hospital.typeBadge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hospital.isLiveOsm) Color.White else Color(0xFFDC2626),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = "${String.format(Locale.ENGLISH, "%.1f", distanceKm)} km away",
                    fontFamily = MonoCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = Color(0xFFDC2626))
                Column(modifier = Modifier.weight(1f)) {
                    Text(hospital.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(hospital.nameBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = "Blood Bank: ${hospital.bloodBankInfo} (${hospital.bloodGroupsAvailable.joinToString(", ")})",
                style = MaterialTheme.typography.labelMedium,
                color = SignalEmerald
            )
            Text(
                text = "${hospital.address} • ${hospital.cityState}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Call ${hospital.emergencyPhone}", fontSize = 11.sp, maxLines = 1)
                }
                OutlinedButton(onClick = onRoute) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Satellite", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun FirstAidAccordionCard(
    topic: FirstAidTopic,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("first_aid_${topic.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(topic.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${topic.titleEn} • ${topic.urgencyBadge}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFDC2626))
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand First Aid"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    topic.doStepsBn.forEach { step ->
                        Text(step, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    topic.doStepsEn.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDC2626).copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "সতর্কতা / Avoid: ${topic.avoidWarning}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
