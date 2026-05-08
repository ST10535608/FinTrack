package com.makayla.fintrack.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.makayla.fintrack.data.model.Expense

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Int): Expense?

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): LiveData<List<Expense>>

    @Query("SELECT * FROM expenses WHERE month = :month AND year = :year ORDER BY date DESC")
    fun getExpensesByMonth(month: Int, year: Int): LiveData<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY date DESC LIMIT 5")
    fun getRecentExpenses(): LiveData<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE month = :month AND year = :year")
    fun getTotalSpentByMonth(month: Int, year: Int): LiveData<Double?>

    @Query("SELECT COUNT(*) FROM expenses WHERE month = :month AND year = :year")
    fun getExpenseCountByMonth(month: Int, year: Int): LiveData<Int>

    @Query("""
        SELECT category, SUM(amount) as total 
        FROM expenses 
        WHERE month = :month AND year = :year 
        GROUP BY category
    """)
    fun getSpendingByCategory(month: Int, year: Int): LiveData<List<CategoryTotal>>
}

data class CategoryTotal(
    val category: String,
    val total: Double
)