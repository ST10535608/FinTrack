package com.makayla.fintrack.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val description: String,
    val category: Category,
    val date: Long = System.currentTimeMillis(),
    val month: Int,
    val year: Int
)