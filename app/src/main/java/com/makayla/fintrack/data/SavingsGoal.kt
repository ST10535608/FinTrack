package com.makayla.fintrack.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val emoji: String = "🎯",
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercent: Float
        get() = if (targetAmount > 0) ((savedAmount / targetAmount) * 100).toFloat() else 0f

    val isCompleted: Boolean
        get() = savedAmount >= targetAmount
}