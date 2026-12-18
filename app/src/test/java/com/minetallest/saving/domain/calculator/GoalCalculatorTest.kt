package com.minetallest.saving.domain.calculator

import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.GoalStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoalCalculatorTest {

    private val today = LocalDate.of(2026, 6, 1)

    private fun goal(
        target: Long = 300_000L,
        saved: Long = 0L,
        targetDate: LocalDate? = null,
        createdOn: LocalDate = today,
    ) = Goal(
        id = "g1",
        name = "Trip",
        targetMinor = target,
        targetDate = targetDate,
        note = null,
        iconKey = "savings",
        accentKey = "teal",
        createdOn = createdOn,
        createdAt = 0L,
        updatedAt = 0L,
        savedMinor = saved,
        entryCount = 0,
    )

    @Test
    fun completedTakesFirstPriority() {
        val g = goal(saved = 300_000L, targetDate = today.minusDays(5), createdOn = today.minusDays(60))
        assertEquals(GoalStatus.GOAL_REACHED, GoalCalculator.status(g, today))
        assertEquals(100, g.progressPercent)
        assertEquals(0L, g.remainingMinor)
    }

    @Test
    fun savedAboveTargetShowsExtraAndCapsProgress() {
        val g = goal(saved = 350_000L)
        assertTrue(g.isCompleted)
        assertEquals(50_000L, g.extraMinor)
        assertEquals(100, g.progressPercent)
        assertEquals(1f, g.progressFraction)
    }

    @Test
    fun pastDueGoalIsNotActiveOnTrack() {
        val g = goal(saved = 50_000L, targetDate = today.minusDays(3), createdOn = today.minusDays(30))
        assertEquals(GoalStatus.PAST_DUE, GoalCalculator.status(g, today))
        assertEquals(3L, GoalCalculator.daysOverdue(g, today))
        assertNull(GoalCalculator.monthlyGuideMinor(g, today))
    }

    @Test
    fun dueSoonBoundaries() {
        val dueToday = goal(saved = 10_000L, targetDate = today, createdOn = today.minusDays(10))
        assertEquals(GoalStatus.DUE_SOON, GoalCalculator.status(dueToday, today))
        assertEquals(0L, GoalCalculator.daysLeft(dueToday, today))

        val in14 = goal(saved = 10_000L, targetDate = today.plusDays(14), createdOn = today.minusDays(10))
        assertEquals(GoalStatus.DUE_SOON, GoalCalculator.status(in14, today))
    }

    @Test
    fun dueIn15DaysUsesOnTrackRules() {
        val onTrack = goal(
            target = 300_000L,
            saved = 120_000L,
            targetDate = today.plusDays(15),
            createdOn = today.minusDays(10),
        )
        assertEquals(GoalStatus.ON_TRACK, GoalCalculator.status(onTrack, today))

        val behind = goal(
            target = 300_000L,
            saved = 1_000L,
            targetDate = today.plusDays(15),
            createdOn = today.minusDays(10),
        )
        assertEquals(GoalStatus.A_LITTLE_BEHIND, GoalCalculator.status(behind, today))
    }

    @Test
    fun noDeadlineHasNoOnTrackState() {
        val g = goal(saved = 10_000L)
        assertEquals(GoalStatus.NO_DEADLINE, GoalCalculator.status(g, today))
        assertFalse(GoalCalculator.isOnTrack(g, today))
        assertNull(GoalCalculator.monthlyGuideMinor(g, today))
    }

    @Test
    fun goalCreatedTodayIsOnTrack() {
        val g = goal(saved = 0L, targetDate = today.plusDays(100), createdOn = today)
        assertTrue(GoalCalculator.isOnTrack(g, today))
        assertEquals(GoalStatus.ON_TRACK, GoalCalculator.status(g, today))
    }

    @Test
    fun toleranceKeepsSmallRoundingGapOnTrack() {
        // 30 days created, 30 days total, 1/3 elapsed with a very small tolerance.
        val g = goal(
            target = 100L,
            saved = 0L,
            targetDate = today.plusDays(20),
            createdOn = today.minusDays(10),
        )
        val expected = 100L * 10L / 30L // 33
        val tolerance = 1L
        // saved needs at least expected - tolerance
        assertTrue(GoalCalculator.isOnTrack(g.copy(savedMinor = expected - tolerance), today))
        assertFalse(GoalCalculator.isOnTrack(g.copy(savedMinor = expected - tolerance - 1), today))
    }

    @Test
    fun monthlyGuideUsesCeilingMonthsAndRoundsUp() {
        val g = goal(saved = 0L, target = 300_000L, targetDate = today.plusDays(32), createdOn = today)
        // ceil(32 / 30.4375) = 2 months, 3000.00 / 2 = 1500.00
        assertEquals(150_000L, GoalCalculator.monthlyGuideMinor(g, today))

        val thirtyOneDays = goal(saved = 0L, target = 300_000L, targetDate = today.plusDays(31), createdOn = today)
        assertNull(GoalCalculator.monthlyGuideMinor(thirtyOneDays, today))

        val odd = goal(saved = 1L, target = 1_001L, targetDate = today.plusDays(62), createdOn = today)
        // ceil(62 / 30.4375) = 3 months, remaining 1000 / 3 = 333.33 -> 334 minor units
        assertEquals(334L, GoalCalculator.monthlyGuideMinor(odd, today))
    }

    @Test
    fun progressPercentFloors() {
        val g = goal(target = 3_000L, saved = 1_199L)
        assertEquals(39, g.progressPercent)
        val second = goal(target = 3_000L, saved = 1_200L)
        assertEquals(40, second.progressPercent)
    }
}
