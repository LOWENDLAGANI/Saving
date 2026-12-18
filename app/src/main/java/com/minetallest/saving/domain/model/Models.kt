package com.minetallest.saving.domain.model

import java.time.YearMonth

/** One target or entry may not exceed this many major currency units. */
const val MAX_AMOUNT_MAJOR = 1_000_000_000L

data class Goal(
    val id: String,
    val name: String,
    val targetMinor: Long,
    val targetDate: java.time.LocalDate?,
    val note: String?,
    val iconKey: String,
    val accentKey: String,
    val createdOn: java.time.LocalDate,
    val createdAt: Long,
    val updatedAt: Long,
    val savedMinor: Long,
    val entryCount: Int,
) {
    val isCompleted: Boolean get() = savedMinor >= targetMinor
    val remainingMinor: Long get() = (targetMinor - savedMinor).coerceAtLeast(0L)
    val extraMinor: Long get() = (savedMinor - targetMinor).coerceAtLeast(0L)
    val progressFraction: Float
        get() = if (targetMinor <= 0L) 0f
        else (savedMinor.toDouble() / targetMinor.toDouble()).coerceIn(0.0, 1.0).toFloat()
    val progressPercent: Int
        get() = if (targetMinor <= 0L) 0
        else ((savedMinor * 100L) / targetMinor).coerceIn(0L, 100L).toInt()
}

data class Contribution(
    val id: String,
    val goalId: String,
    /** Signed minor units. Positive means money added, negative means withdrawn. */
    val amountMinor: Long,
    val date: java.time.LocalDate,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

data class ActivityItem(
    val contribution: Contribution,
    val goalName: String,
    val iconKey: String,
    val accentKey: String,
)

data class Settings(
    val onboardingComplete: Boolean = false,
    val currencyCode: String = "USD",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val remindersEnabled: Boolean = false,
    /** ISO day of week. Monday is 1 and Sunday is 7. */
    val reminderDayOfWeek: Int = 7,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val appLockEnabled: Boolean = false,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class GoalStatus { GOAL_REACHED, PAST_DUE, DUE_SOON, NO_DEADLINE, ON_TRACK, A_LITTLE_BEHIND }

enum class GoalsFilter { ACTIVE, COMPLETED }

enum class ActivityFilter { ALL, ADDED, WITHDRAWN }

enum class EntryType { ADD, WITHDRAW }

enum class InsightRange(val months: Int) { THREE(3), SIX(6), TWELVE(12) }

data class MonthBucket(
    val month: YearMonth,
    val netMinor: Long,
    val addedMinor: Long,
    val withdrawnMinor: Long,
)

sealed interface CreateGoalResult {
    data class Success(
        val goalId: String,
        val goalReached: Boolean,
        val savedMinor: Long,
    ) : CreateGoalResult

    data object Invalid : CreateGoalResult
}

enum class EntryError {
    GOAL_NOT_FOUND,
    ENTRY_NOT_FOUND,
    INVALID_AMOUNT,
    AMOUNT_TOO_LARGE,
    FUTURE_DATE,
    WITHDRAW_EXCEEDS_SAVED,
}

sealed interface EntryWriteResult {
    data class Success(
        val entryId: String,
        val goalId: String,
        val goalName: String,
        val savedMinor: Long,
        val signedMinor: Long,
        val goalReached: Boolean,
    ) : EntryWriteResult

    data class Failure(
        val error: EntryError,
        val maxMinor: Long? = null,
    ) : EntryWriteResult
}

data class UndoResult(
    val undone: Boolean,
    val goalId: String? = null,
    val goalName: String? = null,
    val savedMinor: Long = 0L,
    val goalReached: Boolean = false,
)
