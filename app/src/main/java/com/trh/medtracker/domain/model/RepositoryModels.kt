package com.trh.medtracker.domain.model

import com.trh.medtracker.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.List

/**
 * Repository interfaces - define contracts for data access.
 * Implemented in data layer.
 */

interface MedicationRepository {
    suspend fun getAllActive(): Result<List<Medication>>
    suspend fun getById(id: String): Result<Medication?>
    suspend fun insert(medication: Medication): Result<Medication>
    suspend fun update(medication: Medication): Result<Medication>
    suspend fun delete(id: String): Result<Unit>
    suspend fun softDelete(id: String): Result<Unit>
    fun observeAllActive(): Flow<Result<List<Medication>>>
    fun observeById(id: String): Flow<Result<Medication?>>
    suspend fun search(query: String): Result<List<Medication>>
    suspend fun getLowStock(): Result<List<Medication>>
    suspend fun getExpiringSoon(days: Int): Result<List<Medication>>
    suspend fun getPendingSync(): Result<List<Medication>>
    suspend fun markSynced(id: String, remoteId: String): Result<Unit>
}

interface DoseScheduleRepository {
    suspend fun getByMedicationId(medicationId: String): Result<List<DoseSchedule>>
    suspend fun getInRange(from: Instant, to: Instant): Result<List<DoseSchedule>>
    suspend fun getPendingInRange(from: Instant, to: Instant): Result<List<DoseSchedule>>
    suspend fun getCurrentlyDue(now: Instant): Result<List<DoseSchedule>>
    suspend fun getOverdue(now: Instant): Result<List<DoseSchedule>>
    suspend fun getUpcoming(now: Instant, limit: Int): Result<List<DoseSchedule>>
    suspend fun getNextDose(medicationId: String, now: Instant): Result<DoseSchedule?>
    suspend fun insertAll(schedules: List<DoseSchedule>): Result<Unit>
    suspend fun update(schedule: DoseSchedule): Result<DoseSchedule>
    suspend fun updateStatus(id: String, status: DoseStatus): Result<Unit>
    suspend fun deleteByMedicationId(medicationId: String): Result<Unit>
    suspend fun deleteFutureByMedicationId(medicationId: String, from: Instant): Result<Unit>
    suspend fun autoMarkMissed(now: Instant): Result<Int>
    fun observePendingInRange(from: Instant, to: Instant): Flow<Result<List<DoseSchedule>>>
    fun observeCurrentlyDue(now: Instant): Flow<Result<List<DoseSchedule>>>
    fun observeUpcomingWithMedication(now: Instant, limit: Int): Flow<Result<List<DoseScheduleWithMedication>>>
}

interface DoseEventRepository {
    suspend fun getByMedicationId(medicationId: String): Result<List<DoseEvent>>
    suspend fun getInRange(from: Instant, to: Instant): Result<List<DoseEvent>>
    suspend fun getByScheduleId(scheduleId: String): Result<DoseEvent?>
    suspend fun insert(event: DoseEvent): Result<DoseEvent>
    suspend fun update(event: DoseEvent): Result<DoseEvent>
    suspend fun countTaken(medicationId: String, from: Instant, to: Instant): Result<Int>
    suspend fun countMissed(medicationId: String, from: Instant, to: Instant): Result<Int>
    suspend fun getAverageDeviation(medicationId: String, from: Instant, to: Instant): Result<Double>
    suspend fun getRecentInjectionSites(medicationId: String, limit: Int): Result<List<DoseEvent>>
    fun observeByMedicationId(medicationId: String): Flow<Result<List<DoseEvent>>>
    fun observeAdherenceStats(medicationId: String, from: Instant, to: Instant): Flow<Result<AdherenceStats>>
    fun observeAllAdherenceStats(from: Instant, to: Instant): Flow<Result<List<MedicationAdherenceStats>>>
}

interface LabResultRepository {
    suspend fun getByMarker(marker: String): Result<List<LabResult>>
    suspend fun getInRange(from: Instant, to: Instant): Result<List<LabResult>>
    suspend fun getAll(): Result<List<LabResult>>
    suspend fun getAllMarkers(): Result<List<String>>
    suspend fun getLatestByMarker(marker: String): Result<LabResult?>
    suspend fun getAbnormal(): Result<List<LabResult>>
    suspend fun getCritical(): Result<List<LabResult>>
    suspend fun getPendingOcrReview(): Result<List<LabResult>>
    suspend fun insert(result: LabResult): Result<LabResult>
    suspend fun insertAll(results: List<LabResult>): Result<Unit>
    suspend fun update(result: LabResult): Result<LabResult>
    suspend fun updateInterpretation(id: String, flag: LabResult.LabFlag, interpretation: String?): Result<Unit>
    fun observeByMarker(marker: String): Flow<Result<List<LabResult>>>
    fun observeAll(): Flow<Result<List<LabResult>>>
    fun observeAbnormal(): Flow<Result<List<LabResult>>>
    fun observeTrendData(marker: String, from: Instant, to: Instant): Flow<Result<List<LabTrendPoint>>>
}

interface ReferenceRangeRepository {
    suspend fun getByMarkerAndPopulation(marker: String, populationKey: String): Result<ReferenceRange?>
    suspend fun getByPopulation(populationKey: String): Result<List<ReferenceRange>>
    suspend fun getDefaults(): Result<List<ReferenceRange>>
    suspend fun getAllActive(): Result<List<ReferenceRange>>
    suspend fun getAllPopulationKeys(): Result<List<String>>
    suspend fun insert(range: ReferenceRange): Result<ReferenceRange>
    suspend fun insertAll(ranges: List<ReferenceRange>): Result<Unit>
    suspend fun upsertRange(range: ReferenceRange): Result<Unit>
    suspend fun upsertRanges(ranges: List<ReferenceRange>): Result<Unit>
    fun observeByPopulation(populationKey: String): Flow<Result<List<ReferenceRange>>>
    fun observeDefaults(): Flow<Result<List<ReferenceRange>>>
}

interface AlertRuleRepository {
    suspend fun getAllEnabled(): Result<List<AlertRule>>
    suspend fun getByTriggerType(type: AlertRule.TriggerType): Result<List<AlertRule>>
    suspend fun insert(rule: AlertRule): Result<AlertRule>
    suspend fun update(rule: AlertRule): Result<AlertRule>
    suspend fun delete(id: String): Result<Unit>
    suspend fun setEnabled(id: String, enabled: Boolean): Result<Unit>
    fun observeAllEnabled(): Flow<Result<List<AlertRule>>>
}

interface AppSettingsRepository {
    suspend fun get(): Result<AppSettings>
    suspend fun update(settings: AppSettings): Result<AppSettings>
    suspend fun updateTheme(theme: AppTheme): Result<Unit>
    suspend fun updateBiometricEnabled(enabled: Boolean): Result<Unit>
    suspend fun updateDiscreteMode(enabled: Boolean, appName: String, iconName: String): Result<Unit>
    suspend fun updateNotificationsEnabled(enabled: Boolean): Result<Unit>
    suspend fun updateQuietHours(enabled: Boolean, start: String, end: String): Result<Unit>
    suspend fun updateLocale(language: String, region: String): Result<Unit>
    fun observe(): Flow<Result<AppSettings>>
}

interface SyncRepository {
    suspend fun syncAll(): Result<SyncResult>
    suspend fun syncMedications(): Result<SyncResult>
    suspend fun syncDoseEvents(): Result<SyncResult>
    suspend fun syncLabResults(): Result<SyncResult>
    suspend fun pullReferenceRanges(): Result<SyncResult>
    suspend fun pullAlertRules(): Result<SyncResult>
    fun observeSyncStatus(): Flow<SyncStatus>
}

data class SyncResult(
    val success: Boolean,
    val syncedCount: Int,
    val conflictCount: Int,
    val errorMessage: String?,
    val timestamp: Instant = Instant.now()
)

enum class SyncStatus {
    IDLE,
    SYNCING,
    SUCCESS,
    ERROR,
    CONFLICT
}

/**
 * Generic Result wrapper for error handling without exceptions.
 */
sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error<out T>(val message: String, val exception: Throwable? = null) : Result<T>
    data class Loading<out T>(val data: T? = null) : Result<T>

    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> Error(message, exception)
        is Loading -> Loading(data?.let(transform))
    }

    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(data)
        is Error -> Error(message, exception)
        is Loading -> Loading(null)
    }

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this is Loading

    val dataOrNull: T? get() = when (this) {
        is Success -> data
        else -> null
    }

    val errorOrNull: String? get() = when (this) {
        is Error -> message
        else -> null
    }
}