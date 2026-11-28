package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.AlertRule
import com.trh.medtracker.data.local.entity.AlertSeverity
import kotlinx.coroutines.flow.Flow
import java.util.List

@Dao
interface AlertRuleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<AlertRule>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: AlertRule): Long

    @Update
    suspend fun update(rule: AlertRule): Int

    @Delete
    suspend fun delete(rule: AlertRule)

    @Query("DELETE FROM alert_rules WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM alert_rules WHERE id = :id")
    suspend fun getById(id: String): AlertRule?

    @Query("SELECT * FROM alert_rules WHERE isEnabled = 1 ORDER BY priority DESC, createdAt ASC")
    fun getAllEnabled(): Flow<List<AlertRule>>

    @Query("SELECT * FROM alert_rules ORDER BY priority DESC, createdAt ASC")
    fun getAll(): Flow<List<AlertRule>>

    @Query("SELECT * FROM alert_rules WHERE triggerType = :type AND isEnabled = 1 ORDER BY priority DESC")
    fun getByTriggerType(type: AlertRule.TriggerType): Flow<List<AlertRule>>

    @Query("SELECT * FROM alert_rules WHERE severity = :severity AND isEnabled = 1 ORDER BY priority DESC")
    fun getBySeverity(severity: AlertSeverity): Flow<List<AlertRule>>

    @Query("SELECT * FROM alert_rules WHERE syncStatus = 'PENDING' OR syncStatus = 'CONFLICT'")
    fun getPendingSync(): Flow<List<AlertRule>>

    @Query("UPDATE alert_rules SET syncStatus = 'SYNCED', remoteId = :remoteId WHERE id = :id")
    suspend fun markSynced(id: String, remoteId: String): Int

    @Query("UPDATE alert_rules SET syncStatus = 'CONFLICT' WHERE id = :id")
    suspend fun markConflict(id: String): Int

    @Query("UPDATE alert_rules SET isEnabled = :enabled, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean, now: java.time.Instant): Int
}