package com.foodprep.readiness

import android.app.Application
import com.foodprep.readiness.di.AppContainer
import com.foodprep.readiness.notifications.ExpiryCheckWorker
import com.foodprep.readiness.notifications.ExpiryNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FoodPrepApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ExpiryNotificationHelper.ensureChannel(this)
        appScope.launch {
            val settings = container.settingsRepository.getSettings()
            if (settings.expiryRemindersEnabled) {
                ExpiryCheckWorker.schedule(this@FoodPrepApplication)
            }
        }
    }
}
