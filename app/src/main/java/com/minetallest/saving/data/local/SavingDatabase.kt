package com.minetallest.saving.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GoalEntity::class, ContributionEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class SavingDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun contributionDao(): ContributionDao

    companion object {
        fun build(context: Context): SavingDatabase =
            Room.databaseBuilder(context.applicationContext, SavingDatabase::class.java, "saving.db")
                .build()
    }
}
