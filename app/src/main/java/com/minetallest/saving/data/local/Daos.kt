package com.minetallest.saving.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY created_at ASC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id")
    fun observeById(id: String): Flow<GoalEntity?>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getById(id: String): GoalEntity?

    @Query("SELECT COUNT(*) FROM goals")
    fun observeCount(): Flow<Int>

    @Insert
    suspend fun insert(goal: GoalEntity)

    @Update
    suspend fun update(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM goals")
    suspend fun deleteAll()
}

@Dao
interface ContributionDao {
    @Query("SELECT * FROM contributions ORDER BY occurred_on_epoch_day DESC, created_at DESC")
    fun observeAll(): Flow<List<ContributionEntity>>

    @Query("SELECT * FROM contributions WHERE goal_id = :goalId ORDER BY occurred_on_epoch_day DESC, created_at DESC")
    fun observeByGoal(goalId: String): Flow<List<ContributionEntity>>

    @Query(
        "SELECT goal_id AS goalId, COALESCE(SUM(amount_minor), 0) AS savedMinor, COUNT(*) AS entryCount " +
            "FROM contributions GROUP BY goal_id",
    )
    fun observeTotals(): Flow<List<GoalTotals>>

    @Query("SELECT COALESCE(SUM(amount_minor), 0) FROM contributions WHERE goal_id = :goalId")
    suspend fun savedForGoal(goalId: String): Long

    @Query("SELECT COALESCE(SUM(amount_minor), 0) FROM contributions WHERE goal_id = :goalId AND id != :excludeEntryId")
    suspend fun savedForGoalExcluding(goalId: String, excludeEntryId: String): Long

    @Query("SELECT COUNT(*) FROM contributions WHERE goal_id = :goalId")
    suspend fun countForGoal(goalId: String): Int

    @Query("SELECT * FROM contributions WHERE id = :id")
    suspend fun getById(id: String): ContributionEntity?

    @Insert
    suspend fun insert(entry: ContributionEntity)

    @Update
    suspend fun update(entry: ContributionEntity)

    @Query("DELETE FROM contributions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM contributions")
    suspend fun deleteAll()
}
