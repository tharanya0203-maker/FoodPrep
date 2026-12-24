package com.foodprep.readiness.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.foodprep.readiness.FoodPrepApplication
import com.foodprep.readiness.domain.model.ExpiryStatus
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class ExpiryCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? FoodPrepApplication ?: return Result.success()
        val settings = app.container.settingsRepository.getSettings()
        if (!settings.expiryRemindersEnabled) return Result.success()

        val today = LocalDate.now()
        val foodItems = app.container.foodPrepRepository.getAllFoodItems()
        val waterEntries = app.container.foodPrepRepository.getAllWaterEntries()

        val expiredCount = foodItems.count {
            it.expiryStatus(today, settings.expiryWarningDays) == ExpiryStatus.EXPIRED
        }
        val urgentCount = foodItems.count {
            it.expiryStatus(today, settings.expiryWarningDays) == ExpiryStatus.URGENT
        }
        val overdueWaterCount = waterEntries.count { it.isRotationOverdue(today) }

        if (expiredCount == 0 && urgentCount == 0 && overdueWaterCount == 0) {
            return Result.success()
        }

        val parts = buildList {
            if (expiredCount > 0) add("$expiredCount expired food item${if (expiredCount == 1) "" else "s"}")
            if (urgentCount > 0) add("$urgentCount item${if (urgentCount == 1) "" else "s"} expiring soon")
            if (overdueWaterCount > 0) add("$overdueWaterCount water reserve${if (overdueWaterCount == 1) "" else "s"} overdue for rotation")
        }

        ExpiryNotificationHelper.showExpiryAlert(
            context = applicationContext,
            title = "FoodPrep Rotation Alert",
            body = "Action recommended: ${parts.joinToString(", ")}."
        )
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "foodprep_daily_expiry_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
