package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.Medication
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.List

@Dao
interface MedicationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medications: List<Medication>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medication: Medication): Long

    @Update
    suspend fun update(medication: Medication): Int

    @Delete
    suspend fun delete(medication: Medication)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("UPDATE medications SET deletedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Instant): Int

    @Query("SELECT * FROM medications WHERE id = :id AND deletedAt IS NULL")
    suspend fun getById(id: String): Medication?

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getByIdIncludingDeleted(id: String): Medication?

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL AND isActive = 1 ORDER BY createdAt DESC")
    fun getAllActive(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL AND isActive = 1 AND type = :type ORDER BY createdAt DESC")
    fun getByType(type: MedicationType): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL AND isActive = 1 AND currentStock <= lowStockThreshold AND lowStockThreshold > 0")
    fun getLowStock(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL AND isActive = 1 AND expirationDate IS NOT NULL AND expirationDate <= :threshold")
    fun getExpiringSoon(threshold: Instant): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL AND isActive = 1 AND (name LIKE :query OR genericName LIKE :query OR brandName LIKE :query) ORDER BY name ASC")
    fun search(query: String): Flow<List<Medication>>

    @Query("SELECT COUNT(*) FROM medications WHERE deletedAt IS NULL AND isActive = 1")
    suspend fun countActive(): Int

    @Query("SELECT * FROM medications WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<Medication>>

    @Query("UPDATE medications SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE medications SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int
}