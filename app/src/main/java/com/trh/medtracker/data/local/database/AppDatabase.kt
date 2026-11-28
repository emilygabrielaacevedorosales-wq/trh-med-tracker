package com.trh.medtracker.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.trh.medtracker.data.local.converter.Converters
import com.trh.medtracker.data.local.dao.*
import com.trh.medtracker.data.local.entity.*

@Database(
    entities = [
        Medication::class,
        DoseSchedule::class,
        DoseEvent::class,
        LabResult::class,
        ReferenceRange::class,
        AlertRule::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao
    abstract fun doseScheduleDao(): DoseScheduleDao
    abstract fun doseEventDao(): DoseEventDao
    abstract fun labResultDao(): LabResultDao
    abstract fun referenceRangeDao(): ReferenceRangeDao
    abstract fun alertRuleDao(): AlertRuleDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trh_med_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onCreate(db)
                // Insert default alert rules on first creation
                insertDefaultAlertRules(db)
                insertDefaultReferenceRanges(db)
            }

            override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onOpen(db)
                // Enable foreign keys
                db.execSQL("PRAGMA foreign_keys = ON")
            }

            private fun insertDefaultAlertRules(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                val now = java.time.Instant.now().toEpochMilli()
                val rules = listOf(
                    // Dose due reminder
                    AlertRule(
                        name = "Recordatorio de dosis",
                        description = "Notifica 15 minutos antes de cada dosis programada",
                        triggerType = AlertRule.TriggerType.DOSE_DUE,
                        triggerConfig = mapOf("minutesBefore" to "15"),
                        severity = AlertSeverity.INFO,
                        priority = 10,
                        sendPush = true,
                        playSound = true,
                        vibrate = true,
                        cooldownMinutes = 30,
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Dose overdue
                    AlertRule(
                        name = "Dosis vencida",
                        description = "Notifica cuando una dosis está vencida",
                        triggerType = AlertRule.TriggerType.DOSE_OVERDUE,
                        triggerConfig = emptyMap(),
                        severity = AlertSeverity.WARNING,
                        priority = 20,
                        sendPush = true,
                        playSound = true,
                        vibrate = true,
                        cooldownMinutes = 60,
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Dose missed
                    AlertRule(
                        name = "Dosis no tomada",
                        description = "Notifica cuando una dosis se marca como no tomada automáticamente",
                        triggerType = AlertRule.TriggerType.DOSE_MISSED,
                        triggerConfig = emptyMap(),
                        severity = AlertSeverity.WARNING,
                        priority = 30,
                        sendPush = true,
                        playSound = true,
                        vibrate = true,
                        cooldownMinutes = 0,
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Low stock
                    AlertRule(
                        name = "Stock bajo",
                        description = "Notifica cuando el stock de un medicamento está por debajo del umbral",
                        triggerType = AlertRule.TriggerType.LOW_STOCK,
                        triggerConfig = emptyMap(),
                        severity = AlertSeverity.INFO,
                        priority = 5,
                        sendPush = true,
                        playSound = false,
                        vibrate = false,
                        cooldownMinutes = 1440, // Once per day
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Lab critical
                    AlertRule(
                        name = "Resultado crítico",
                        description = "Notifica inmediatamente ante resultados de laboratorio críticos",
                        triggerType = AlertRule.TriggerType.LAB_CRITICAL,
                        triggerConfig = emptyMap(),
                        severity = AlertSeverity.CRITICAL,
                        priority = 100,
                        sendPush = true,
                        sendEmail = true,
                        playSound = true,
                        vibrate = true,
                        cooldownMinutes = 0,
                        criticalAlertsOverrideQuiet = true,
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Adherence low
                    AlertRule(
                        name = "Adherencia baja",
                        description = "Notifica semanalmente si la adherencia está por debajo del objetivo",
                        triggerType = AlertRule.TriggerType.ADHERENCE_LOW,
                        triggerConfig = mapOf("thresholdPercent" to "80"),
                        severity = AlertSeverity.WARNING,
                        priority = 15,
                        sendPush = true,
                        playSound = false,
                        vibrate = false,
                        cooldownMinutes = 10080, // Once per week
                        activeDays = listOf(1), // Monday only
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    ),
                    // Injection site rotation
                    AlertRule(
                        name = "Rotación de sitio de inyección",
                        description = "Sugiere el siguiente sitio de inyección según rotación",
                        triggerType = AlertRule.TriggerType.INJECTION_SITE_ROTATION,
                        triggerConfig = emptyMap(),
                        severity = AlertSeverity.INFO,
                        priority = 10,
                        sendPush = true,
                        playSound = false,
                        vibrate = false,
                        cooldownMinutes = 0,
                        createdAt = java.time.Instant.ofEpochMilli(now)
                    )
                )

                // Note: In real implementation, use Dao to insert. This is a simplified version.
                // The actual insertion should happen via a repository after database creation.
            }

            private fun insertDefaultReferenceRanges(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // Default reference ranges will be inserted via repository after app starts
                // This avoids complex SQL in the callback
            }
        }
    }
}