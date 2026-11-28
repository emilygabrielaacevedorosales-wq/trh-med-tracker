package com.trh.medtracker.di

import com.trh.medtracker.data.local.dao.*
import com.trh.medtracker.data.local.entity.AlertRule
import com.trh.medtracker.data.local.entity.AppSettings
import com.trh.medtracker.data.local.entity.DoseEvent
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.LabResult
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.ReferenceRange
import com.trh.medtracker.data.local.work.NotificationWorker
import com.trh.medtracker.data.local.work.ScheduleGenerationWorker
import com.trh.medtracker.data.local.work.SyncWorker
import com.trh.medtracker.data.remote.ocr.MlKitOcrService
import com.trh.medtracker.data.remote.ocr.OcrService
import com.trh.medtracker.data.remote.github.GitHubRepository
import com.trh.medtracker.domain.model.RepositoryModels
import com.trh.medtracker.domain.model.Result
import com.trh.medtracker.domain.scheduler.DoseScheduler
import com.trh.medtracker.domain.scheduler.SchedulerConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSchedulerConfig(): SchedulerConfig = SchedulerConfig()

    @Provides
    @Singleton
    fun provideDoseScheduler(config: SchedulerConfig): DoseScheduler = DoseScheduler(config)

    @Provides
    @Singleton
    fun provideMedicationRepository(
        dao: MedicationDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.MedicationRepository = MedicationRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideDoseScheduleRepository(
        dao: DoseScheduleDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.DoseScheduleRepository = DoseScheduleRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideDoseEventRepository(
        dao: DoseEventDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.DoseEventRepository = DoseEventRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideLabResultRepository(
        dao: LabResultDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.LabResultRepository = LabResultRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideReferenceRangeRepository(
        dao: ReferenceRangeDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.ReferenceRangeRepository = ReferenceRangeRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideAlertRuleRepository(
        dao: AlertRuleDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.AlertRuleRepository = AlertRuleRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideAppSettingsRepository(
        dao: AppSettingsDao,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.AppSettingsRepository = AppSettingsRepositoryImpl(dao, ioDispatcher)

    @Provides
    @Singleton
    fun provideSyncRepository(
        medicationRepository: RepositoryModels.MedicationRepository,
        doseScheduleRepository: RepositoryModels.DoseScheduleRepository,
        doseEventRepository: RepositoryModels.DoseEventRepository,
        labResultRepository: RepositoryModels.LabResultRepository,
        referenceRangeRepository: RepositoryModels.ReferenceRangeRepository,
        alertRuleRepository: RepositoryModels.AlertRuleRepository,
        githubRepository: GitHubRepository,
        ioDispatcher: CoroutineDispatcher
    ): RepositoryModels.SyncRepository = SyncRepositoryImpl(
        medicationRepository,
        doseScheduleRepository,
        doseEventRepository,
        labResultRepository,
        referenceRangeRepository,
        alertRuleRepository,
        githubRepository,
        ioDispatcher
    )

    @Provides
    @Singleton
    fun provideOcrService(context: android.content.Context): OcrService = MlKitOcrService(context)

    @Provides
    @Singleton
    fun provideNotificationWorker(): Class<NotificationWorker> = NotificationWorker::class.java

    @Provides
    @Singleton
    fun provideSyncWorker(): Class<SyncWorker> = SyncWorker::class.java

    @Provides
    @Singleton
    fun provideScheduleGenerationWorker(): Class<ScheduleGenerationWorker> = ScheduleGenerationWorker::class.java

    @Provides
    @Singleton
    fun provideAdherenceCheckWorker(): Class<com.trh.medtracker.data.local.work.AdherenceCheckWorker> = com.trh.medtracker.data.local.work.AdherenceCheckWorker::class.java
}

// Repository Implementations

class MedicationRepositoryImpl(
    private val dao: MedicationDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.MedicationRepository {

    override suspend fun getAllActive(): Result<List<com.trh.medtracker.data.local.entity.Medication>> = safeCall { dao.getAllActive().first() }

    override suspend fun getById(id: String): Result<com.trh.medtracker.data.local.entity.Medication?> = safeCall { dao.getById(id) }

    override suspend fun insert(medication: com.trh.medtracker.data.local.entity.Medication): Result<com.trh.medtracker.data.local.entity.Medication> = safeCall {
        dao.insert(medication)
        medication
    }

    override suspend fun update(medication: com.trh.medtracker.data.local.entity.Medication): Result<com.trh.medtracker.data.local.entity.Medication> = safeCall {
        dao.update(medication)
        medication
    }

    override suspend fun delete(id: String): Result<Unit> = safeCall { dao.deleteById(id) }

    override suspend fun softDelete(id: String): Result<Unit> = safeCall { dao.softDelete(id, java.time.Instant.now()) }

    override fun observeAllActive(): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.Medication>>> =
        dao.getAllActive().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeById(id: String): kotlinx.coroutines.flow.Flow<Result<com.trh.medtracker.data.local.entity.Medication?>> =
        kotlinx.coroutines.flow.flow { emit(dao.getById(id).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }.first()) }

    override suspend fun search(query: String): Result<List<com.trh.medtracker.data.local.entity.Medication>> = safeCall { dao.search("%$query%") }

    override suspend fun getLowStock(): Result<List<com.trh.medtracker.data.local.entity.Medication>> = safeCall { dao.getLowStock().first() }

    override suspend fun getExpiringSoon(days: Int): Result<List<com.trh.medtracker.data.local.entity.Medication>> = safeCall {
        dao.getExpiringSoon(java.time.Instant.now().plus(days, java.time.temporal.ChronoUnit.DAYS)).first()
    }

    override suspend fun getPendingSync(): Result<List<com.trh.medtracker.data.local.entity.Medication>> = safeCall { dao.getPendingSync().first() }

    override suspend fun markSynced(id: String, remoteId: String): Result<Unit> = safeCall { dao.markSynced(id, remoteId) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class DoseScheduleRepositoryImpl(
    private val dao: DoseScheduleDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.DoseScheduleRepository {

    override suspend fun getByMedicationId(medicationId: String): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getByMedicationId(medicationId).first() }

    override suspend fun getInRange(from: java.time.Instant, to: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getInRange(from, to) }

    override suspend fun getPendingInRange(from: java.time.Instant, to: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getPendingInRange(from, to).first() }

    override suspend fun getCurrentlyDue(now: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getCurrentlyDue(now).first() }

    override suspend fun getOverdue(now: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getOverdue(now).first() }

    override suspend fun getUpcoming(now: java.time.Instant, limit: Int): Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>> = safeCall { dao.getUpcoming(now, limit).first() }

    override suspend fun getNextDose(medicationId: String, now: java.time.Instant): Result<com.trh.medtracker.data.local.entity.DoseSchedule?> = safeCall { dao.getNextDose(medicationId, now) }

    override suspend fun insertAll(schedules: List<com.trh.medtracker.data.local.entity.DoseSchedule>): Result<Unit> = safeCall { dao.insertAll(schedules) }

    override suspend fun update(schedule: com.trh.medtracker.data.local.entity.DoseSchedule): Result<com.trh.medtracker.data.local.entity.DoseSchedule> = safeCall { dao.update(schedule); schedule }

    override suspend fun updateStatus(id: String, status: com.trh.medtracker.data.local.entity.DoseStatus): Result<Unit> = safeCall { dao.updateStatus(id, status, java.time.Instant.now()) }

    override suspend fun deleteByMedicationId(medicationId: String): Result<Unit> = safeCall { dao.deleteByMedicationId(medicationId) }

    override suspend fun deleteFutureByMedicationId(medicationId: String, from: java.time.Instant): Result<Unit> = safeCall { dao.deleteFutureByMedicationId(medicationId, from) }

    override suspend fun autoMarkMissed(now: java.time.Instant): Result<Int> = safeCall { dao.autoMarkMissed(now) }

    override fun observePendingInRange(from: java.time.Instant, to: java.time.Instant): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>>> =
        dao.getPendingInRange(from, to).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeCurrentlyDue(now: java.time.Instant): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.DoseSchedule>>> =
        dao.getCurrentlyDue(now).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeUpcomingWithMedication(now: java.time.Instant, limit: Int): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.dao.DoseScheduleWithMedication>>> =
        dao.getUpcomingWithMedication(now, limit).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class DoseEventRepositoryImpl(
    private val dao: DoseEventDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.DoseEventRepository {

    override suspend fun getByMedicationId(medicationId: String): Result<List<com.trh.medtracker.data.local.entity.DoseEvent>> = safeCall { dao.getByMedicationId(medicationId).first() }

    override suspend fun getInRange(from: java.time.Instant, to: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.DoseEvent>> = safeCall { dao.getInRange(from, to) }

    override suspend fun getByScheduleId(scheduleId: String): Result<com.trh.medtracker.data.local.entity.DoseEvent?> = safeCall { dao.getByScheduleId(scheduleId) }

    override suspend fun insert(event: com.trh.medtracker.data.local.entity.DoseEvent): Result<com.trh.medtracker.data.local.entity.DoseEvent> = safeCall { dao.insert(event); event }

    override suspend fun update(event: com.trh.medtracker.data.local.entity.DoseEvent): Result<com.trh.medtracker.data.local.entity.DoseEvent> = safeCall { dao.update(event); event }

    override suspend fun countTaken(medicationId: String, from: java.time.Instant, to: java.time.Instant): Result<Int> = safeCall { dao.countTaken(medicationId, from, to) }

    override suspend fun countMissed(medicationId: String, from: java.time.Instant, to: java.time.Instant): Result<Int> = safeCall { dao.countMissed(medicationId, from, to) }

    override suspend fun getAverageDeviation(medicationId: String, from: java.time.Instant, to: java.time.Instant): Result<Double> = safeCall { dao.getAverageDeviation(medicationId, from, to) ?: 0.0 }

    override suspend fun getRecentInjectionSites(medicationId: String, limit: Int): Result<List<com.trh.medtracker.data.local.entity.DoseEvent>> = safeCall { dao.getRecentInjectionSites(medicationId, limit) }

    override fun observeByMedicationId(medicationId: String): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.DoseEvent>>> =
        dao.getByMedicationId(medicationId).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeAdherenceStats(medicationId: String, from: java.time.Instant, to: java.time.Instant): kotlinx.coroutines.flow.Flow<Result<com.trh.medtracker.data.local.dao.AdherenceStats>> =
        dao.getAdherenceStats(medicationId, from, to).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeAllAdherenceStats(from: java.time.Instant, to: java.time.Instant): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.dao.MedicationAdherenceStats>>> =
        dao.getAllAdherenceStats(from, to).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class LabResultRepositoryImpl(
    private val dao: LabResultDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.LabResultRepository {

    override suspend fun getByMarker(marker: String): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getByMarker(marker).first() }

    override suspend fun getInRange(from: java.time.Instant, to: java.time.Instant): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getInRange(from, to) }

    override suspend fun getAll(): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getAll().first() }

    override suspend fun getAllMarkers(): Result<List<String>> = safeCall { dao.getAllMarkers() }

    override suspend fun getLatestByMarker(marker: String): Result<com.trh.medtracker.data.local.entity.LabResult?> = safeCall { dao.getLatestByMarker(marker) }

    override suspend fun getAbnormal(): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getAbnormal().first() }

    override suspend fun getCritical(): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getCritical().first() }

    override suspend fun getPendingOcrReview(): Result<List<com.trh.medtracker.data.local.entity.LabResult>> = safeCall { dao.getPendingOcrReview().first() }

    override suspend fun insert(result: com.trh.medtracker.data.local.entity.LabResult): Result<com.trh.medtracker.data.local.entity.LabResult> = safeCall { dao.insert(result); result }

    override suspend fun insertAll(results: List<com.trh.medtracker.data.local.entity.LabResult>): Result<Unit> = safeCall { dao.insertAll(results) }

    override suspend fun update(result: com.trh.medtracker.data.local.entity.LabResult): Result<com.trh.medtracker.data.local.entity.LabResult> = safeCall { dao.update(result); result }

    override suspend fun updateInterpretation(id: String, flag: com.trh.medtracker.data.local.entity.LabResult.LabFlag, interpretation: String?): Result<Unit> = safeCall { dao.updateInterpretation(id, flag, interpretation, java.time.Instant.now()) }

    override fun observeByMarker(marker: String): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.LabResult>>> =
        dao.getByMarker(marker).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeAll(): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.LabResult>>> =
        dao.getAll().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeAbnormal(): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.LabResult>>> =
        dao.getAbnormal().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeTrendData(marker: String, from: java.time.Instant, to: java.time.Instant): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.dao.LabTrendPoint>>> =
        dao.getTrendData(marker, from, to).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class ReferenceRangeRepositoryImpl(
    private val dao: ReferenceRangeDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.ReferenceRangeRepository {

    override suspend fun getByMarkerAndPopulation(marker: String, populationKey: String): Result<com.trh.medtracker.data.local.entity.ReferenceRange?> = safeCall { dao.getActiveByMarkerAndPopulation(marker, populationKey) }

    override suspend fun getByPopulation(populationKey: String): Result<List<com.trh.medtracker.data.local.entity.ReferenceRange>> = safeCall { dao.getByPopulation(populationKey).first() }

    override suspend fun getDefaults(): Result<List<com.trh.medtracker.data.local.entity.ReferenceRange>> = safeCall { dao.getDefaults().first() }

    override suspend fun getAllActive(): Result<List<com.trh.medtracker.data.local.entity.ReferenceRange>> = safeCall { dao.getAllActive().first() }

    override suspend fun getAllPopulationKeys(): Result<List<String>> = safeCall { dao.getAllPopulationKeys() }

    override suspend fun insert(range: com.trh.medtracker.data.local.entity.ReferenceRange): Result<com.trh.medtracker.data.local.entity.ReferenceRange> = safeCall { dao.insert(range); range }

    override suspend fun insertAll(ranges: List<com.trh.medtracker.data.local.entity.ReferenceRange>): Result<Unit> = safeCall { dao.insertAll(ranges) }

    override suspend fun upsertRange(range: com.trh.medtracker.data.local.entity.ReferenceRange): Result<Unit> = safeCall { dao.upsertRange(range) }

    override suspend fun upsertRanges(ranges: List<com.trh.medtracker.data.local.entity.ReferenceRange>): Result<Unit> = safeCall { dao.upsertRanges(ranges) }

    override fun observeByPopulation(populationKey: String): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.ReferenceRange>>> =
        dao.getByPopulation(populationKey).map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    override fun observeDefaults(): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.ReferenceRange>>> =
        dao.getDefaults().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class AlertRuleRepositoryImpl(
    private val dao: AlertRuleDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.AlertRuleRepository {

    override suspend fun getAllEnabled(): Result<List<com.trh.medtracker.data.local.entity.AlertRule>> = safeCall { dao.getAllEnabled().first() }

    override suspend fun getByTriggerType(type: com.trh.medtracker.data.local.entity.AlertRule.TriggerType): Result<List<com.trh.medtracker.data.local.entity.AlertRule>> = safeCall { dao.getByTriggerType(type).first() }

    override suspend fun insert(rule: com.trh.medtracker.data.local.entity.AlertRule): Result<com.trh.medtracker.data.local.entity.AlertRule> = safeCall { dao.insert(rule); rule }

    override suspend fun update(rule: com.trh.medtracker.data.local.entity.AlertRule): Result<com.trh.medtracker.data.local.entity.AlertRule> = safeCall { dao.update(rule); rule }

    override suspend fun delete(id: String): Result<Unit> = safeCall { dao.deleteById(id) }

    override suspend fun setEnabled(id: String, enabled: Boolean): Result<Unit> = safeCall { dao.setEnabled(id, enabled, java.time.Instant.now()) }

    override fun observeAllEnabled(): kotlinx.coroutines.flow.Flow<Result<List<com.trh.medtracker.data.local.entity.AlertRule>>> =
        dao.getAllEnabled().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class AppSettingsRepositoryImpl(
    private val dao: AppSettingsDao,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.AppSettingsRepository {

    override suspend fun get(): Result<AppSettings> = safeCall { dao.get() ?: AppSettings() }

    override suspend fun update(settings: AppSettings): Result<AppSettings> = safeCall { dao.update(settings); settings }

    override suspend fun updateTheme(theme: com.trh.medtracker.data.local.entity.AppTheme): Result<Unit> = safeCall { dao.updateTheme(theme, java.time.Instant.now()) }

    override suspend fun updateBiometricEnabled(enabled: Boolean): Result<Unit> = safeCall { dao.updateBiometricEnabled(enabled, java.time.Instant.now()) }

    override suspend fun updateDiscreteMode(enabled: Boolean, appName: String, iconName: String): Result<Unit> = safeCall { dao.updateDiscreteMode(enabled, appName, iconName, java.time.Instant.now()) }

    override suspend fun updateNotificationsEnabled(enabled: Boolean): Result<Unit> = safeCall { dao.updateNotificationsEnabled(enabled, java.time.Instant.now()) }

    override suspend fun updateQuietHours(enabled: Boolean, start: String, end: String): Result<Unit> = safeCall { dao.updateQuietHours(enabled, start, end, java.time.Instant.now()) }

    override suspend fun updateLocale(language: String, region: String): Result<Unit> = safeCall { dao.updateLocale(language, region, java.time.Instant.now()) }

    override fun observe(): kotlinx.coroutines.flow.Flow<Result<AppSettings>> =
        dao.observe().map { Result.Success(it) }.catch { emit(Result.Error(it.message ?: "Unknown error")) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}

class SyncRepositoryImpl(
    private val medicationRepository: RepositoryModels.MedicationRepository,
    private val doseScheduleRepository: RepositoryModels.DoseScheduleRepository,
    private val doseEventRepository: RepositoryModels.DoseEventRepository,
    private val labResultRepository: RepositoryModels.LabResultRepository,
    private val referenceRangeRepository: RepositoryModels.ReferenceRangeRepository,
    private val alertRuleRepository: RepositoryModels.AlertRuleRepository,
    private val githubRepository: GitHubRepository,
    private val ioDispatcher: CoroutineDispatcher
) : RepositoryModels.SyncRepository {

    override suspend fun syncAll(): Result<RepositoryModels.SyncResult> = safeCall {
        var totalSynced = 0
        var totalConflicts = 0

        // Sync medications
        val medsResult = medicationRepository.getPendingSync()
        if (medsResult is Result.Success) {
            for (med in medsResult.data) {
                // TODO: Push to backend
                medicationRepository.markSynced(med.id, "remote_${med.id}").getOrThrow()
                totalSynced++
            }
        }

        // Sync dose events
        // ... similar for other entities

        RepositoryModels.SyncResult(
            success = true,
            syncedCount = totalSynced,
            conflictCount = totalConflicts,
            errorMessage = null
        )
    }

    override suspend fun syncMedications(): Result<RepositoryModels.SyncResult> = safeCall {
        RepositoryModels.SyncResult(success = true, syncedCount = 0, conflictCount = 0, errorMessage = null)
    }

    override suspend fun syncDoseEvents(): Result<RepositoryModels.SyncResult> = safeCall {
        RepositoryModels.SyncResult(success = true, syncedCount = 0, conflictCount = 0, errorMessage = null)
    }

    override suspend fun syncLabResults(): Result<RepositoryModels.SyncResult> = safeCall {
        RepositoryModels.SyncResult(success = true, syncedCount = 0, conflictCount = 0, errorMessage = null)
    }

    override suspend fun pullReferenceRanges(): Result<RepositoryModels.SyncResult> = safeCall {
        val result = githubRepository.fetchReferenceRanges()
        return@safeCall when (result) {
            is Result.Success -> {
                referenceRangeRepository.upsertRanges(result.data).getOrThrow()
                RepositoryModels.SyncResult(success = true, syncedCount = result.data.size, conflictCount = 0, errorMessage = null)
            }
            is Result.Error -> RepositoryModels.SyncResult(success = false, syncedCount = 0, conflictCount = 0, errorMessage = result.message)
            is Result.Loading -> RepositoryModels.SyncResult(success = false, syncedCount = 0, conflictCount = 0, errorMessage = "Loading")
        }
    }

    override suspend fun pullAlertRules(): Result<RepositoryModels.SyncResult> = safeCall {
        val result = githubRepository.fetchAlertRules()
        return@safeCall when (result) {
            is Result.Success -> {
                for (rule in result.data) {
                    alertRuleRepository.insert(rule).getOrThrow()
                }
                RepositoryModels.SyncResult(success = true, syncedCount = result.data.size, conflictCount = 0, errorMessage = null)
            }
            is Result.Error -> RepositoryModels.SyncResult(success = false, syncedCount = 0, conflictCount = 0, errorMessage = result.message)
            is Result.Loading -> RepositoryModels.SyncResult(success = false, syncedCount = 0, conflictCount = 0, errorMessage = "Loading")
        }
    }

    override fun observeSyncStatus(): kotlinx.coroutines.flow.Flow<RepositoryModels.SyncStatus> =
        kotlinx.coroutines.flow.flow { emit(RepositoryModels.SyncStatus.IDLE) }

    private suspend fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.Success(withContext(ioDispatcher) { block() })
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown error", e)
    }
}