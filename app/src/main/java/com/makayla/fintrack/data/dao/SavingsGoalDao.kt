package com.makayla.fintrack.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.makayla.fintrack.data.model.SavingsGoal

@Dao
interface SavingsGoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoal)

    @Update
    suspend fun updateGoal(goal: SavingsGoal)

    @Delete
    suspend fun deleteGoal(goal: SavingsGoal)

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun getAllGoals(): LiveData<List<SavingsGoal>>

    @Query("SELECT SUM(savedAmount) FROM savings_goals")
    fun getTotalSaved(): LiveData<Double?>
}