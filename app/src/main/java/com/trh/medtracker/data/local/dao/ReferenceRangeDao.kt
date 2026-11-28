package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.ReferenceRange
import com.trh.medtracker.data.local.entity.LabUnit
import kotlinx.coroutines.flow.Flow
import java.util.List

@Dao
interface ReferenceRangeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ranges: List<ReferenceRange>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(range: ReferenceRange): Long

    @Update
    suspend fun update(range: ReferenceRange): Int

    @Delete
    suspend fun delete(range: ReferenceRange)

    @Query("DELETE FROM reference_ranges WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("DELETE FROM reference_ranges WHERE marker = :marker AND populationKey = :populationKey")
    suspend fun deleteByMarkerAndPopulation(marker: String, populationKey: String): Int

    @Query("SELECT * FROM reference_ranges WHERE id = :id")
    suspend fun getById(id: String): ReferenceRange?

    @Query("SELECT * FROM reference_ranges WHERE marker = :marker AND populationKey = :populationKey AND isActive = 1 ORDER BY version DESC LIMIT 1")
    suspend fun getActiveByMarkerAndPopulation(marker: String, populationKey: String): ReferenceRange?

    @Query("SELECT * FROM reference_ranges WHERE marker = :marker AND isActive = 1 ORDER BY populationKey, version DESC")
    fun getByMarker(marker: String): Flow<List<ReferenceRange>>

    @Query("SELECT * FROM reference_ranges WHERE populationKey = :populationKey AND isActive = 1 ORDER BY marker ASC")
    fun getByPopulation(populationKey: String): Flow<List<ReferenceRange>>

    @Query("SELECT * FROM reference_ranges WHERE isActive = 1 AND isDefault = 1 ORDER BY marker ASC")
    fun getDefaults(): Flow<List<ReferenceRange>>

    @Query("SELECT * FROM reference_ranges WHERE source = :source AND isActive = 1 ORDER BY marker, populationKey")
    fun getBySource(source: ReferenceRange.RangeSource): Flow<List<ReferenceRange>>

    @Query("SELECT * FROM reference_ranges WHERE isActive = 1 ORDER BY marker, populationKey")
    fun getAllActive(): Flow<List<ReferenceRange>>

    @Query("SELECT DISTINCT populationKey FROM reference_ranges WHERE isActive = 1 ORDER BY populationKey")
    suspend fun getAllPopulationKeys(): List<String>

    @Query("SELECT DISTINCT marker FROM reference_ranges WHERE isActive = 1 ORDER BY marker")
    suspend fun getAllMarkers(): List<String>

    @Query("SELECT * FROM reference_ranges WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<ReferenceRange>>

    @Query("UPDATE reference_ranges SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE reference_ranges SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int

    @Transaction
    suspend fun upsertRange(range: ReferenceRange) {
        deleteByMarkerAndPopulation(range.marker, range.populationKey)
        insert(range)
    }

    @Transaction
    suspend fun upsertRanges(ranges: List<ReferenceRange>) {
        for (range in ranges) {
            deleteByMarkerAndPopulation(range.marker, range.populationKey)
        }
        insertAll(ranges)
    }
}