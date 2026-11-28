package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.LabResult
import com.trh.medtracker.data.local.entity.LabUnit
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.List

@Dao
interface LabResultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<LabResult>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: LabResult): Long

    @Update
    suspend fun update(result: LabResult): Int

    @Delete
    suspend fun delete(result: LabResult)

    @Query("DELETE FROM lab_results WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM lab_results WHERE id = :id")
    suspend fun getById(id: String): LabResult?

    @Query("SELECT * FROM lab_results WHERE marker = :marker ORDER BY testDate DESC")
    fun getByMarker(marker: String): Flow<List<LabResult>>

    @Query("SELECT * FROM lab_results WHERE marker = :marker AND testDate >= :from AND testDate <= :to ORDER BY testDate ASC")
    suspend fun getByMarkerInRange(marker: String, from: Instant, to: Instant): List<LabResult>

    @Query("SELECT * FROM lab_results WHERE testDate >= :from AND testDate <= :to ORDER BY testDate DESC")
    suspend fun getInRange(from: Instant, to: Instant): List<LabResult>

    @Query("SELECT * FROM lab_results ORDER BY testDate DESC")
    fun getAll(): Flow<List<LabResult>>

    @Query("SELECT DISTINCT marker FROM lab_results ORDER BY marker ASC")
    suspend fun getAllMarkers(): List<String>

    @Query("SELECT * FROM lab_results WHERE marker = :marker ORDER BY testDate DESC LIMIT 1")
    suspend fun getLatestByMarker(marker: String): LabResult?

    @Query("SELECT * FROM lab_results WHERE flag IN ('HIGH', 'CRITICAL_HIGH', 'LOW', 'CRITICAL_LOW') ORDER BY testDate DESC")
    fun getAbnormal(): Flow<List<LabResult>>

    @Query("SELECT * FROM lab_results WHERE flag IN ('CRITICAL_HIGH', 'CRITICAL_LOW') ORDER BY testDate DESC")
    fun getCritical(): Flow<List<LabResult>>

    @Query("SELECT * FROM lab_results WHERE source = 'OCR' AND syncStatus = 'PENDING'")
    fun getPendingOcrReview(): Flow<List<LabResult>>

    @Query("SELECT * FROM lab_results WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<LabResult>>

    @Query("UPDATE lab_results SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE lab_results SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int

    @Query("UPDATE lab_results SET flag = :flag, interpretation = :interpretation, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun updateInterpretation(id: String, flag: LabResult.LabFlag, interpretation: String?, now: Instant): Int

    @RawQuery(observedEntities = [LabResult::class])
    fun getTrendData(marker: String, from: Instant, to: Instant): Flow<List<LabTrendPoint>>

    @RawQuery(observedEntities = [LabResult::class])
    fun getComparisonData(marker: String, referenceRangeId: String): Flow<LabComparisonResult>
}

data class LabTrendPoint(
    val testDate: Instant,
    val value: Double,
    val unit: LabUnit,
    val flag: LabResult.LabFlag,
    val referenceMin: Double?,
    val referenceMax: Double?,
    val optimalMin: Double?,
    val optimalMax: Double?
)

data class LabComparisonResult(
    val latestValue: Double?,
    val latestUnit: LabUnit?,
    val latestFlag: LabResult.LabFlag?,
    val referenceMin: Double?,
    val referenceMax: Double?,
    val referenceUnit: LabUnit?,
    val isImproving: Boolean?,
    val changePercent: Double?
)