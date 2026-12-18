package com.minetallest.saving.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.Goal
import java.time.LocalDate

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "target_amount_minor") val targetAmountMinor: Long,
    @ColumnInfo(name = "target_date_epoch_day") val targetDateEpochDay: Long?,
    val note: String?,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "accent_key") val accentKey: String,
    @ColumnInfo(name = "created_on_epoch_day") val createdOnEpochDay: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "contributions",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goal_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "index_contributions_goal_id", value = ["goal_id"]),
        Index(name = "index_contributions_occurred_on_epoch_day", value = ["occurred_on_epoch_day"]),
        Index(name = "index_contributions_goal_id_occurred_on_epoch_day", value = ["goal_id", "occurred_on_epoch_day"]),
    ],
)
data class ContributionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "goal_id") val goalId: String,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "occurred_on_epoch_day") val occurredOnEpochDay: Long,
    val note: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

data class GoalTotals(
    val goalId: String,
    val savedMinor: Long,
    val entryCount: Int,
)

fun GoalEntity.toDomain(savedMinor: Long, entryCount: Int): Goal = Goal(
    id = id,
    name = name,
    targetMinor = targetAmountMinor,
    targetDate = targetDateEpochDay?.let { LocalDate.ofEpochDay(it) },
    note = note,
    iconKey = iconKey,
    accentKey = accentKey,
    createdOn = LocalDate.ofEpochDay(createdOnEpochDay),
    createdAt = createdAt,
    updatedAt = updatedAt,
    savedMinor = savedMinor,
    entryCount = entryCount,
)

fun ContributionEntity.toDomain(): Contribution = Contribution(
    id = id,
    goalId = goalId,
    amountMinor = amountMinor,
    date = LocalDate.ofEpochDay(occurredOnEpochDay),
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
