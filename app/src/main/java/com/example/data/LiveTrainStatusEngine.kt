package com.example.data

import java.util.Calendar

enum class TrainRunState(
    val sortPriority: Int,
    val badgeLabel: String,
    val badgeBn: String
) {
    LIVE_RUNNING(0, "LIVE RUNNING", "চলছে"),
    NEXT_UPCOMING(1, "NEXT / UPCOMING", "শীঘ্রই ছাড়বে"),
    DEPARTED_COMPLETED(2, "DEPARTED / COMPLETED", "যাত্রা শেষ")
}

enum class TrainLiveFilter(val label: String) {
    ALL("All"),
    LIVE_ONLY("Live Running Only"),
    UPCOMING_NEXT("Upcoming Next")
}

data class LiveTrainStatus(
    val state: TrainRunState,
    val progressPercent: Int,
    val currentSegmentText: String,
    val shortLocationLabel: String,
    val countdownMinutes: Int?,
    val statusDetail: String,
    val sortKeyMinutes: Int
)

data class LiveHighlightTrain(
    val id: String,
    val number: String,
    val nameEn: String,
    val nameBn: String,
    val isExpress: Boolean,
    val status: LiveTrainStatus,
    val localTrain: LocalTrain? = null,
    val expressTrain: ExpressTrain? = null
)

data class LiveTrainBoardSnapshot(
    val updatedTimeLabel: String = "",
    val localStatuses: Map<String, LiveTrainStatus> = emptyMap(),
    val expressStatuses: Map<String, LiveTrainStatus> = emptyMap(),
    val liveNowHighlights: List<LiveHighlightTrain> = emptyList(),
    val liveLocalCount: Int = 0,
    val liveExpressCount: Int = 0
)

/**
 * Real-Time Live Running Train Priority & Auto-Sorting Engine.
 * Calculates live running state, estimated current station/segment, progress %,
 * and upcoming departure countdown using the device's live clock (HH:MM) and day of week.
 */
object LiveTrainStatusEngine {

    private val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun computeSnapshot(
        calendar: Calendar = Calendar.getInstance(),
        localTrains: List<LocalTrain> = RailDataRepository.localTrains,
        expressTrains: List<ExpressTrain> = RailDataRepository.expressTrains
    ): LiveTrainBoardSnapshot {
        val nowHour = calendar.get(Calendar.HOUR_OF_DAY)
        val nowMinute = calendar.get(Calendar.MINUTE)
        val nowTotalMin = nowHour * 60 + nowMinute
        val todayIdx = calendarDayToMonZeroIndex(calendar.get(Calendar.DAY_OF_WEEK))
        val yesterdayIdx = (todayIdx + 6) % 7

        val localMap = LinkedHashMap<String, LiveTrainStatus>(localTrains.size)
        val expressMap = LinkedHashMap<String, LiveTrainStatus>(expressTrains.size)
        val activeHighlights = mutableListOf<LiveHighlightTrain>()
        val upcomingFallback = mutableListOf<LiveHighlightTrain>()

        var liveLocal = 0
        var liveExpress = 0

        for (train in localTrains) {
            val status = evaluateLocalTrain(train, nowTotalMin, todayIdx, yesterdayIdx)
            localMap[train.id] = status
            val highlight = LiveHighlightTrain(
                id = train.id,
                number = train.number,
                nameEn = train.nameEn,
                nameBn = train.nameBn,
                isExpress = false,
                status = status,
                localTrain = train
            )
            if (status.state == TrainRunState.LIVE_RUNNING) {
                liveLocal++
                activeHighlights.add(highlight)
            } else if (status.state == TrainRunState.NEXT_UPCOMING) {
                upcomingFallback.add(highlight)
            }
        }

        for (train in expressTrains) {
            val status = evaluateExpressTrain(train, nowTotalMin, todayIdx, yesterdayIdx)
            expressMap[train.id] = status
            val highlight = LiveHighlightTrain(
                id = train.id,
                number = train.number,
                nameEn = train.nameEn,
                nameBn = train.nameBn,
                isExpress = true,
                status = status,
                expressTrain = train
            )
            if (status.state == TrainRunState.LIVE_RUNNING) {
                liveExpress++
                activeHighlights.add(highlight)
            } else if (status.state == TrainRunState.NEXT_UPCOMING) {
                upcomingFallback.add(highlight)
            }
        }

        val sortedActive = activeHighlights.sortedWith(
            compareBy<LiveHighlightTrain> { it.status.progressPercent }
                .thenBy { it.number }
        )
        val highlights = if (sortedActive.isNotEmpty()) {
            sortedActive
        } else {
            upcomingFallback.sortedBy { it.status.sortKeyMinutes }.take(6)
        }

        val hh = nowHour.toString().padStart(2, '0')
        val mm = nowMinute.toString().padStart(2, '0')

        return LiveTrainBoardSnapshot(
            updatedTimeLabel = "$hh:$mm",
            localStatuses = localMap,
            expressStatuses = expressMap,
            liveNowHighlights = highlights,
            liveLocalCount = liveLocal,
            liveExpressCount = liveExpress
        )
    }

    fun evaluateLocalTrain(
        train: LocalTrain,
        nowTotalMin: Int,
        todayIdx: Int,
        yesterdayIdx: Int
    ): LiveTrainStatus {
        val runsMonSatOnly = train.frequency.contains("Mon", ignoreCase = true) &&
            train.frequency.contains("Sat", ignoreCase = true)
        val runsToday = if (runsMonSatOnly) todayIdx != 6 else true
        val runsYesterday = if (runsMonSatOnly) yesterdayIdx != 6 else true

        return evaluateJourney(
            departureTime = train.departureTime,
            arrivalTime = train.arrivalTime,
            stops = train.stops,
            runsToday = runsToday,
            runsYesterday = runsYesterday,
            nowTotalMin = nowTotalMin,
            todayIdx = todayIdx
        )
    }

    fun evaluateExpressTrain(
        train: ExpressTrain,
        nowTotalMin: Int,
        todayIdx: Int,
        yesterdayIdx: Int
    ): LiveTrainStatus {
        val runsToday = train.runningDays.getOrElse(todayIdx) { true }
        val runsYesterday = train.runningDays.getOrElse(yesterdayIdx) { true }

        return evaluateJourney(
            departureTime = train.departureTime,
            arrivalTime = train.arrivalTime,
            stops = train.stops,
            runsToday = runsToday,
            runsYesterday = runsYesterday,
            nowTotalMin = nowTotalMin,
            todayIdx = todayIdx
        )
    }

    private fun evaluateJourney(
        departureTime: String,
        arrivalTime: String,
        stops: List<RouteStop>,
        runsToday: Boolean,
        runsYesterday: Boolean,
        nowTotalMin: Int,
        todayIdx: Int
    ): LiveTrainStatus {
        val depMin = parseHHMM(departureTime)
        val stopOffsets = computeStopOffsets(stops, departureTime, arrivalTime)
        val totalDuration = stopOffsets.lastOrNull()?.coerceAtLeast(1) ?: 60

        // 1. Check if yesterday's overnight run is still LIVE right now
        if (runsYesterday && depMin + totalDuration > 1440) {
            val elapsedFromYesterday = (nowTotalMin + 1440) - depMin
            if (elapsedFromYesterday in 0 until totalDuration) {
                return buildLiveRunningStatus(
                    elapsedMin = elapsedFromYesterday,
                    totalDuration = totalDuration,
                    stops = stops,
                    stopOffsets = stopOffsets
                )
            }
        }

        // 2. Check today's scheduled run
        if (runsToday) {
            val elapsedToday = nowTotalMin - depMin
            if (elapsedToday in 0 until totalDuration) {
                return buildLiveRunningStatus(
                    elapsedMin = elapsedToday,
                    totalDuration = totalDuration,
                    stops = stops,
                    stopOffsets = stopOffsets
                )
            }
            if (nowTotalMin < depMin) {
                val waitMins = depMin - nowTotalMin
                val countdownLabel = formatCountdown(waitMins)
                val originName = stops.firstOrNull()?.nameEn ?: "Origin"
                return LiveTrainStatus(
                    state = TrainRunState.NEXT_UPCOMING,
                    progressPercent = 0,
                    currentSegmentText = "Departs $originName at $departureTime",
                    shortLocationLabel = countdownLabel,
                    countdownMinutes = waitMins,
                    statusDetail = countdownLabel,
                    sortKeyMinutes = waitMins
                )
            }
            val destName = stops.lastOrNull()?.nameEn ?: "Destination"
            return LiveTrainStatus(
                state = TrainRunState.DEPARTED_COMPLETED,
                progressPercent = 100,
                currentSegmentText = "Arrived $destName at $arrivalTime",
                shortLocationLabel = "Completed $arrivalTime",
                countdownMinutes = null,
                statusDetail = "Journey ended at $arrivalTime",
                sortKeyMinutes = depMin
            )
        }

        // 3. Train does not operate today
        val todayName = dayNames.getOrElse(todayIdx) { "Today" }
        return LiveTrainStatus(
            state = TrainRunState.DEPARTED_COMPLETED,
            progressPercent = 0,
            currentSegmentText = "Not scheduled on $todayName",
            shortLocationLabel = "Off-day ($todayName)",
            countdownMinutes = null,
            statusDetail = "Does not run on $todayName",
            sortKeyMinutes = 1500 + depMin
        )
    }

    private fun buildLiveRunningStatus(
        elapsedMin: Int,
        totalDuration: Int,
        stops: List<RouteStop>,
        stopOffsets: List<Int>
    ): LiveTrainStatus {
        val progress = ((elapsedMin * 100) / totalDuration).coerceIn(1, 99)
        val remaining = (totalDuration - elapsedMin).coerceAtLeast(1)

        if (stops.size < 2 || stopOffsets.size != stops.size) {
            return LiveTrainStatus(
                state = TrainRunState.LIVE_RUNNING,
                progressPercent = progress,
                currentSegmentText = "En route • $progress% complete",
                shortLocationLabel = "En route ($progress%)",
                countdownMinutes = null,
                statusDetail = "Running • ${formatRemaining(remaining)} left",
                sortKeyMinutes = remaining
            )
        }

        var prevIdx = 0
        for (i in stopOffsets.indices) {
            if (stopOffsets[i] <= elapsedMin) {
                prevIdx = i
            } else {
                break
            }
        }
        val nextIdx = (prevIdx + 1).coerceAtMost(stops.lastIndex)
        val prevStop = stops[prevIdx]
        val nextStop = stops[nextIdx]
        val minsSincePrev = elapsedMin - stopOffsets[prevIdx]
        val minsToNext = (stopOffsets[nextIdx] - elapsedMin).coerceAtLeast(0)

        val segmentText = when {
            minsSincePrev <= 2 -> "At ${prevStop.nameEn} (${prevStop.code}) → Next: ${nextStop.nameEn}"
            minsToNext <= 3 -> "Approaching ${nextStop.nameEn} (${nextStop.code}) in ${minsToNext}m"
            else -> "Between ${prevStop.nameEn} → ${nextStop.nameEn}"
        }

        val shortLoc = when {
            minsSincePrev <= 2 -> "At ${prevStop.nameEn}"
            minsToNext <= 3 -> "Near ${nextStop.nameEn}"
            else -> "${prevStop.code} → ${nextStop.code}"
        }

        return LiveTrainStatus(
            state = TrainRunState.LIVE_RUNNING,
            progressPercent = progress,
            currentSegmentText = segmentText,
            shortLocationLabel = shortLoc,
            countdownMinutes = null,
            statusDetail = "$segmentText • $progress% (${formatRemaining(remaining)} left)",
            sortKeyMinutes = remaining
        )
    }

    private fun computeStopOffsets(
        stops: List<RouteStop>,
        departureTime: String,
        arrivalTime: String
    ): List<Int> {
        if (stops.isEmpty()) {
            val dep = parseHHMM(departureTime)
            val arr = parseHHMM(arrivalTime)
            val dur = if (arr >= dep) (arr - dep).coerceAtLeast(15) else (arr + 1440 - dep)
            return listOf(0, dur)
        }
        val offsets = ArrayList<Int>(stops.size)
        var cumulative = 0
        var prevClockMin = parseHHMM(stops.first().scheduledTime)
        offsets.add(0)

        for (i in 1 until stops.size) {
            val currClockMin = parseHHMM(stops[i].scheduledTime)
            var delta = currClockMin - prevClockMin
            if (delta < 0) delta += 1440
            cumulative += delta.coerceAtLeast(1)
            offsets.add(cumulative)
            prevClockMin = currClockMin
        }
        return offsets
    }

    private fun parseHHMM(time: String): Int {
        val parts = time.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return h * 60 + m
    }

    private fun calendarDayToMonZeroIndex(calendarDayOfWeek: Int): Int = when (calendarDayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    private fun formatCountdown(waitMins: Int): String = when {
        waitMins <= 1 -> "Starts in 1 min"
        waitMins < 60 -> "Starts in $waitMins mins"
        else -> {
            val h = waitMins / 60
            val m = waitMins % 60
            if (m == 0) "Starts in ${h}h" else "Starts in ${h}h ${m}m"
        }
    }

    private fun formatRemaining(mins: Int): String = when {
        mins < 60 -> "${mins}m"
        else -> {
            val h = mins / 60
            val m = mins % 60
            if (m == 0) "${h}h" else "${h}h ${m}m"
        }
    }

    fun sortLocalTrainsByLivePriority(
        trains: List<LocalTrain>,
        statuses: Map<String, LiveTrainStatus>
    ): List<LocalTrain> {
        return trains.sortedWith(
            compareBy<LocalTrain> { statuses[it.id]?.state?.sortPriority ?: 2 }
                .thenBy { statuses[it.id]?.sortKeyMinutes ?: Int.MAX_VALUE }
                .thenBy { it.departureTime }
        )
    }

    fun sortExpressTrainsByLivePriority(
        trains: List<ExpressTrain>,
        statuses: Map<String, LiveTrainStatus>,
        preferredStateId: String
    ): List<ExpressTrain> {
        return trains.sortedWith(
            compareBy<ExpressTrain> { statuses[it.id]?.state?.sortPriority ?: 2 }
                .thenBy { statuses[it.id]?.sortKeyMinutes ?: Int.MAX_VALUE }
                .thenByDescending { it.stateTags.contains(preferredStateId) }
                .thenBy { it.departureTime }
        )
    }
}
