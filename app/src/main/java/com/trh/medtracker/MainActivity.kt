package com.trh.medtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.trh.medtracker.di.AppModule
import com.trh.medtracker.presentation.common.AppNavHost
import com.trh.medtracker.presentation.common.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Edge-to-edge
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = true

        setContent {
            AppTheme {
                AppNavHost()
            }
        }

        // Initialize WorkManager workers
        lifecycleScope.launch {
            AppModule.initializeWorkers(androidx.work.WorkManager.getInstance(this@MainActivity))
        }

        // Handle notification actions
        handleIntent(intent)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent?) {
        intent?.let {
            when (it.action) {
                "ACTION_LOG_DOSE" -> {
                    val medicationId = it.getStringExtra("medication_id")
                    val scheduleId = it.getStringExtra("schedule_id")
                    // Navigation handled by NavHost deep link
                    // navController.navigate("dose/log/$scheduleId/$medicationId")
                }
            }
        }
    }
}