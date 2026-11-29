package com.hrvminute.watch.domain

import kotlin.math.abs
import kotlin.math.sqrt

/** Metrics derived from one clean run of inter-beat intervals. */
data class HrvMetrics(
    val rmssdMs: Double,
    val sdnnMs: Double,
    val meanBpm: Double,
    val validBeats: Int,
)

/** Result of trying to turn raw sensor intervals into a reading. */
sealed interface HrvOutcome {
    data class Success(val metrics: HrvMetrics) : HrvOutcome

    /** Not enough usable beats, so no number is shown. */
    data class PoorQuality(val validBeats: Int, val receivedBeats: Int) : HrvOutcome
}

/**
 * Pure HRV maths, deliberately free of Android and Samsung types so it can be unit tested.
 *
 * Cleaning rules (applied in this order):
 *  1. Drop intervals outside 300..2000 ms (physiologically implausible for a resting human).
 *  2. Drop intervals that differ by more than 20% from the previous *kept* interval, which
 *     removes missed and extra beats. Comparing against the previous kept value rather than the
 *     previous raw value stops a single bad beat from cascading into its healthy neighbours.
 *
 * At least [MIN_VALID_BEATS] intervals must survive, otherwise the reading is reported as poor
 * quality instead of showing a misleading number.
 *
 * RMSSD uses successive differences of the cleaned intervals. SDNN is the sample standard
 * deviation (n-1) of the cleaned intervals. Mean pulse is the average of the instantaneous rate
 * of each cleaned interval.
 */
object HrvCalculator {

    const val MIN_VALID_BEATS = 30
    const val MIN_INTERVAL_MS = 300
    const val MAX_INTERVAL_MS = 2000
    const val MAX_DEVIATION_RATIO = 0.20

    fun clean(rawIntervals: List<Int>): List<Int> {
        val cleaned = ArrayList<Int>(rawIntervals.size)
        for (interval in rawIntervals) {
            if (interval < MIN_INTERVAL_MS || interval > MAX_INTERVAL_MS) continue
            val previous = cleaned.lastOrNull()
            if (previous != null) {
                val deviation = abs(interval - previous).toDouble() / previous
                if (deviation > MAX_DEVIATION_RATIO) continue
            }
            cleaned.add(interval)
        }
        return cleaned
    }

    fun calculate(rawIntervals: List<Int>): HrvOutcome {
        val intervals = clean(rawIntervals)
        if (intervals.size < MIN_VALID_BEATS) {
            return HrvOutcome.PoorQuality(validBeats = intervals.size, receivedBeats = rawIntervals.size)
        }

        var squaredDifferences = 0.0
        for (index in 1 until intervals.size) {
            val difference = (intervals[index] - intervals[index - 1]).toDouble()
            squaredDifferences += difference * difference
        }
        val rmssd = sqrt(squaredDifferences / (intervals.size - 1))

        val meanInterval = intervals.average()
        var squaredDeviations = 0.0
        for (interval in intervals) {
            val deviation = interval - meanInterval
            squaredDeviations += deviation * deviation
        }
        val sdnn = sqrt(squaredDeviations / (intervals.size - 1))

        var bpmSum = 0.0
        for (interval in intervals) {
            bpmSum += 60_000.0 / interval
        }

        return HrvOutcome.Success(
            HrvMetrics(
                rmssdMs = rmssd,
                sdnnMs = sdnn,
                meanBpm = bpmSum / intervals.size,
                validBeats = intervals.size,
            ),
        )
    }
}
