package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant

@Entity(tableName = "app_settings")
// @Serializable
data class AppSettings(
    @PrimaryKey
    val id: Int = 1,  // Singleton

    // Appearance
    val theme: AppTheme = AppTheme.SYSTEM,
    val useMaterialYou: Boolean = true,
    val fontScale: Float = 1.0f,
    val compactMode: Boolean = false,

    // Notifications
    val notificationsEnabled: Boolean = true,
    val defaultNotificationTiming: NotificationTiming = NotificationTiming.MIN_15,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStart: String = "22:00",  // HH:mm
    val quietHoursEnd: String = "07:00",
    val criticalAlertsOverrideQuiet: Boolean = true,

    // Dose reminders
    val doseReminderSound: String? = null,
    val doseReminderVibration: Boolean = true,
    val snoozeDurationMinutes: Int = 10,
    val maxSnoozeCount: Int = 3,

    // Adherence
    val adherenceWindowMinutes: Int = 60,     // ± window for "on time"
    val autoSkipAfterMinutes: Int = 240,      // Auto-mark as missed after window
    val showAdherenceScore: Boolean = true,
    val adherenceGoalPercent: Int = 90,

    // Privacy & Security
    val biometricEnabled: Boolean = false,
    val biometricTimeoutMinutes: Int = 5,
    val discreteModeEnabled: Boolean = false,
    val discreteAppName: String = "Health Tracker",
    val discreteIconName: String = "ic_discrete",
    val lockOnBackground: Boolean = true,
    val encryptLocalData: Boolean = true,
    val autoBackupEnabled: Boolean = false,
    val backupEncryptionPassword: String? = null,

    // Data & Sync
    val syncEnabled: Boolean = true,
    val syncFrequencyHours: Int = 24,
    val syncOnWifiOnly: Boolean = true,
    val shareAnalytics: Boolean = false,
    val shareCrashReports: Boolean = true,

    // Lab tracking
    val defaultLabUnitSystem: UnitSystem = UnitSystem.METRIC,
    val autoInterpretLabs: Boolean = true,
    val labReminderDays: Int = 90,

    // Injection sites
    val enforceSiteRotation: Boolean = true,
    val siteCooldownDays: Int = 7,
    val showSitePainTracking: Boolean = true,

    // Export
    val exportFormat: ExportFormat = ExportFormat.PDF,
    val exportIncludePhotos: Boolean = false,
    val exportEncrypt: Boolean = true,

    // Language & Region
    val language: String = "es",      // ISO 639-1
    val region: String = "ES",        // ISO 3166-1 alpha-2
    val dateFormat: String = "dd/MM/yyyy",
    val timeFormat: String = "HH:mm",
    val firstDayOfWeek: Int = 1,      // 1=Monday, 7=Sunday

    // Advanced
    val debugMode: Boolean = false,
    val showExperimentalFeatures: Boolean = false,
    val logLevel: LogLevel = LogLevel.INFO,

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val version: Int = 1
) {
    enum class UnitSystem(val displayName: String) {
        METRIC("Métrico (SI)"),
        US("US Customary"),
        MIXED("Mixto")
    }

    enum class ExportFormat(val displayName: String, val extension: String) {
        PDF("PDF", "pdf"),
        CSV("CSV", "csv"),
        JSON("JSON", "json"),
        EXCEL("Excel", "xlsx")
    }

    enum class LogLevel(val displayName: String) {
        VERBOSE("Verbose"),
        DEBUG("Debug"),
        INFO("Info"),
        WARN("Warning"),
        ERROR("Error"),
        NONE("Ninguno")
    }

    fun copyWithUpdatedTheme(newTheme: AppTheme): AppSettings {
        return copy(theme = newTheme, updatedAt = Instant.now(), version = version + 1)
    }

    fun copyWithBiometric(enabled: Boolean): AppSettings {
        return copy(biometricEnabled = enabled, updatedAt = Instant.now(), version = version + 1)
    }

    fun copyWithDiscreteMode(enabled: Boolean, appName: String? = null, iconName: String? = null): AppSettings {
        return copy(
            discreteModeEnabled = enabled,
            discreteAppName = appName ?: discreteAppName,
            discreteIconName = iconName ?: discreteIconName,
            updatedAt = Instant.now(),
            version = version + 1
        )
    }
}