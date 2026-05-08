package com.makayla.fintrack.repository

import com.makayla.fintrack.data.dao.ExpenseDao
import com.makayla.fintrack.data.dao.SavingsGoalDao
import com.makayla.fintrack.data.model.Expense
import com.makayla.fintrack.data.model.SavingsGoal

class FinTrackRepository(
    private val expenseDao: ExpenseDao,
    private val savingsGoalDao: SavingsGoalDao
) {
    // ── Expense queries ──
    fun getAllExpenses() = expenseDao.getAllExpenses()
    fun getRecentExpenses() = expenseDao.getRecentExpenses()
    fun getExpensesByMonth(month: Int, year: Int) = expenseDao.getExpensesByMonth(month, year)
    fun getTotalSpentByMonth(month: Int, year: Int) = expenseDao.getTotalSpentByMonth(month, year)
    fun getExpenseCountByMonth(month: Int, year: Int) = expenseDao.getExpenseCountByMonth(month, year)
    fun getSpendingByCategory(month: Int, year: Int) = expenseDao.getSpendingByCategory(month, year)

    suspend fun insertExpense(expense: Expense) = expenseDao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)
    suspend fun updateExpense(expense: Expense) = expenseDao.updateExpense(expense)
    suspend fun getExpenseById(id: Int) = expenseDao.getExpenseById(id)

    // ── Savings queries ──
    fun getAllGoals() = savingsGoalDao.getAllGoals()
    fun getTotalSaved() = savingsGoalDao.getTotalSaved()

    suspend fun insertGoal(goal: SavingsGoal) = savingsGoalDao.insertGoal(goal)
    suspend fun updateGoal(goal: SavingsGoal) = savingsGoalDao.updateGoal(goal)
    suspend fun deleteGoal(goal: SavingsGoal) = savingsGoalDao.deleteGoal(goal)
}