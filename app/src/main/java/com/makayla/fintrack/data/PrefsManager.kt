package com.makayla.fintrack.data

import android.content.Context

class PrefsManager(context: Context) {

    private val prefs = context.getSharedPreferences(
        "fintrack_prefs",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_MONTHLY_BUDGET = "monthly_budget"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_ONBOARDED = "onboarded"
        const val DEFAULT_BUDGET = 5000.0
    }

    fun getMonthlyBudget(): Double {
        return prefs.getFloat(KEY_MONTHLY_BUDGET, DEFAULT_BUDGET.toFloat()).toDouble()
    }

    fun setMonthlyBudget(amount: Double) {
        prefs.edit().putFloat(KEY_MONTHLY_BUDGET, amount.toFloat()).apply()
    }

    fun getUserName(): String {
        return prefs.getString(KEY_USER_NAME, "") ?: ""
    }

    fun setUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun isOnboarded(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDED, false)
    }

    fun setOnboarded(value: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()
    }
}