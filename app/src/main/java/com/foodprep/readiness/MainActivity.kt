package com.foodprep.readiness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.ui.navigation.FoodPrepNavHost
import com.foodprep.readiness.ui.theme.FoodPrepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as FoodPrepApplication).container

        setContent {
            val settings by appContainer.settingsRepository
                .observeSettings()
                .collectAsStateWithLifecycle(initialValue = HouseholdSettings())

            FoodPrepTheme(themeMode = settings.themeMode) {
                FoodPrepNavHost(container = appContainer)
            }
        }
    }
}
