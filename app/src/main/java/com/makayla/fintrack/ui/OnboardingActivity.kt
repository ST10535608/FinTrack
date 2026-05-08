package com.makayla.fintrack.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.makayla.fintrack.data.PrefsManager
import com.makayla.fintrack.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsManager = PrefsManager(this)

        // Animate elements in
        animateEntrance()

        binding.btnContinue.setOnClickListener {
            saveAndContinue()
        }
    }

    private fun saveAndContinue() {
        val name = binding.etName.text.toString().trim()
        val budgetText = binding.etBudget.text.toString().trim()

        // Validate name
        if (name.isEmpty()) {
            Toast.makeText(this,
                "Please enter your name", Toast.LENGTH_SHORT).show()
            return
        }

        // Use default budget if not entered
        val budget = if (budgetText.isEmpty()) {
            PrefsManager.DEFAULT_BUDGET
        } else {
            budgetText.toDoubleOrNull() ?: PrefsManager.DEFAULT_BUDGET
        }

        // Save to SharedPreferences
        prefsManager.setUserName(name)
        prefsManager.setMonthlyBudget(budget)
        prefsManager.setOnboarded(true)

        // Go to MainActivity
        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun animateEntrance() {
        val views = listOf(
            binding.iconContainer,
            binding.tvWelcome,
            binding.tvAppName,
            binding.tvTagline,
            binding.cardName,
            binding.cardBudget,
            binding.btnContinue
        )
        views.forEach { it.alpha = 0f; it.translationY = 30f }
        views.forEachIndexed { index, view ->
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 100L + 200L)
                .setDuration(400L)
                .start()
        }
    }
}