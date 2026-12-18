package com.minetallest.saving.domain.calculator

import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.InsightRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class InsightsCalculatorTest {

    private val today = LocalDate.of(2026, 12, 18)

    private fun entry(amount: Long, date: LocalDate, id: String = "$amount-$date") = Contribution(
        id = id,
        goalId = "g1",
        amountMinor = amount,
        date = date,
        note = null,
        createdAt = 0L,
        updatedAt = 0L,
    )

    @Test
    fun threeMonthsEndsWithCurrentMonth() {
        val entries = listOf(
            entry(10_000L, LocalDate.of(2026, 9, 30)), // outside range
            entry(20_000L, LocalDate.of(2026, 10, 1)),
            entry(-5_000L, LocalDate.of(2026, 11, 15)),
            entry(7_000L, LocalDate.of(2026, 12, 18)),
        )
        val summary = InsightsCalculator.compute(entries, InsightRange.THREE, today)
        assertEquals(3, summary.buckets.size)
        assertEquals("2026-10", summary.buckets[0].month.toString())
        assertEquals("2026-12", summary.buckets[2].month.toString())
        assertEquals(20_000L, summary.buckets[0].netMinor)
        assertEquals(-5_000L, summary.buckets[1].netMinor)
        assertEquals(7_000L, summary.buckets[2].netMinor)
        assertEquals(22_000L, summary.netMinor)
        assertEquals(27_000L, summary.addedMinor)
        assertEquals(5_000L, summary.withdrawnMinor)
        assertFalse(summary.isEmpty)
    }

    @Test
    fun rangeSpansYearBoundary() {
        val entries = listOf(entry(1_000L, LocalDate.of(2026, 12, 31)))
        val summary = InsightsCalculator.compute(entries, InsightRange.SIX, today)
        assertEquals("2026-07", summary.buckets.first().month.toString())
        assertEquals(6, summary.buckets.size)
        assertEquals(1_000L, summary.buckets.last().netMinor)
    }

    @Test
    fun emptyRangeIsEmpty() {
        val summary = InsightsCalculator.compute(emptyList(), InsightRange.TWELVE, today)
        assertTrue(summary.isEmpty)
        assertEquals(12, summary.buckets.size)
        assertEquals(0L, summary.netMinor)
    }

    @Test
    fun netThisMonthUsesEntryDate() {
        val entries = listOf(
            entry(5_000L, LocalDate.of(2026, 12, 1)),
            entry(-2_000L, LocalDate.of(2026, 12, 10)),
            entry(9_000L, LocalDate.of(2026, 11, 30)),
        )
        assertEquals(3_000L, InsightsCalculator.netThisMonth(entries, today))
    }
}
