package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.DoseEvent
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.Medication
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.List

@Dao
interface DoseEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<DoseEvent>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: DoseEvent): Long

    @Update
    suspend fun update(event: DoseEvent): Int

    @Delete
    suspend fun delete(event: DoseEvent)

    @Query("DELETE FROM dose_events WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM dose_events WHERE id = :id")
    suspend fun getById(id: String): DoseEvent?

    @Query("SELECT * FROM dose_events WHERE medicationId = :medicationId ORDER BY takenAt DESC")
    fun getByMedicationId(medicationId: String): Flow<List<DoseEvent>>

    @Query("SELECT * FROM dose_events WHERE medicationId = :medicationId AND takenAt >= :from AND takenAt <= :to ORDER BY takenAt DESC")
    suspend fun getByMedicationIdInRange(medicationId: String, from: Instant, to: Instant): List<DoseEvent>

    @Query("SELECT * FROM dose_events WHERE scheduleId = :scheduleId")
    suspend fun getByScheduleId(scheduleId: String): DoseEvent?

    @Query("SELECT * FROM dose_events WHERE takenAt >= :from AND takenAt <= :to ORDER BY takenAt DESC")
    suspend fun getInRange(from: Instant, to: Instant): List<DoseEvent>

    @Query("SELECT * FROM dose_events WHERE takenAt >= :from AND takenAt <= :to AND status = 'TAKEN' ORDER BY takenAt ASC")
    suspend fun getTakenInRange(from: Instant, to: Instant): List<DoseEvent>

    @Query("SELECT * FROM dose_events WHERE injectionSite IS NOT NULL ORDER BY takenAt DESC")
    fun getWithInjectionSite(): Flow<List<DoseEvent>>

    @Query("SELECT * FROM dose_events WHERE medicationId = :medicationId AND injectionSite IS NOT NULL ORDER BY takenAt DESC LIMIT :limit")
    suspend fun getRecentInjectionSites(medicationId: String, limit: Int): List<DoseEvent>

    @Query("SELECT COUNT(*) FROM dose_events WHERE medicationId = :medicationId AND status = 'TAKEN' AND takenAt >= :from AND takenAt <= :to")
    suspend fun countTaken(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT COUNT(*) FROM dose_events WHERE medicationId = :medicationId AND status IN ('TAKEN', 'PARTIAL') AND takenAt >= :from AND takenAt <= :to")
    suspend fun countTakenOrPartial(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT COUNT(*) FROM dose_events WHERE medicationId = :medicationId AND status = 'MISSED' AND takenAt >= :from AND takenAt <= :to")
    suspend fun countMissed(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT AVG(deviationMinutes) FROM dose_events WHERE medicationId = :medicationId AND status = 'TAKEN' AND takenAt >= :from AND takenAt <= :to")
    suspend fun getAverageDeviation(medicationId: String, from: Instant, to: Instant): Double?

    @Query("SELECT * FROM dose_events WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<DoseEvent>>

    @Query("UPDATE dose_events SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE dose_events SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int

    @RawQuery(observedEntities = [DoseEvent::class])
    fun getAdherenceStats(medicationId: String, from: Instant, to: Instant): Flow<AdherenceStats>

    @RawQuery(observedEntities = [DoseEvent::class])
    fun getAllAdherenceStats(from: Instant, to: Instant): Flow<List<MedicationAdherenceStats>>
}

data class AdherenceStats(
    val totalScheduled: Int,
    val totalTaken: Int,
    val totalMissed: Int,
    val totalSkipped: Int,
    val totalPartial: Int,
    val adherenceRate: Double,        // 0.0 - 1.0
    val onTimeRate: Double,           // 0.0 - 1.0
    val averageDeviationMinutes: Double
)

data class MedicationAdherenceStats(
    val medicationId: String,
    val medicationName: String,
    val medicationType: String,
    val totalScheduled: Int,
    val totalTaken: Int,
    val adherenceRate: Double,
    val onTimeRate: Double
)