package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsSubway
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IndianState
import com.example.data.MetroBusAndUtilityData
import com.example.data.MetroLine
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import kotlin.math.abs

@Composable
fun MetroRailTab(selectedState: IndianState) {
    val systems = MetroBusAndUtilityData.metroSystems
    var selectedSystemId by remember { mutableStateOf("kolkata") }

    // Highlight matching metro when user switches state
    LaunchedEffect(selectedState) {
        val matching = systems.firstOrNull { it.stateId == selectedState.id }
        if (matching != null) {
            selectedSystemId = matching.id
        }
    }

    val activeSystem = remember(selectedSystemId) {
        systems.firstOrNull { it.id == selectedSystemId } ?: systems.first()
    }
    var selectedLineId by remember(activeSystem.id) {
        mutableStateOf(activeSystem.lines.first().id)
    }
    val activeLine = remember(activeSystem, selectedLineId) {
        activeSystem.lines.firstOrNull { it.id == selectedLineId } ?: activeSystem.lines.first()
    }

    // Interactive Fare & Travel Time Calculator state
    var fromIndex by remember(activeLine.id) { mutableIntStateOf(0) }
    var toIndex by remember(activeLine.id) { mutableIntStateOf((activeLine.stations.size - 1).coerceAtLeast(0)) }
    var fromMenuOpen by remember { mutableStateOf(false) }
    var toMenuOpen by remember { mutableStateOf(false) }

    val stopsCount = abs(toIndex - fromIndex)
    val estimatedMinutes = (stopsCount * 2.5).toInt().coerceAtLeast(if (stopsCount == 0) 0 else 3)
    val estimatedFareInr = calculateMetroFare(activeSystem.id, stopsCount)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("metro_rail_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // City Metro Selector (Kolkata default + Indian Metros)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Indian Metro Networks (কলকাতা ও ভারত মেট্রো)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(systems, key = { it.id }) { sys ->
                        FilterChip(
                            selected = sys.id == activeSystem.id,
                            onClick = { selectedSystemId = sys.id },
                            label = { Text("${sys.cityEn} (${sys.cityBn})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("metro_city_${sys.id}")
                        )
                    }
                }
            }
        }

        // Smart Card Advisory Banner
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Filled.DirectionsSubway,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = activeSystem.smartCardNote,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Line Selector Chips (Blue, Green, Purple, Orange for Kolkata)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeSystem.lines, key = { it.id }) { line ->
                    val isSelected = line.id == activeLine.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) line.color else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, line.color),
                        onClick = { selectedLineId = line.id },
                        modifier = Modifier.testTag("metro_line_${line.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else line.color)
                            )
                            Text(
                                text = line.nameEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Interactive Fare & Travel Time Calculator Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, activeLine.color.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Instant Fare & Time Calculator (${activeLine.nameEn})",
                        style = MaterialTheme.typography.titleSmall,
                        color = activeLine.color
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box {
                                OutlinedButton(
                                    onClick = { fromMenuOpen = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("metro_from_selector")
                                ) {
                                    Text(
                                        text = "From: ${activeLine.stations.getOrElse(fromIndex) { "" }}",
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                                }
                                DropdownMenu(
                                    expanded = fromMenuOpen,
                                    onDismissRequest = { fromMenuOpen = false }
                                ) {
                                    activeLine.stations.forEachIndexed { idx, st ->
                                        DropdownMenuItem(
                                            text = { Text(st) },
                                            onClick = {
                                                fromIndex = idx
                                                fromMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }

                            Box {
                                OutlinedButton(
                                    onClick = { toMenuOpen = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("metro_to_selector")
                                ) {
                                    Text(
                                        text = "To: ${activeLine.stations.getOrElse(toIndex) { "" }}",
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                                }
                                DropdownMenu(
                                    expanded = toMenuOpen,
                                    onDismissRequest = { toMenuOpen = false }
                                ) {
                                    activeLine.stations.forEachIndexed { idx, st ->
                                        DropdownMenuItem(
                                            text = { Text(st) },
                                            onClick = {
                                                toIndex = idx
                                                toMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val temp = fromIndex
                                fromIndex = toIndex
                                toIndex = temp
                            },
                            modifier = Modifier.testTag("metro_swap_stations")
                        ) {
                            Icon(Icons.Filled.SwapVert, contentDescription = "Swap Stations")
                        }
                    }

                    // Calculated Result Strip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activeLine.color.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Token Fare", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "₹$estimatedFareInr",
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = activeLine.color
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Stops", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "$stopsCount",
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Est. Ride Time", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "$estimatedMinutes min",
                                    fontFamily = MonoCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SignalEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // All Lines Overview Cards
        items(activeSystem.lines, key = { "card_${it.id}" }) { line ->
            MetroLineDetailCard(line = line, isHighlighted = line.id == activeLine.id)
        }

        item { DeveloperFooterCard() }
    }
}

@Composable
private fun MetroLineDetailCard(line: MetroLine, isHighlighted: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) line.color else MaterialTheme.colorScheme.outlineVariant
        )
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
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(line.color)
                    )
                    Column {
                        Text(line.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(line.nameBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = line.color.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = line.fareRange,
                        fontFamily = MonoCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = line.color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = line.corridorSummary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = SignalEmerald)
                    Text("First: ${line.firstTrain}", style = MaterialTheme.typography.labelMedium)
                }
                Text("Last: ${line.lastTrain}", style = MaterialTheme.typography.labelMedium)
            }

            Text(
                text = "Frequency: ${line.headwayMinutes} • Interchanges: ${line.interchanges}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Stations (${line.stations.size}): ${line.stations.joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun calculateMetroFare(systemId: String, stops: Int): Int {
    if (stops == 0) return 0
    return if (systemId == "kolkata") {
        when {
            stops <= 2 -> 5
            stops <= 5 -> 10
            stops <= 10 -> 15
            stops <= 17 -> 20
            else -> 25
        }
    } else {
        when {
            stops <= 2 -> 10
            stops <= 5 -> 20
            stops <= 8 -> 30
            stops <= 12 -> 40
            else -> 50
        }
    }
}
