package com.trh.medtracker.data.local.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.trh.medtracker.data.local.entity.AppSettings
import com.trh.medtracker.data.local.entity.SyncStatus
import com.trh.medtracker.data.remote.github.GitHubRepository
import com.trh.medtracker.domain.model.AppSettingsRepository
import com.trh.medtracker.domain.model.AlertRuleRepository
import com.trh.medtracker.domain.model.ReferenceRangeRepository
import com.trh.medtracker.domain.model.Result
import com.trh.medtracker.domain.model.SyncRepository
import dagger.hilt.android.scopes.Singleton
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltWorker
class SyncWorker @Inject constructor(
    @assisted context: Context,
    @assisted params: WorkerParameters,
    private val syncRepository: SyncRepository,
    private val githubRepository: GitHubRepository,
    private val referenceRangeRepository: ReferenceRangeRepository,
    private val alertRuleRepository: AlertRuleRepository,
    private val appSettingsRepository: AppSettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "periodic_sync"
        const val TAG = "sync_worker"
    }

    override suspend fun doWork(): Result {
        return try {
            val settings = appSettingsRepository.get().first().getOrThrow()
            if (!settings.syncEnabled) {
                return Result.success()
            }

            // Check if we should sync (WiFi only, etc.)
            if (settings.syncOnWifiOnly && !isWifiConnected()) {
                return Result.retry()
            }

            // Perform sync
            val result = syncRepository.syncAll().getOrThrow()

            if (result.success) {
                // Pull latest reference data
                pullReferenceData()
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun pullReferenceData() {
        // Fetch reference ranges
        val rangesResult = githubRepository.fetchReferenceRanges()
        if (rangesResult is Result.Success) {
            referenceRangeRepository.upsertRanges(rangesResult.data).getOrThrow()
        }

        // Fetch alert rules
        val alertsResult = githubRepository.fetchAlertRules()
        if (alertsResult is Result.Success) {
            // Update existing or insert new rules
            for (rule in alertsResult.data) {
                alertRuleRepository.insert(rule).getOrThrow()
            }
        }
    }

    private fun isWifiConnected(): Boolean {
        val connectivityManager = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = network?.let { connectivityManager.getNetworkCapabilities(it) }
        return capabilities?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
    }
}

/**
 * Worker for generating future dose schedules.
 */
@HiltWorker
class ScheduleGenerationWorker @Inject constructor(
    @assisted context: Context,
    @assisted params: WorkerParameters,
    private val medicationRepository: RepositoryModels.MedicationRepository,
    private val doseScheduleRepository: RepositoryModels.DoseScheduleRepository,
    private val doseScheduler: com.trh.medtracker.domain.scheduler.DoseScheduler,
    private val doseEventRepository: RepositoryModels.DoseEventRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "schedule_generation"
        const val DEFAULT_HORIZON_DAYS = 90
    }

    override suspend fun doWork(): Result {
        return try {
            val medications = medicationRepository.getAllActive().first().getOrThrow()
            val now = java.time.Instant.now()

            for (medication in medications) {
                generateSchedulesForMedication(medication, now)
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun generateSchedulesForMedication(
        medication: com.trh.medtracker.data.local.entity.Medication,
        from: java.time.Instant
    ) {
        // Get recent events for site rotation
        val recentEvents = doseEventRepository.getByMedicationId(medication.id).first().getOrThrow()

        // Get last used site
        val lastSite = recentEvents
            .filter { it.injectionSite != null }
            .maxByOrNull { it.takenAt }
            ?.injectionSite

        // Generate new schedules
        val newSchedules = doseScheduler.generateSchedules(
            medication,
            from,
            from.plus(DEFAULT_HORIZON_DAYS, java.time.temporal.ChronoUnit.DAYS),
            mapOf(medication.id to lastSite)
        )

        // Delete old future pending schedules
        doseScheduleRepository.deleteFutureByMedicationId(medication.id, from).getOrThrow()

        // Insert new schedules
        if (newSchedules.isNotEmpty()) {
            doseScheduleRepository.insertAll(newSchedules).getOrThrow()
        }
    }
}

/**
 * Worker for checking adherence and sending weekly summaries.
 */
@HiltWorker
class AdherenceCheckWorker @Inject constructor(
    @assisted context: Context,
    @assisted params: WorkerParameters,
    private val medicationRepository: RepositoryModels.MedicationRepository,
    private val doseScheduleRepository: RepositoryModels.DoseScheduleRepository,
    private val doseEventRepository: RepositoryModels.DoseEventRepository,
    private val doseScheduler: com.trh.medtracker.domain.scheduler.DoseScheduler,
    private val appSettingsRepository: RepositoryModels.AppSettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "adherence_check"
    }

    override suspend fun doWork(): Result {
        return try {
            val settings = appSettingsRepository.get().first().getOrThrow()
            if (!settings.notificationsEnabled) {
                return Result.success()
            }

            val medications = medicationRepository.getAllActive().first().getOrThrow()
            val now = java.time.Instant.now()
            val weekAgo = now.minus(7, java.time.temporal.ChronoUnit.DAYS)

            var lowAdherenceCount = 0

            for (medication in medications) {
                val schedules = doseScheduleRepository.getByMedicationIdInRange(medication.id, weekAgo, now).getOrThrow()
                val events = doseEventRepository.getByMedicationIdInRange(medication.id, weekAgo, now).getOrThrow()

                val adherence = doseScheduler.calculateAdherence(schedules, events, weekAgo, now)

                if (adherence.adherenceRate < (settings.adherenceGoalPercent / 100.0)) {
                    lowAdherenceCount++
                    sendAdherenceAlert(medication, adherence)
                }
            }

            if (lowAdherenceCount > 0) {
                sendWeeklySummary(lowAdherenceCount)
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun sendAdherenceAlert(
        medication: com.trh.medtracker.data.local.entity.Medication,
        adherence: com.trh.medtracker.domain.scheduler.AdherenceResult
    ) {
        // TODO: Send notification via NotificationManager
    }

    private fun sendWeeklySummary(lowAdherenceCount: Int) {
        // TODO: Send weekly summary notification
    }
}