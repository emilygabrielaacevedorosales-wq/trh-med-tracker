package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.MedicationType
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.List

@Dao
interface DoseScheduleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<DoseSchedule>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: DoseSchedule): Long

    @Update
    suspend fun update(schedule: DoseSchedule): Int

    @Delete
    suspend fun delete(schedule: DoseSchedule)

    @Query("DELETE FROM dose_schedules WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("DELETE FROM dose_schedules WHERE medicationId = :medicationId")
    suspend fun deleteByMedicationId(medicationId: String): Int

    @Query("DELETE FROM dose_schedules WHERE medicationId = :medicationId AND scheduledTime >= :from")
    suspend fun deleteFutureByMedicationId(medicationId: String, from: Instant): Int

    @Query("SELECT * FROM dose_schedules WHERE id = :id")
    suspend fun getById(id: String): DoseSchedule?

    @Query("SELECT * FROM dose_schedules WHERE medicationId = :medicationId ORDER BY scheduledTime ASC")
    fun getByMedicationId(medicationId: String): Flow<List<DoseSchedule>>

    @Query("SELECT * FROM dose_schedules WHERE medicationId = :medicationId AND scheduledTime >= :from AND scheduledTime <= :to ORDER BY scheduledTime ASC")
    suspend fun getByMedicationIdInRange(medicationId: String, from: Instant, to: Instant): List<DoseSchedule>

    @Query("SELECT * FROM dose_schedules WHERE scheduledTime >= :from AND scheduledTime <= :to ORDER BY scheduledTime ASC")
    suspend fun getInRange(from: Instant, to: Instant): List<DoseSchedule>

    @Query("SELECT * FROM dose_schedules WHERE scheduledTime >= :from AND scheduledTime <= :to AND status = 'PENDING' ORDER BY scheduledTime ASC")
    fun getPendingInRange(from: Instant, to: Instant): Flow<List<DoseSchedule>>

    @Query("SELECT * FROM dose_schedules WHERE status = 'PENDING' AND windowStart <= :now AND windowEnd >= :now ORDER BY windowStart ASC")
    fun getCurrentlyDue(now: Instant): Flow<List<DoseSchedule>>

    @Query("SELECT * FROM dose_schedules WHERE status = 'PENDING' AND windowEnd < :now ORDER BY windowEnd ASC")
    fun getOverdue(now: Instant): Flow<List<DoseSchedule>>

    @Query("SELECT * FROM dose_schedules WHERE status = 'PENDING' AND windowStart > :now ORDER BY windowStart ASC LIMIT :limit")
    fun getUpcoming(now: Instant, limit: Int): Flow<List<DoseSchedule>>

    @Query("SELECT * FROM dose_schedules WHERE medicationId = :medicationId AND status = 'PENDING' AND scheduledTime > :now ORDER BY scheduledTime ASC LIMIT 1")
    suspend fun getNextDose(medicationId: String, now: Instant): DoseSchedule?

    @Query("SELECT * FROM dose_schedules WHERE status IN ('PENDING', 'TAKEN', 'PARTIAL') AND scheduledTime >= :from AND scheduledTime <= :to ORDER BY scheduledTime ASC")
    suspend fun getTakenInRange(from: Instant, to: Instant): List<DoseSchedule>

    @Query("SELECT COUNT(*) FROM dose_schedules WHERE medicationId = :medicationId AND status = 'TAKEN' AND scheduledTime >= :from AND scheduledTime <= :to")
    suspend fun countTaken(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT COUNT(*) FROM dose_schedules WHERE medicationId = :medicationId AND status IN ('TAKEN', 'PARTIAL') AND scheduledTime >= :from AND scheduledTime <= :to")
    suspend fun countTakenOrPartial(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT COUNT(*) FROM dose_schedules WHERE medicationId = :medicationId AND scheduledTime >= :from AND scheduledTime <= :to")
    suspend fun countScheduled(medicationId: String, from: Instant, to: Instant): Int

    @Query("SELECT * FROM dose_schedules WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<DoseSchedule>>

    @Query("UPDATE dose_schedules SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE dose_schedules SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int

    @Query("UPDATE dose_schedules SET status = :status, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun updateStatus(id: String, status: DoseStatus, now: Instant): Int

    @Query("UPDATE dose_schedules SET status = 'MISSED', updatedAt = :now, syncStatus = 'PENDING' WHERE status = 'PENDING' AND windowEnd < :now")
    suspend fun autoMarkMissed(now: Instant): Int

    @RawQuery(observedEntities = [DoseSchedule::class])
    fun getUpcomingWithMedication(now: Instant, limit: Int): Flow<List<DoseScheduleWithMedication>>

    @RawQuery(observedEntities = [DoseSchedule::class])
    fun getTodaySchedule(): Flow<List<DoseScheduleWithMedication>>
}

data class DoseScheduleWithMedication(
    @Embedded val schedule: DoseSchedule,
    @Relation(
        parentColumn = "medicationId",
        entityColumn = "id"
    ) val medication: Medication
)