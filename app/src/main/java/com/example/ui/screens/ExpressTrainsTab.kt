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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Train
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
import androidx.compose.material3.Text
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
import com.example.data.CoachType
import com.example.data.CoachUnit
import com.example.data.ExpressTrain
import com.example.data.IndianState
import com.example.data.LiveTrainBoardSnapshot
import com.example.data.LiveTrainStatus
import com.example.data.LiveTrainStatusEngine
import com.example.data.RailDataRepository
import com.example.data.TrainLiveFilter
import com.example.data.TrainRunState
import com.example.platform.ExternalLinksHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.components.TrainLiveFilterRow
import com.example.ui.components.TrainLiveStatusBanner
import com.example.ui.theme.CoachAc1
import com.example.ui.theme.CoachAc2
import com.example.ui.theme.CoachAc3
import com.example.ui.theme.CoachEngine
import com.example.ui.theme.CoachExecutive
import com.example.ui.theme.CoachGeneral
import com.example.ui.theme.CoachLadies
import com.example.ui.theme.CoachPantry
import com.example.ui.theme.CoachSleeper
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron

@Composable
fun ExpressTrainsTab(
    selectedState: IndianState,
    liveTrainBoard: LiveTrainBoardSnapshot,
    onOpenLiveTracker: (ExpressTrain) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var onlySelectedState by remember { mutableStateOf(false) }
    var selectedLiveFilter by remember { mutableStateOf(TrainLiveFilter.ALL) }

    val categories = listOf("All", "Vande Bharat", "Rajdhani", "Superfast")

    val baseFilteredTrains = remember(searchQuery, selectedCategory, onlySelectedState, selectedState, liveTrainBoard) {
        val matched = RailDataRepository.expressTrains.filter { train ->
            val matchesCat = selectedCategory == "All" || train.category.equals(selectedCategory, ignoreCase = true)
            val matchesState = !onlySelectedState || train.stateTags.contains(selectedState.id)
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                train.number.lowercase().contains(q) ||
                train.nameEn.lowercase().contains(q) ||
                train.nameBn.lowercase().contains(q) ||
                train.fromCode.lowercase().contains(q) ||
                train.toCode.lowercase().contains(q) ||
                train.stops.any { it.nameEn.lowercase().contains(q) || it.code.lowercase().contains(q) }
            matchesCat && matchesState && matchesQuery
        }
        LiveTrainStatusEngine.sortExpressTrainsByLivePriority(
            trains = matched,
            statuses = liveTrainBoard.expressStatuses,
            preferredStateId = selectedState.id
        )
    }

    val liveCount = remember(baseFilteredTrains, liveTrainBoard) {
        baseFilteredTrains.count { liveTrainBoard.expressStatuses[it.id]?.state == TrainRunState.LIVE_RUNNING }
    }
    val upcomingCount = remember(baseFilteredTrains, liveTrainBoard) {
        baseFilteredTrains.count { liveTrainBoard.expressStatuses[it.id]?.state == TrainRunState.NEXT_UPCOMING }
    }

    val filteredTrains = remember(baseFilteredTrains, selectedLiveFilter, liveTrainBoard) {
        when (selectedLiveFilter) {
            TrainLiveFilter.ALL -> baseFilteredTrains
            TrainLiveFilter.LIVE_ONLY -> baseFilteredTrains.filter {
                liveTrainBoard.expressStatuses[it.id]?.state == TrainRunState.LIVE_RUNNING
            }
            TrainLiveFilter.UPCOMING_NEXT -> baseFilteredTrains.filter {
                liveTrainBoard.expressStatuses[it.id]?.state == TrainRunState.NEXT_UPCOMING
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("express_trains_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Live Priority Filter Toggle (All | Live Running Only | Upcoming Next)
        item {
            TrainLiveFilterRow(
                selectedFilter = selectedLiveFilter,
                allCount = baseFilteredTrains.size,
                liveCount = liveCount,
                upcomingCount = upcomingCount,
                updatedTimeLabel = liveTrainBoard.updatedTimeLabel,
                testTagPrefix = "express",
                onSelectFilter = { selectedLiveFilter = it }
            )
        }

        // Official IRCTC & NTES Links Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalLinksHelper.openUrl(context, "https://www.irctc.co.in/nget/train-search") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("irctc_link_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("IRCTC Booking", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = { ExternalLinksHelper.openUrl(context, "https://enquiry.indianrail.gov.in/mntes/") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ntes_link_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NTES Live Status", fontSize = 12.sp)
                }
            }
        }

        // Search Field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Express, Vande Bharat, Rajdhani, 22301, HWH...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Express Trains") },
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
                    .testTag("express_search_input")
            )
        }

        // Category + State Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
                item {
                    FilterChip(
                        selected = onlySelectedState,
                        onClick = { onlySelectedState = !onlySelectedState },
                        label = { Text("${selectedState.englishName} Only", fontSize = 12.sp) }
                    )
                }
            }
        }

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
                        Text("No express trains match your filter", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Switch to All or clear search to view scheduled trains.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredTrains, key = { it.id }) { train ->
                ExpressTrainCard(
                    train = train,
                    liveStatus = liveTrainBoard.expressStatuses[train.id],
                    onTrackClick = { onOpenLiveTracker(train) }
                )
            }
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun ExpressTrainCard(
    train: ExpressTrain,
    liveStatus: LiveTrainStatus?,
    onTrackClick: () -> Unit
) {
    var selectedCoach by remember(train.id) { mutableStateOf<CoachUnit?>(null) }
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
    val isLiveNow = liveStatus?.state == TrainRunState.LIVE_RUNNING

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isLiveNow) 1.5.dp else 1.dp,
            color = if (isLiveNow) Color(0xFF16A34A).copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLiveNow) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("express_card_${train.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            liveStatus?.let { TrainLiveStatusBanner(status = it) }
            // Top Row: Train No + Category + Platform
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
                        color = if (train.category == "Vande Bharat") SignalSaffron else MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = train.number,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = train.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (train.hasPantry) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = "Pantry Car Available",
                            tint = SignalEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Exp ${train.platform}",
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Train Title Bilingual
            Column {
                Text(
                    text = train.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = train.nameBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Route & Timings Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = train.fromCode,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = train.departureTime, fontFamily = MonoCodeFontFamily, fontSize = 12.sp)
                        Text(
                            text = train.fromStation,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Train,
                            contentDescription = null,
                            tint = SignalSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = train.duration,
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = train.toCode,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = train.arrivalTime, fontFamily = MonoCodeFontFamily, fontSize = 12.sp)
                        Text(
                            text = train.toStation,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Running Days & Classes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    dayLetters.forEachIndexed { idx, letter ->
                        val runs = train.runningDays.getOrElse(idx) { true }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (runs) SignalEmerald else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (runs) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = train.classes.joinToString(" • "),
                    fontFamily = MonoCodeFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Visual Coach Position Rake Guide
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Visual Coach Position Guide (Tap a coach to inspect)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(train.coaches) { coach ->
                        val isPicked = selectedCoach == coach
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(colorForCoach(coach.type))
                                .clickable {
                                    selectedCoach = if (isPicked) null else coach
                                }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = coach.label,
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = coach.type.shortLabel,
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                selectedCoach?.let { picked ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "${picked.label} (${picked.type.shortLabel}): ${picked.detail}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Live GPS ETA Button
            Button(
                onClick = onTrackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("express_track_gps_${train.number}"),
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Live GPS ETA & Station Voice Announcer")
            }
        }
    }
}

private fun colorForCoach(type: CoachType): Color = when (type) {
    CoachType.ENGINE, CoachType.GENERATOR -> CoachEngine
    CoachType.GENERAL -> CoachGeneral
    CoachType.SLEEPER -> CoachSleeper
    CoachType.AC_3, CoachType.CHAIR_CAR -> CoachAc3
    CoachType.AC_2 -> CoachAc2
    CoachType.AC_1 -> CoachAc1
    CoachType.PANTRY -> CoachPantry
    CoachType.EXEC_CHAIR -> CoachExecutive
    CoachType.LADIES -> CoachLadies
}
