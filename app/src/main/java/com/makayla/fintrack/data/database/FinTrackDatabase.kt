package com.makayla.fintrack.data.database

import android.content.Context
import androidx.room.*
import com.makayla.fintrack.data.dao.ExpenseDao
import com.makayla.fintrack.data.dao.SavingsGoalDao
import com.makayla.fintrack.data.model.Category
import com.makayla.fintrack.data.model.Expense
import com.makayla.fintrack.data.model.SavingsGoal

class Converters {
    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(name: String): Category = Category.valueOf(name)
}

@Database(
    entities = [Expense::class, SavingsGoal::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FinTrackDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        @Volatile
        private var INSTANCE: FinTrackDatabase? = null

        fun getDatabase(context: Context): FinTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinTrackDatabase::class.java,
                    "fintrack_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}