package com.hrvminute.watch.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val timeOfDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM HH:mm")

/** Whole milliseconds, the way the result screens show it. */
fun formatMs(value: Double): String = value.roundToInt().toString()

fun formatBpm(value: Double): String = value.roundToInt().toString()

/** "Today 09:12", "Yesterday 09:12" or "12 Mar 09:12". */
fun formatTakenAt(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val zone = ZoneId.systemDefault()
    val taken = Instant.ofEpochMilli(epochMs).atZone(zone)
    val today: LocalDate = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
    val takenDay = taken.toLocalDate()
    val time = taken.format(timeOfDayFormatter)
    return when (takenDay) {
        today -> "Today $time"
        today.minusDays(1) -> "Yesterday $time"
        else -> taken.format(dayFormatter)
    }
}
