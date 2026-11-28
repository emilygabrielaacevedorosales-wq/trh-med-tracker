package com.trh.medtracker.di

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.trh.medtracker.data.local.work.NotificationWorker
import com.trh.medtracker.data.local.work.ScheduleGenerationWorker
import com.trh.medtracker.data.local.work.SyncWorker
import com.trh.medtracker.data.local.work.AdhérenceCheckWorker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WorkManagerModule {

    @Provides
    @Singleton
    fun provideWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(HiltWorkerFactory::class.java)
            .build()
    }

    @Provides
    @Singleton
    fun provideWorkManager(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    /**
     * Initialize periodic workers.
     * Call this from Application.onCreate() or a startup activity.
     */
    fun initializeWorkers(workManager: WorkManager) {
        // Notification check - every 15 minutes
        val notificationWork = PeriodicWorkRequest.Builder(NotificationWorker::class.java, 15, java.util.concurrent.TimeUnit.MINUTES)
            .setInitialDelay(1, java.util.concurrent.TimeUnit.MINUTES)
            .addTag(NotificationWorker.WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            NotificationWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            notificationWork
        )

        // Schedule generation - daily at 3 AM
        val scheduleWork = PeriodicWorkRequest.Builder(ScheduleGenerationWorker::class.java, 24, java.util.concurrent.TimeUnit.HOURS)
            .setInitialDelay(3, java.util.concurrent.TimeUnit.HOURS)
            .addTag(ScheduleGenerationWorker.WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            ScheduleGenerationWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            scheduleWork
        )

        // Sync - every 6 hours (configurable)
        val syncWork = PeriodicWorkRequest.Builder(SyncWorker::class.java, 6, java.util.concurrent.TimeUnit.HOURS)
            .setInitialDelay(30, java.util.concurrent.TimeUnit.MINUTES)
            .addTag(SyncWorker.WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            SyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncWork
        )

        // Adherence check - weekly on Monday 9 AM
        val adherenceWork = PeriodicWorkRequest.Builder(AdhérenceCheckWorker::class.java, 7, java.util.concurrent.TimeUnit.DAYS)
            .setInitialDelay(calculateInitialDelayForMonday9AM(), java.util.concurrent.TimeUnit.MILLISECONDS)
            .addTag(AdhérenceCheckWorker.WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            AdhérenceCheckWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            adherenceWork
        )
    }

    private fun calculateInitialDelayForMonday9AM(): Long {
        val now = java.time.Instant.now()
        val zone = java.time.ZoneId.systemDefault()
        val zdt = now.atZone(zone)

        var nextMonday = zdt.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.MONDAY))
            .withHour(9).withMinute(0).withSecond(0).withNano(0)

        if (nextMonday.isBefore(zdt) || nextMonday.equals(zdt)) {
            nextMonday = nextMonday.plusWeeks(1)
        }

        return java.time.Duration.between(zdt, nextMonday).toMillis()
    }
}