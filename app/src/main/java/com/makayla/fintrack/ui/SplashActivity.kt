package com.makayla.fintrack.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.makayla.fintrack.ui.MainActivity
import com.makayla.fintrack.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate elements on entry
        val views = listOf(
            binding.glowCircle,
            binding.iconContainer,
            binding.tvAppName,
            binding.tvTagline,
            binding.btnGetStarted
        )
        views.forEach { it.alpha = 0f }
        views.forEachIndexed { index, view ->
            view.animate()
                .alpha(1f)
                .translationYBy(-24f)
                .setStartDelay(index * 120L + 200L)
                .setDuration(500L)
                .start()
        }

        binding.btnGetStarted.setOnClickListener {
            val prefsManager = com.makayla.fintrack.data.PrefsManager(this)
            val intent = if (prefsManager.isOnboarded()) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, OnboardingActivity::class.java)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}