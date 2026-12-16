package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class ClockTab {
    CLOCK,
    STOPWATCH,
    TIMER
}

data class WorldCitySpec(
    val zoneId: String,
    val cityName: String,
    val region: String
)

data class WorldCityDisplay(
    val spec: WorldCitySpec,
    val formattedTime: String,
    val amPm: String?,
    val relativeOffsetLabel: String,
    val isDaytime: Boolean
)

data class StopwatchLap(
    val lapNumber: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class StopwatchUiState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList(),
    val fastestLapNumber: Int? = null,
    val slowestLapNumber: Int? = null
)

data class TimerUiState(
    val inputHours: Int = 0,
    val inputMinutes: Int = 5,
    val inputSeconds: Int = 0,
    val totalDurationMillis: Long = 5 * 60_000L,
    val remainingMillis: Long = 5 * 60_000L,
    val isRunning: Boolean = false,
    val isStarted: Boolean = false,
    val isCompleted: Boolean = false,
    val endsAtLabel: String? = null
)

val WORLD_CITY_CATALOG: List<WorldCitySpec> = listOf(
    WorldCitySpec("America/New_York", "New York", "United States"),
    WorldCitySpec("America/Los_Angeles", "Los Angeles", "United States"),
    WorldCitySpec("America/Chicago", "Chicago", "United States"),
    WorldCitySpec("America/Toronto", "Toronto", "Canada"),
    WorldCitySpec("America/Sao_Paulo", "São Paulo", "Brazil"),
    WorldCitySpec("America/Mexico_City", "Mexico City", "Mexico"),
    WorldCitySpec("Europe/London", "London", "United Kingdom"),
    WorldCitySpec("Europe/Paris", "Paris", "France"),
    WorldCitySpec("Europe/Zurich", "Zurich", "Switzerland"),
    WorldCitySpec("Europe/Berlin", "Berlin", "Germany"),
    WorldCitySpec("Europe/Madrid", "Madrid", "Spain"),
    WorldCitySpec("Europe/Rome", "Rome", "Italy"),
    WorldCitySpec("Europe/Istanbul", "Istanbul", "Türkiye"),
    WorldCitySpec("Africa/Cairo", "Cairo", "Egypt"),
    WorldCitySpec("Africa/Johannesburg", "Johannesburg", "South Africa"),
    WorldCitySpec("Asia/Dubai", "Dubai", "UAE"),
    WorldCitySpec("Asia/Kolkata", "Mumbai", "India"),
    WorldCitySpec("Asia/Bangkok", "Bangkok", "Thailand"),
    WorldCitySpec("Asia/Singapore", "Singapore", "Singapore"),
    WorldCitySpec("Asia/Hong_Kong", "Hong Kong", "China"),
    WorldCitySpec("Asia/Shanghai", "Shanghai", "China"),
    WorldCitySpec("Asia/Seoul", "Seoul", "South Korea"),
    WorldCitySpec("Asia/Tokyo", "Tokyo", "Japan"),
    WorldCitySpec("Australia/Sydney", "Sydney", "Australia"),
    WorldCitySpec("Pacific/Auckland", "Auckland", "New Zealand")
)

object ClockFormatter {
    fun formatStopwatch(millis: Long): String {
        val safeMillis = millis.coerceAtLeast(0L)
        val totalSeconds = safeMillis / 1000L
        val centiseconds = (safeMillis % 1000L) / 10L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, centiseconds)
        } else {
            String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centiseconds)
        }
    }

    fun formatCountdown(millis: Long): String {
        val ceilSeconds = ((millis.coerceAtLeast(0L) + 999L) / 1000L)
        val hours = ceilSeconds / 3600L
        val minutes = (ceilSeconds % 3600L) / 60L
        val seconds = ceilSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatDigitalClock(
        nowMillis: Long,
        is24Hour: Boolean,
        zone: TimeZone = TimeZone.getDefault()
    ): Triple<String, String, String?> {
        val patternMain = if (is24Hour) "HH:mm" else "h:mm"
        val mainFmt = SimpleDateFormat(patternMain, Locale.getDefault()).apply { timeZone = zone }
        val secFmt = SimpleDateFormat("ss", Locale.US).apply { timeZone = zone }
        val date = Date(nowMillis)
        val amPm = if (is24Hour) {
            null
        } else {
            SimpleDateFormat("a", Locale.getDefault()).apply { timeZone = zone }.format(date)
        }
        return Triple(mainFmt.format(date), secFmt.format(date), amPm)
    }

    fun formatDateHeader(nowMillis: Long, zone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).apply { timeZone = zone }
        return fmt.format(Date(nowMillis))
    }

    fun formatEndsAt(targetEpochMillis: Long, is24Hour: Boolean): String {
        val pattern = if (is24Hour) "HH:mm" else "h:mm a"
        val fmt = SimpleDateFormat(pattern, Locale.getDefault())
        return fmt.format(Date(targetEpochMillis))
    }

    fun buildWorldCityDisplay(
        spec: WorldCitySpec,
        nowMillis: Long,
        is24Hour: Boolean
    ): WorldCityDisplay {
        val targetZone = TimeZone.getTimeZone(spec.zoneId)
        val localZone = TimeZone.getDefault()

        val (mainTime, _, amPm) = formatDigitalClock(nowMillis, is24Hour, targetZone)

        val targetCal = Calendar.getInstance(targetZone).apply { timeInMillis = nowMillis }
        val localCal = Calendar.getInstance(localZone).apply { timeInMillis = nowMillis }

        val targetHour = targetCal.get(Calendar.HOUR_OF_DAY)
        val isDaytime = targetHour in 6..18

        val targetDay = targetCal.get(Calendar.YEAR) * 1000 + targetCal.get(Calendar.DAY_OF_YEAR)
        val localDay = localCal.get(Calendar.YEAR) * 1000 + localCal.get(Calendar.DAY_OF_YEAR)
        val dayLabel = when {
            targetDay > localDay -> "Tomorrow"
            targetDay < localDay -> "Yesterday"
            else -> "Today"
        }

        val offsetDiffMillis = targetZone.getOffset(nowMillis) - localZone.getOffset(nowMillis)
        val totalDiffMinutes = offsetDiffMillis / 60_000
        val diffHours = totalDiffMinutes / 60
        val diffRemMinutes = abs(totalDiffMinutes % 60)

        val offsetText = when {
            totalDiffMinutes == 0 -> "Same time"
            diffRemMinutes == 0 -> {
                val sign = if (diffHours > 0) "+" else ""
                "${sign}${diffHours}h"
            }
            else -> {
                val sign = if (totalDiffMinutes > 0) "+" else "-"
                val absHours = abs(diffHours)
                "${sign}${absHours}h ${diffRemMinutes}m"
            }
        }

        return WorldCityDisplay(
            spec = spec,
            formattedTime = mainTime,
            amPm = amPm,
            relativeOffsetLabel = "$dayLabel · $offsetText",
            isDaytime = isDaytime
        )
    }
}
