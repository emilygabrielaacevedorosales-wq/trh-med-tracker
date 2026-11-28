package com.trh.medtracker.data.local.dao

import androidx.room.*
import com.trh.medtracker.data.local.entity.AppSettings
import com.trh.medtracker.data.local.entity.AppTheme
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: AppSettings)

    @Update
    suspend fun update(settings: AppSettings): Int

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun get(): AppSettings?

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observe(): Flow<AppSettings>

    @Query("UPDATE app_settings SET theme = :theme, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateTheme(theme: AppTheme, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET biometricEnabled = :enabled, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateBiometricEnabled(enabled: Boolean, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET discreteModeEnabled = :enabled, discreteAppName = :appName, discreteIconName = :iconName, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateDiscreteMode(enabled: Boolean, appName: String, iconName: String, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET notificationsEnabled = :enabled, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateNotificationsEnabled(enabled: Boolean, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET quietHoursEnabled = :enabled, quietHoursStart = :start, quietHoursEnd = :end, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateQuietHours(enabled: Boolean, start: String, end: String, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET language = :language, region = :region, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateLocale(language: String, region: String, now: java.time.Instant): Int

    @Query("UPDATE app_settings SET debugMode = :enabled, updatedAt = :now, version = version + 1 WHERE id = 1")
    suspend fun updateDebugMode(enabled: Boolean, now: java.time.Instant): Int
}