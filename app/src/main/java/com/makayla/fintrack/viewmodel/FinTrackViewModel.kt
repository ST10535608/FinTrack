package com.makayla.fintrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.makayla.fintrack.data.PrefsManager
import com.makayla.fintrack.data.database.FinTrackDatabase
import com.makayla.fintrack.data.model.Category
import com.makayla.fintrack.data.model.Expense
import com.makayla.fintrack.data.model.SavingsGoal
import com.makayla.fintrack.repository.FinTrackRepository
import kotlinx.coroutines.launch
import java.util.Calendar

class FinTrackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FinTrackRepository
    private val prefsManager = PrefsManager(application)

    val currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    private val _monthlyBudget = MutableLiveData(prefsManager.getMonthlyBudget())
    val monthlyBudget: LiveData<Double> = _monthlyBudget

    init {
        val database = FinTrackDatabase.getDatabase(application)
        repository = FinTrackRepository(
            database.expenseDao(),
            database.savingsGoalDao()
        )
    }

    val allExpenses = repository.getAllExpenses()
    val recentExpenses = repository.getRecentExpenses()
    val monthlyTotal = repository.getTotalSpentByMonth(currentMonth, currentYear)
    val monthlyExpenseCount = repository.getExpenseCountByMonth(currentMonth, currentYear)
    val allGoals = repository.getAllGoals()
    val totalSaved = repository.getTotalSaved()

    // ── This is the function BudgetBottomSheet calls ──
    fun updateMonthlyBudget(amount: Double) {
        prefsManager.setMonthlyBudget(amount)
        _monthlyBudget.value = amount
    }

    fun addExpense(amount: Double, description: String, category: Category) {
        val expense = Expense(
            amount = amount,
            description = description,
            category = category,
            month = currentMonth,
            year = currentYear
        )
        viewModelScope.launch {
            repository.insertExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch {
        repository.deleteExpense(expense)
    }

    fun addGoal(name: String, targetAmount: Double, emoji: String) {
        val goal = SavingsGoal(
            name = name,
            targetAmount = targetAmount,
            savedAmount = 0.0,
            emoji = emoji
        )
        viewModelScope.launch {
            repository.insertGoal(goal)
        }
    }

    fun addToGoal(goal: SavingsGoal, amount: Double) = viewModelScope.launch {
        val updated = goal.copy(savedAmount = goal.savedAmount + amount)
        repository.updateGoal(updated)
    }

    fun deleteGoal(goal: SavingsGoal) = viewModelScope.launch {
        repository.deleteGoal(goal)
    }

    val categoryBreakdown = repository.getSpendingByCategory(currentMonth, currentYear)

    fun updateExpense(expense: Expense) = viewModelScope.launch {
        repository.updateExpense(expense)
    }

    suspend fun getExpenseById(id: Int) = repository.getExpenseById(id)
}