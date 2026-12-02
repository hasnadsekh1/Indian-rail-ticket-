package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LiveTrainBoardSnapshot
import com.example.data.LiveTrainStatus
import com.example.data.LiveTrainStatusEngine
import com.example.data.LocalCorridor
import com.example.data.LocalTrain
import com.example.data.RailDataRepository
import com.example.data.SealdahSouthBranch
import com.example.data.TrainLiveFilter
import com.example.data.TrainRunState
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.components.TrainLiveFilterRow
import com.example.ui.components.TrainLiveStatusBanner
import com.example.ui.theme.CoachGeneral
import com.example.ui.theme.CoachLadies
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron

@Composable
fun LocalTrainsTab(
    liveTrainBoard: LiveTrainBoardSnapshot,
    alertTrainIds: Set<String>,
    onToggleAlert: (LocalTrain) -> Unit,
    onOpenOnBoardTracker: (LocalTrain) -> Unit
) {
    val context = LocalContext.current
    var selectedCorridor by remember { mutableStateOf(LocalCorridor.SEALDAH_SOUTH) }
    var selectedSouthBranch by remember { mutableStateOf(SealdahSouthBranch.ALL) }
    var selectedLiveFilter by remember { mutableStateOf(TrainLiveFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showLadiesGuideDialog by remember { mutableStateOf(false) }
    var showStationCodesDialog by remember { mutableStateOf(false) }

    val baseFilteredTrains = remember(selectedCorridor, selectedSouthBranch, searchQuery, liveTrainBoard) {
        val matched = RailDataRepository.localTrains.filter { train ->
            val matchesCorridor = selectedCorridor == LocalCorridor.ALL || train.corridor == selectedCorridor
            val matchesBranch = selectedCorridor != LocalCorridor.SEALDAH_SOUTH ||
                selectedSouthBranch == SealdahSouthBranch.ALL ||
                train.southBranch == selectedSouthBranch
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                train.number.lowercase().contains(q) ||
                train.nameEn.lowercase().contains(q) ||
                train.nameBn.lowercase().contains(q) ||
                train.stops.any { it.nameEn.lowercase().contains(q) || it.code.lowercase().contains(q) }
            matchesCorridor && matchesBranch && matchesSearch
        }
        LiveTrainStatusEngine.sortLocalTrainsByLivePriority(matched, liveTrainBoard.localStatuses)
    }

    val liveCount = remember(baseFilteredTrains, liveTrainBoard) {
        baseFilteredTrains.count { liveTrainBoard.localStatuses[it.id]?.state == TrainRunState.LIVE_RUNNING }
    }
    val upcomingCount = remember(baseFilteredTrains, liveTrainBoard) {
        baseFilteredTrains.count { liveTrainBoard.localStatuses[it.id]?.state == TrainRunState.NEXT_UPCOMING }
    }

    val filteredTrains = remember(baseFilteredTrains, selectedLiveFilter, liveTrainBoard) {
        when (selectedLiveFilter) {
            TrainLiveFilter.ALL -> baseFilteredTrains
            TrainLiveFilter.LIVE_ONLY -> baseFilteredTrains.filter {
                liveTrainBoard.localStatuses[it.id]?.state == TrainRunState.LIVE_RUNNING
            }
            TrainLiveFilter.UPCOMING_NEXT -> baseFilteredTrains.filter {
                liveTrainBoard.localStatuses[it.id]?.state == TrainRunState.NEXT_UPCOMING
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("local_trains_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Live Priority Filter Toggle (All | Live Running Only | Upcoming Next)
        item {
            TrainLiveFilterRow(
                selectedFilter = selectedLiveFilter,
                allCount = baseFilteredTrains.size,
                liveCount = liveCount,
                upcomingCount = upcomingCount,
                updatedTimeLabel = liveTrainBoard.updatedTimeLabel,
                testTagPrefix = "local",
                onSelectFilter = { selectedLiveFilter = it }
            )
        }

        // Quick Action Row: UTS Booking, Ladies Coach Guide, Station Code Dictionary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        ExternalLinksHelper.openUrl(context, "https://www.utsonmobile.indianrail.gov.in/")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("uts_book_ticket_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                ) {
                    Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Book UTS", fontSize = 12.sp, maxLines = 1)
                }

                OutlinedButton(
                    onClick = { showLadiesGuideDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ladies_coach_guide_button"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Woman, contentDescription = null, tint = CoachLadies, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ladies Coach", fontSize = 12.sp, maxLines = 1)
                }

                OutlinedButton(
                    onClick = { showStationCodesDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("station_codes_button"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stn Codes", fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        // Search Box
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search train no, station, or code (e.g. NMKA, 34792)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Local Trains") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("local_search_input")
            )
        }

        // Corridor Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LocalCorridor.entries) { corridor ->
                        FilterChip(
                            selected = selectedCorridor == corridor,
                            onClick = {
                                selectedCorridor = corridor
                                if (corridor != LocalCorridor.SEALDAH_SOUTH) {
                                    selectedSouthBranch = SealdahSouthBranch.ALL
                                }
                            },
                            label = {
                                Text("${corridor.labelEn} (${corridor.labelBn})", fontSize = 12.sp)
                            },
                            modifier = Modifier.testTag("corridor_${corridor.id}")
                        )
                    }
                }

                if (selectedCorridor == LocalCorridor.SEALDAH_SOUTH) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SealdahSouthBranch.entries) { branch ->
                            FilterChip(
                                selected = selectedSouthBranch == branch,
                                onClick = { selectedSouthBranch = branch },
                                label = { Text(branch.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Section Banner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredTrains.size} Local Trains • Tap any train for Live GPS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (alertTrainIds.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SignalEmerald.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${alertTrainIds.size} Alerts ON",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalEmerald,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Train Timetable Cards
        if (filteredTrains.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.Train,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text("No local trains match your filter", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Try clearing the search query or switching corridor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredTrains, key = { it.id }) { train ->
                LocalTrainCard(
                    train = train,
                    liveStatus = liveTrainBoard.localStatuses[train.id],
                    isAlertEnabled = alertTrainIds.contains(train.id),
                    onToggleAlert = { onToggleAlert(train) },
                    onBoardClick = { onOpenOnBoardTracker(train) }
                )
            }
        }

        item { DeveloperFooterCard() }
    }

    if (showLadiesGuideDialog) {
        LadiesCoachGuideDialog(onDismiss = { showLadiesGuideDialog = false })
    }

    if (showStationCodesDialog) {
        StationCodeDictionaryDialog(onDismiss = { showStationCodesDialog = false })
    }
}

@Composable
private fun LocalTrainCard(
    train: LocalTrain,
    liveStatus: LiveTrainStatus?,
    isAlertEnabled: Boolean,
    onToggleAlert: () -> Unit,
    onBoardClick: () -> Unit
) {
    val isLiveNow = liveStatus?.state == TrainRunState.LIVE_RUNNING
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isLiveNow || train.isLadiesSpecial) 1.5.dp else 1.dp,
            color = when {
                isLiveNow -> Color(0xFF16A34A).copy(alpha = 0.7f)
                train.isLadiesSpecial -> CoachLadies.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLiveNow) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onBoardClick)
            .testTag("local_train_card_${train.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            liveStatus?.let { TrainLiveStatusBanner(status = it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (train.isLadiesSpecial) CoachLadies else MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = train.number,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = train.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = train.nameBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onToggleAlert,
                    modifier = Modifier.testTag("alert_bell_${train.number}")
                ) {
                    Icon(
                        imageVector = if (isAlertEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = if (isAlertEnabled) "Daily Alert Active" else "Set Daily Alert",
                        tint = if (isAlertEnabled) SignalSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Timing & Metadata Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${train.departureTime} → ${train.arrivalTime}",
                        fontFamily = MonoCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = train.platform,
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "${train.frequency} • ₹${train.fareInr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SignalEmerald,
                    fontWeight = FontWeight.Bold
                )
            }

            // Stops preview chips
            Text(
                text = train.stops.joinToString(" → ") { "${it.nameEn} (${it.code})" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Action Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (train.isLadiesSpecial) "★ Matribhumi Ladies Special • ${train.coaches}" else train.coaches,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (train.isLadiesSpecial) CoachLadies else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (train.isLadiesSpecial) FontWeight.Bold else FontWeight.Normal
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SignalEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = "I Am On Board",
                            tint = SignalEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "I Am On Board (GPS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LadiesCoachGuideDialog(onDismiss: () -> Unit) {
    val coaches12 = listOf("M1", "LADY", "G3", "G4", "G5", "G6", "G7", "G8", "G9", "G10", "LADY", "M2")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Woman, contentDescription = null, tint = CoachLadies)
                Text("Ladies Coach & Matribhumi Guide", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Standard 12-Car Sealdah & Howrah EMU Coach Position:",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(coaches12) { code ->
                        val isLady = code == "LADY"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isLady) CoachLadies else CoachGeneral)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = code,
                                fontFamily = MonoCodeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Text(
                    text = "• 2nd coach from Front & 2nd coach from Rear are reserved for Ladies (marked Pink/Yellow stripe).\n• Vendor/Disabled compartments sit next to motor coaches (M1/M2).\n• Matribhumi Ladies Specials operate Mon–Sat morning (08:25 LKPR–SDAH, 08:40 BRP–SDAH) and evening peak (17:45–18:55 from SDAH).\n• RPF Women Security Helpline: Dial 139 or 182.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun StationCodeDictionaryDialog(onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        RailDataRepository.stationCodes.filter {
            q.isEmpty() ||
                it.code.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.nameBn.lowercase().contains(q) ||
                it.division.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Offline Station Code Dictionary", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Type NMKA, SDAH, HWH, NJP...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.code }) { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = st.code,
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${st.nameEn} (${st.nameBn})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${st.division} • ${st.corridorHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
