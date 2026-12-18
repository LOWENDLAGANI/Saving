package com.minetallest.saving.domain.calculator

import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.GoalStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Pure goal rules from the plan. All functions take "today" so they are easy to test. */
object GoalCalculator {

    fun status(goal: Goal, today: LocalDate): GoalStatus {
        if (goal.isCompleted) return GoalStatus.GOAL_REACHED
        val targetDate = goal.targetDate ?: return GoalStatus.NO_DEADLINE
        val daysLeft = ChronoUnit.DAYS.between(today, targetDate)
        if (daysLeft < 0) return GoalStatus.PAST_DUE
        if (daysLeft <= 14) return GoalStatus.DUE_SOON
        return if (isOnTrack(goal, today)) GoalStatus.ON_TRACK else GoalStatus.A_LITTLE_BEHIND
    }

    fun daysLeft(goal: Goal, today: LocalDate): Long? =
        goal.targetDate?.let { ChronoUnit.DAYS.between(today, it) }

    fun daysOverdue(goal: Goal, today: LocalDate): Long? =
        goal.targetDate?.let {
            if (it.isBefore(today)) ChronoUnit.DAYS.between(it, today) else null
        }

    /** True when saved is at least the expected saved amount minus a small rounding tolerance. */
    fun isOnTrack(goal: Goal, today: LocalDate): Boolean {
        val targetDate = goal.targetDate ?: return false
        val createdOn = goal.createdOn
        val totalDays = ChronoUnit.DAYS.between(createdOn, targetDate)
        if (totalDays <= 0L) return goal.savedMinor >= goal.targetMinor
        val elapsed = ChronoUnit.DAYS.between(createdOn, today).coerceIn(0L, totalDays)
        val expected = goal.targetMinor * elapsed / totalDays
        val tolerance = maxOf(1L, goal.targetMinor / 100L)
        return goal.savedMinor + tolerance >= expected
    }

    /**
     * Suggested amount to save each month. Only for active goals with more than
     * 31 days left before the target date.
     */
    fun monthlyGuideMinor(goal: Goal, today: LocalDate): Long? {
        if (goal.isCompleted) return null
        val targetDate = goal.targetDate ?: return null
        val daysLeft = ChronoUnit.DAYS.between(today, targetDate)
        if (daysLeft <= 31L) return null
        val monthsLeft = kotlin.math.ceil(daysLeft / 30.4375).toLong().coerceAtLeast(1L)
        return ceilDiv(goal.remainingMinor, monthsLeft)
    }

    fun ceilDiv(numerator: Long, denominator: Long): Long =
        if (numerator <= 0L || denominator <= 0L) 0L else (numerator + denominator - 1L) / denominator
}
