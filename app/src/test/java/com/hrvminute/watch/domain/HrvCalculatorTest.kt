package com.hrvminute.watch.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HrvCalculatorTest {

    private fun metrics(raw: List<Int>): HrvMetrics {
        val outcome = HrvCalculator.calculate(raw)
        assertTrue("expected a valid reading, got $outcome", outcome is HrvOutcome.Success)
        return (outcome as HrvOutcome.Success).metrics
    }

    @Test
    fun `steady pulse has no variability`() {
        val result = metrics(List(45) { 1000 })
        assertEquals(0.0, result.rmssdMs, 1e-9)
        assertEquals(0.0, result.sdnnMs, 1e-9)
        assertEquals(60.0, result.meanBpm, 1e-9)
        assertEquals(45, result.validBeats)
    }

    @Test
    fun `alternating intervals produce known rmssd sdnn and pulse`() {
        val intervals = List(40) { if (it % 2 == 0) 1000 else 1100 }
        val result = metrics(intervals)
        assertEquals(100.0, result.rmssdMs, 1e-6)
        assertEquals(50.6366, result.sdnnMs, 1e-3)
        assertEquals(57.2727, result.meanBpm, 1e-3)
        assertEquals(40, result.validBeats)
    }

    @Test
    fun `intervals outside 300 to 2000 ms are discarded`() {
        val raw = List(40) { 1000 } + listOf(250, 2100, 0, 2001, 299)
        val result = metrics(raw)
        assertEquals(40, result.validBeats)
    }

    @Test
    fun `intervals jumping more than 20 percent are discarded`() {
        val raw = List(40) { 1000 } + listOf(1300, 700, 1001)
        val cleaned = HrvCalculator.clean(raw)
        assertEquals(41, cleaned.size)
        assertEquals(1001, cleaned.last())
    }

    @Test
    fun `a jump of exactly 20 percent is kept`() {
        val intervals = List(20) { 1000 } + List(20) { 1200 }
        assertEquals(40, HrvCalculator.clean(intervals).size)
    }

    @Test
    fun `a single bad beat does not reject its healthy neighbour`() {
        // 1000, 1000, 2000 (missed beat), 1000, 1000
        val raw = listOf(1000, 1000, 2000, 1000, 1000) + List(40) { 1000 }
        val cleaned = HrvCalculator.clean(raw)
        assertEquals(44, cleaned.size)
    }

    @Test
    fun `fewer than 30 clean beats is poor quality`() {
        val outcome = HrvCalculator.calculate(List(29) { 1000 })
        assertTrue(outcome is HrvOutcome.PoorQuality)
        val poor = outcome as HrvOutcome.PoorQuality
        assertEquals(29, poor.validBeats)
        assertEquals(29, poor.receivedBeats)
    }

    @Test
    fun `exactly 30 clean beats is accepted`() {
        assertEquals(30, metrics(List(30) { 1000 }).validBeats)
    }

    @Test
    fun `no beats at all is poor quality`() {
        val outcome = HrvCalculator.calculate(emptyList())
        assertTrue(outcome is HrvOutcome.PoorQuality)
        assertEquals(0, (outcome as HrvOutcome.PoorQuality).validBeats)
    }

    @Test
    fun `cleaning keeps the order of accepted intervals`() {
        val cleaned = HrvCalculator.clean(listOf(900, 2500, 950, 1000, 100))
        assertEquals(listOf(900, 950, 1000), cleaned)
    }
}
