package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsSubway
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppTab
import com.example.data.IndianState
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.RailCobalt
import com.example.ui.theme.RailCobaltDark
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffronBright
import com.example.viewmodel.ClockState

@Composable
fun TransitHeaderBar(
    clockState: ClockState,
    isOnline: Boolean,
    isDarkMode: Boolean,
    isOledMode: Boolean,
    selectedState: IndianState,
    isSyncingLive: Boolean = false,
    lastLiveSyncLabel: String = "Offline Ready",
    onToggleDarkMode: () -> Unit,
    onToggleOledMode: () -> Unit,
    onSelectState: (IndianState) -> Unit,
    onLiveSyncClick: () -> Unit = {}
) {
    var stateDropdownExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isOledMode) {
                    Brush.verticalGradient(listOf(OledBlack, OledBlack))
                } else {
                    Brush.linearGradient(
                        colors = listOf(RailCobaltDark, RailCobalt, Color(0xFF124EA8))
                    )
                }
            )
    ) {
        if (!isOledMode) {
            Image(
                painter = painterResource(id = R.drawable.img_transit_hero_1796143838173),
                contentDescription = "Indian Rail and Ferry Bridge Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.24f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Top Brand Row + Online/Offline Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_full_title_en),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.app_full_title_bn),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFD699),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.developer_credit),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD8E6FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Live Online / Offline Status Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isOnline) Color(0xFF064E3B) else Color(0xFF7F1D1D),
                    border = BorderStroke(
                        1.dp,
                        if (isOnline) Color(0xFF34D399) else Color(0xFFF87171)
                    ),
                    modifier = Modifier.testTag("connectivity_status_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) Color(0xFF34D399) else Color(0xFFF87171))
                        )
                        Icon(
                            imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            contentDescription = if (isOnline) "Online" else "Offline",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isOnline) stringResource(R.string.status_online)
                            else stringResource(R.string.status_offline),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Live Digital Clock + Date + Live Govt & Route Sync Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isOledMode) Color(0xFF0D1117) else Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(
                    1.dp,
                    if (isOledMode) Color(0xFF1F2937) else Color.White.copy(alpha = 0.16f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Live Clock",
                            tint = SignalSaffronBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${clockState.timeText} • ${clockState.dateText}",
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("live_digital_clock")
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Live Govt & Route Sync Button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSyncingLive) SignalSaffronBright else SignalEmerald.copy(alpha = 0.85f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onLiveSyncClick)
                            .testTag("live_govt_route_sync_button")
                    ) {
                        Text(
                            text = if (isSyncingLive) "Syncing..." else "↻ Live Sync",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Control Strip: State Switcher + Dark Mode + OLED Battery Mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // State Switcher Pill
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOledMode) Color(0xFF0D1117) else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (isOledMode) Color(0xFF00E676) else Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { stateDropdownExpanded = true }
                            .testTag("state_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Selected State",
                                    tint = SignalSaffronBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${selectedState.displayLabel} • $lastLiveSyncLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Switch State",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = stateDropdownExpanded,
                        onDismissRequest = { stateDropdownExpanded = false }
                    ) {
                        IndianState.entries.forEach { st ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = st.displayLabel,
                                            fontWeight = if (st == selectedState) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = st.primaryHub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectState(st)
                                    stateDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Night / Dark Mode Toggle
                CompactModeToggleChip(
                    label = if (isDarkMode && !isOledMode) "Night" else "Light",
                    active = isDarkMode && !isOledMode,
                    icon = if (isDarkMode && !isOledMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                    activeColor = Color(0xFF1E3A8A),
                    onClick = onToggleDarkMode,
                    testTag = "dark_mode_toggle"
                )

                // Ultra Low-Battery OLED Mode Toggle
                CompactModeToggleChip(
                    label = "OLED",
                    active = isOledMode,
                    icon = Icons.Filled.BatterySaver,
                    activeColor = Color(0xFF065F46),
                    onClick = onToggleOledMode,
                    testTag = "oled_mode_toggle"
                )
            }
        }
    }
}

@Composable
private fun CompactModeToggleChip(
    label: String,
    active: Boolean,
    icon: ImageVector,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) activeColor else Color.White.copy(alpha = 0.14f),
        border = BorderStroke(
            1.dp,
            if (active) Color(0xFF34D399) else Color.White.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF6EE7B7) else Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TwelveTabNavigationBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedTab) {
        listState.animateScrollToItem(selectedTab.index.coerceAtLeast(0))
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("twelve_tab_bar")
            ) {
                items(AppTab.entries, key = { it.index }) { tab ->
                    val isSelected = tab == selectedTab
                    val containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    }
                    val contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = containerColor,
                        border = if (isSelected) null else BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("tab_${tab.index + 1}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = iconForTab(tab),
                                contentDescription = tab.titleEn,
                                tint = contentColor,
                                modifier = Modifier.size(17.dp)
                            )
                            Column {
                                Text(
                                    text = "${tab.index + 1}. ${tab.titleEn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = contentColor,
                                    maxLines = 1
                                )
                                Text(
                                    text = tab.titleBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = contentColor.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

private fun iconForTab(tab: AppTab): ImageVector = when (tab) {
    AppTab.LOCAL_TRAINS -> Icons.Filled.Train
    AppTab.EXPRESS_TRAINS -> Icons.Filled.DirectionsTransit
    AppTab.METRO_RAIL -> Icons.Filled.DirectionsSubway
    AppTab.GOVT_BUS -> Icons.Filled.DirectionsBus
    AppTab.FERRY_GHAT -> Icons.Filled.DirectionsBoat
    AppTab.CAB_BIKE -> Icons.Filled.LocalTaxi
    AppTab.HOTELS_SPOTS -> Icons.Filled.Hotel
    AppTab.HOSPITALS_BLOOD -> Icons.Filled.LocalHospital
    AppTab.SATELLITE_MAP -> Icons.Filled.Public
    AppTab.TRIP_TOOLS -> Icons.Filled.Build
    AppTab.SOS_MEDICAL -> Icons.Filled.HealthAndSafety
    AppTab.COMMUNITY_POSTS -> Icons.Filled.Forum
}

@Composable
fun DeveloperFooterCard() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp)
            .testTag("developer_footer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.developer_credit),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Offline-First Indian Transit Guide • Real GPS & Voice Announcer",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ReservedAdBannerSlot() {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .testTag("ad_banner_slot"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Commute,
                        contentDescription = "Banner Slot",
                        tint = SignalEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "AD BANNER SLOT (54dp) • Hasnad Sekh Travel Network",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
