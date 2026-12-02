package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpressTrain
import com.example.data.LiveHighlightTrain
import com.example.data.LiveTrainBoardSnapshot
import com.example.data.LiveTrainStatus
import com.example.data.LocalTrain
import com.example.data.TrainLiveFilter
import com.example.data.TrainRunState
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron

private val LiveGreenDot = Color(0xFF16A34A)
private val UpcomingAmber = Color(0xFFD97706)
private val CompletedSlate = Color(0xFF64748B)

/**
 * Compact "Live Running Trains Right Now" horizontal highlight strip at the top of the dashboard.
 * Shows active Local & Express trains with one-tap jump into live GPS progress & Bengali voice tracker.
 */
@Composable
fun LiveRunningHighlightBar(
    snapshot: LiveTrainBoardSnapshot,
    onTrackLocalTrain: (LocalTrain) -> Unit,
    onTrackExpressTrain: (ExpressTrain) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    val totalLiveNow = snapshot.liveLocalCount + snapshot.liveExpressCount

    val infiniteTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_running_highlight_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .alpha(if (totalLiveNow > 0) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (totalLiveNow > 0) LiveGreenDot else UpcomingAmber)
                    )
                    Text(
                        text = if (totalLiveNow > 0) {
                            "🟢 Live Running Trains Right Now ($totalLiveNow)"
                        } else {
                            "🟡 Next Departing Trains Soon"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "30s Auto • ${snapshot.updatedTimeLabel}",
                            fontFamily = MonoCodeFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse Live Bar" else "Expand Live Bar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Horizontal Scrollable Active Trains Strip
            AnimatedVisibility(visible = expanded && snapshot.liveNowHighlights.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_highlight_carousel")
                ) {
                    items(snapshot.liveNowHighlights, key = { it.id }) { item ->
                        LiveHighlightMiniCard(
                            item = item,
                            onJumpToTracker = {
                                item.localTrain?.let(onTrackLocalTrain)
                                item.expressTrain?.let(onTrackExpressTrain)
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun LiveHighlightMiniCard(
    item: LiveHighlightTrain,
    onJumpToTracker: () -> Unit
) {
    val isLive = item.status.state == TrainRunState.LIVE_RUNNING
    val accentColor = if (isLive) LiveGreenDot else UpcomingAmber

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isLive) {
            LiveGreenDot.copy(alpha = 0.08f)
        } else {
            UpcomingAmber.copy(alpha = 0.08f)
        },
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onJumpToTracker)
            .testTag("live_highlight_card_${item.number}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = if (item.isExpress) SignalSaffron else MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = item.number,
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (item.isExpress) "EXPRESS" else "LOCAL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isLive) "🟢 ${item.status.progressPercent}%" else "🟡 ${item.status.shortLocationLabel}",
                        fontFamily = MonoCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = item.nameEn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.status.currentSegmentText,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (isLive) {
                LinearProgressIndicator(
                    progress = { (item.status.progressPercent / 100f).coerceIn(0.03f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = LiveGreenDot,
                    trackColor = LiveGreenDot.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.nameBn,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Open Live GPS & Voice Tracker",
                        tint = SignalEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "GPS + Voice",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SignalEmerald
                    )
                }
            }
        }
    }
}

/**
 * Reusable 3-way quick filter bar for Local Trains and Express Trains tabs:
 * All | Live Running Only | Upcoming Next
 */
@Composable
fun TrainLiveFilterRow(
    selectedFilter: TrainLiveFilter,
    allCount: Int,
    liveCount: Int,
    upcomingCount: Int,
    updatedTimeLabel: String,
    testTagPrefix: String,
    onSelectFilter: (TrainLiveFilter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_live_filter_row")
        ) {
            item {
                FilterChip(
                    selected = selectedFilter == TrainLiveFilter.ALL,
                    onClick = { onSelectFilter(TrainLiveFilter.ALL) },
                    label = { Text("All ($allCount)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("${testTagPrefix}_filter_all")
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == TrainLiveFilter.LIVE_ONLY,
                    onClick = { onSelectFilter(TrainLiveFilter.LIVE_ONLY) },
                    label = {
                        Text(
                            text = "🟢 Live Running Only ($liveCount)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LiveGreenDot.copy(alpha = 0.2f),
                        selectedLabelColor = LiveGreenDot
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_filter_live")
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == TrainLiveFilter.UPCOMING_NEXT,
                    onClick = { onSelectFilter(TrainLiveFilter.UPCOMING_NEXT) },
                    label = {
                        Text(
                            text = "🟡 Upcoming Next ($upcomingCount)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UpcomingAmber.copy(alpha = 0.2f),
                        selectedLabelColor = UpcomingAmber
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_filter_upcoming")
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = SignalEmerald,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Priority Sorted: Live Running First → Upcoming → Completed • Auto-updates 30s ($updatedTimeLabel)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Reusable real-time status banner inside each Local Train & Express Train card.
 * Displays LIVE RUNNING + estimated station/segment + progress %, NEXT / UPCOMING + countdown,
 * or DEPARTED / COMPLETED.
 */
@Composable
fun TrainLiveStatusBanner(status: LiveTrainStatus) {
    val (bgColor, accentColor, emoji) = when (status.state) {
        TrainRunState.LIVE_RUNNING -> Triple(
            LiveGreenDot.copy(alpha = 0.12f),
            LiveGreenDot,
            "🟢"
        )
        TrainRunState.NEXT_UPCOMING -> Triple(
            UpcomingAmber.copy(alpha = 0.12f),
            UpcomingAmber,
            "🟡"
        )
        TrainRunState.DEPARTED_COMPLETED -> Triple(
            CompletedSlate.copy(alpha = 0.12f),
            CompletedSlate,
            "⚪"
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$emoji ${status.state.badgeLabel} • ${status.state.badgeBn}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = when (status.state) {
                        TrainRunState.LIVE_RUNNING -> "${status.progressPercent}% DONE"
                        TrainRunState.NEXT_UPCOMING -> status.statusDetail
                        TrainRunState.DEPARTED_COMPLETED -> status.shortLocationLabel
                    },
                    fontFamily = MonoCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = accentColor
                )
            }

            Text(
                text = when (status.state) {
                    TrainRunState.LIVE_RUNNING -> "Est. Position: ${status.currentSegmentText}"
                    TrainRunState.NEXT_UPCOMING -> status.currentSegmentText
                    TrainRunState.DEPARTED_COMPLETED -> status.statusDetail
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (status.state == TrainRunState.LIVE_RUNNING) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (status.state == TrainRunState.LIVE_RUNNING) {
                LinearProgressIndicator(
                    progress = { (status.progressPercent / 100f).coerceIn(0.02f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = LiveGreenDot,
                    trackColor = LiveGreenDot.copy(alpha = 0.22f),
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
