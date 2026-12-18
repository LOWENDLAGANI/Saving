package com.minetallest.saving.data.repository

import androidx.room.withTransaction
import com.minetallest.saving.data.local.ContributionEntity
import com.minetallest.saving.data.local.GoalEntity
import com.minetallest.saving.data.local.SavingDatabase
import com.minetallest.saving.data.local.toDomain
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.model.ActivityItem
import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.CreateGoalResult
import com.minetallest.saving.domain.model.EntryError
import com.minetallest.saving.domain.model.EntryType
import com.minetallest.saving.domain.model.EntryWriteResult
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.UndoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

interface SavingsRepository {
    fun observeGoals(): Flow<List<Goal>>
    fun observeGoal(id: String): Flow<Goal?>
    fun observeEntries(goalId: String): Flow<List<Contribution>>
    fun observeActivity(): Flow<List<ActivityItem>>
    val goalsCount: Flow<Int>

    suspend fun getGoal(id: String): Goal?
    suspend fun getEntry(id: String): Contribution?
    suspend fun hasActiveGoal(): Boolean

    suspend fun createGoal(
        name: String,
        targetMinor: Long,
        startingMinor: Long,
        startingNote: String,
        targetDate: LocalDate?,
        note: String?,
        iconKey: String,
        accentKey: String,
        maxMinor: Long,
    ): CreateGoalResult

    suspend fun updateGoal(
        id: String,
        name: String,
        targetMinor: Long,
        targetDate: LocalDate?,
        note: String?,
        iconKey: String,
        accentKey: String,
        maxMinor: Long,
    ): Boolean

    suspend fun deleteGoal(id: String)

    suspend fun addEntry(
        goalId: String,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult

    suspend fun withdrawEntry(
        goalId: String,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult

    suspend fun editEntry(
        entryId: String,
        type: EntryType,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult

    suspend fun deleteEntry(entryId: String)

    suspend fun undoEntry(entryId: String): UndoResult

    suspend fun deleteAll()
}

class RoomSavingsRepository(
    private val database: SavingDatabase,
    private val clock: AppClock,
) : SavingsRepository {

    private val goalDao = database.goalDao()
    private val contributionDao = database.contributionDao()

    override fun observeGoals(): Flow<List<Goal>> =
        combine(goalDao.observeAll(), contributionDao.observeTotals()) { goals, totals ->
            val totalsById = totals.associateBy { it.goalId }
            goals.map { goal ->
                val total = totalsById[goal.id]
                goal.toDomain(savedMinor = total?.savedMinor ?: 0L, entryCount = total?.entryCount ?: 0)
            }
        }

    override fun observeGoal(id: String): Flow<Goal?> =
        combine(goalDao.observeById(id), contributionDao.observeByGoal(id)) { goal, entries ->
            goal?.toDomain(savedMinor = entries.sumOf { it.amountMinor }, entryCount = entries.size)
        }

    override fun observeEntries(goalId: String): Flow<List<Contribution>> =
        contributionDao.observeByGoal(goalId).map { entries -> entries.map { it.toDomain() } }

    override fun observeActivity(): Flow<List<ActivityItem>> =
        combine(goalDao.observeAll(), contributionDao.observeAll()) { goals, entries ->
            val goalsById = goals.associateBy { it.id }
            entries.mapNotNull { entry ->
                val goal = goalsById[entry.goalId] ?: return@mapNotNull null
                ActivityItem(
                    contribution = entry.toDomain(),
                    goalName = goal.name,
                    iconKey = goal.iconKey,
                    accentKey = goal.accentKey,
                )
            }
        }

    override val goalsCount: Flow<Int> = goalDao.observeCount()

    override suspend fun getGoal(id: String): Goal? {
        val goal = goalDao.getById(id) ?: return null
        val saved = contributionDao.savedForGoal(id)
        val count = contributionDao.countForGoal(id)
        return goal.toDomain(savedMinor = saved, entryCount = count)
    }

    override suspend fun getEntry(id: String): Contribution? = contributionDao.getById(id)?.toDomain()

    override suspend fun hasActiveGoal(): Boolean = observeGoals().first().any { !it.isCompleted }

    override suspend fun createGoal(
        name: String,
        targetMinor: Long,
        startingMinor: Long,
        startingNote: String,
        targetDate: LocalDate?,
        note: String?,
        iconKey: String,
        accentKey: String,
        maxMinor: Long,
    ): CreateGoalResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 60) return CreateGoalResult.Invalid
        if (targetMinor <= 0L || targetMinor > maxMinor) return CreateGoalResult.Invalid
        if (startingMinor < 0L || startingMinor > targetMinor || startingMinor > maxMinor) return CreateGoalResult.Invalid

        return database.withTransaction {
            val now = clock.nowMillis()
            val today = clock.today()
            val goalId = UUID.randomUUID().toString()
            goalDao.insert(
                GoalEntity(
                    id = goalId,
                    name = trimmedName,
                    targetAmountMinor = targetMinor,
                    targetDateEpochDay = targetDate?.toEpochDay(),
                    note = note?.trim()?.takeIf { it.isNotEmpty() },
                    iconKey = iconKey,
                    accentKey = accentKey,
                    createdOnEpochDay = today.toEpochDay(),
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            if (startingMinor > 0L) {
                contributionDao.insert(
                    ContributionEntity(
                        id = UUID.randomUUID().toString(),
                        goalId = goalId,
                        amountMinor = startingMinor,
                        occurredOnEpochDay = today.toEpochDay(),
                        note = startingNote,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }
            CreateGoalResult.Success(
                goalId = goalId,
                goalReached = startingMinor > 0L && startingMinor >= targetMinor,
                savedMinor = startingMinor,
            )
        }
    }

    override suspend fun updateGoal(
        id: String,
        name: String,
        targetMinor: Long,
        targetDate: LocalDate?,
        note: String?,
        iconKey: String,
        accentKey: String,
        maxMinor: Long,
    ): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 60) return false
        if (targetMinor <= 0L || targetMinor > maxMinor) return false
        return database.withTransaction {
            val existing = goalDao.getById(id) ?: return@withTransaction false
            goalDao.update(
                existing.copy(
                    name = trimmedName,
                    targetAmountMinor = targetMinor,
                    targetDateEpochDay = targetDate?.toEpochDay(),
                    note = note?.trim()?.takeIf { it.isNotEmpty() },
                    iconKey = iconKey,
                    accentKey = accentKey,
                    updatedAt = clock.nowMillis(),
                ),
            )
            true
        }
    }

    override suspend fun deleteGoal(id: String) {
        database.withTransaction { goalDao.deleteById(id) }
    }

    override suspend fun addEntry(
        goalId: String,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult = database.withTransaction {
        val goal = goalDao.getById(goalId)
            ?: return@withTransaction EntryWriteResult.Failure(EntryError.GOAL_NOT_FOUND)
        val error = validateEntry(amountMinor, date, maxMinor)
        if (error != null) return@withTransaction EntryWriteResult.Failure(error)
        val now = clock.nowMillis()
        val before = contributionDao.savedForGoal(goalId)
        val entryId = UUID.randomUUID().toString()
        contributionDao.insert(
            ContributionEntity(
                id = entryId,
                goalId = goalId,
                amountMinor = amountMinor,
                occurredOnEpochDay = date.toEpochDay(),
                note = note?.trim()?.takeIf { it.isNotEmpty() },
                createdAt = now,
                updatedAt = now,
            ),
        )
        val after = before + amountMinor
        EntryWriteResult.Success(
            entryId = entryId,
            goalId = goalId,
            goalName = goal.name,
            savedMinor = after,
            signedMinor = amountMinor,
            goalReached = before < goal.targetAmountMinor && after >= goal.targetAmountMinor,
        )
    }

    override suspend fun withdrawEntry(
        goalId: String,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult = database.withTransaction {
        val goal = goalDao.getById(goalId)
            ?: return@withTransaction EntryWriteResult.Failure(EntryError.GOAL_NOT_FOUND)
        val error = validateEntry(amountMinor, date, maxMinor)
        if (error != null) return@withTransaction EntryWriteResult.Failure(error)
        val before = contributionDao.savedForGoal(goalId)
        if (amountMinor > before) {
            return@withTransaction EntryWriteResult.Failure(EntryError.WITHDRAW_EXCEEDS_SAVED, maxMinor = before)
        }
        val now = clock.nowMillis()
        val entryId = UUID.randomUUID().toString()
        contributionDao.insert(
            ContributionEntity(
                id = entryId,
                goalId = goalId,
                amountMinor = -amountMinor,
                occurredOnEpochDay = date.toEpochDay(),
                note = note?.trim()?.takeIf { it.isNotEmpty() },
                createdAt = now,
                updatedAt = now,
            ),
        )
        EntryWriteResult.Success(
            entryId = entryId,
            goalId = goalId,
            goalName = goal.name,
            savedMinor = before - amountMinor,
            signedMinor = -amountMinor,
            goalReached = false,
        )
    }

    override suspend fun editEntry(
        entryId: String,
        type: EntryType,
        amountMinor: Long,
        date: LocalDate,
        note: String?,
        maxMinor: Long,
    ): EntryWriteResult = database.withTransaction {
        val entry = contributionDao.getById(entryId)
            ?: return@withTransaction EntryWriteResult.Failure(EntryError.ENTRY_NOT_FOUND)
        val goal = goalDao.getById(entry.goalId)
            ?: return@withTransaction EntryWriteResult.Failure(EntryError.GOAL_NOT_FOUND)
        val error = validateEntry(amountMinor, date, maxMinor)
        if (error != null) return@withTransaction EntryWriteResult.Failure(error)

        val signedAmount = if (type == EntryType.ADD) amountMinor else -amountMinor
        val savedWithoutEntry = contributionDao.savedForGoalExcluding(goal.id, entry.id)
        if (signedAmount < 0L && -signedAmount > savedWithoutEntry) {
            return@withTransaction EntryWriteResult.Failure(
                EntryError.WITHDRAW_EXCEEDS_SAVED,
                maxMinor = savedWithoutEntry,
            )
        }
        val before = savedWithoutEntry + entry.amountMinor
        val after = savedWithoutEntry + signedAmount
        contributionDao.update(
            entry.copy(
                amountMinor = signedAmount,
                occurredOnEpochDay = date.toEpochDay(),
                note = note?.trim()?.takeIf { it.isNotEmpty() },
                updatedAt = clock.nowMillis(),
            ),
        )
        EntryWriteResult.Success(
            entryId = entry.id,
            goalId = goal.id,
            goalName = goal.name,
            savedMinor = after,
            signedMinor = signedAmount,
            goalReached = before < goal.targetAmountMinor &&
                after >= goal.targetAmountMinor &&
                signedAmount > entry.amountMinor,
        )
    }

    override suspend fun deleteEntry(entryId: String) {
        database.withTransaction { contributionDao.deleteById(entryId) }
    }

    override suspend fun undoEntry(entryId: String): UndoResult = database.withTransaction {
        val entry = contributionDao.getById(entryId) ?: return@withTransaction UndoResult(undone = false)
        val goal = goalDao.getById(entry.goalId)
        val before = contributionDao.savedForGoal(entry.goalId)
        contributionDao.deleteById(entryId)
        val after = before - entry.amountMinor
        val reached = goal != null &&
            entry.amountMinor < 0L &&
            before < goal.targetAmountMinor &&
            after >= goal.targetAmountMinor
        UndoResult(
            undone = true,
            goalId = goal?.id,
            goalName = goal?.name,
            savedMinor = after,
            goalReached = reached,
        )
    }

    override suspend fun deleteAll() {
        database.withTransaction {
            contributionDao.deleteAll()
            goalDao.deleteAll()
        }
    }

    private fun validateEntry(amountMinor: Long, date: LocalDate, maxMinor: Long): EntryError? = when {
        amountMinor <= 0L -> EntryError.INVALID_AMOUNT
        amountMinor > maxMinor -> EntryError.AMOUNT_TOO_LARGE
        date.toEpochDay() > clock.today().toEpochDay() -> EntryError.FUTURE_DATE
        else -> null
    }
}
