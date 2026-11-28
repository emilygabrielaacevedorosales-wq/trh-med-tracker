package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "alert_rules",
    indices = [
        Index("triggerType"),
        Index("isEnabled"),
        Index("priority")
    ]
)
// @Serializable
data class AlertRule(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val description: String,

    val triggerType: TriggerType,

    // Trigger configuration (JSON)
    val triggerConfig: Map<String, String> = emptyMap(),

    val severity: AlertSeverity,

    val isEnabled: Boolean = true,
    val priority: Int = 0,            // Higher = more important

    // Notification channels
    val sendPush: Boolean = true,
    val sendEmail: Boolean = false,
    val sendSms: Boolean = false,
    val playSound: Boolean = true,
    val vibrate: Boolean = true,

    // Throttling
    val cooldownMinutes: Int = 60,    // Minimum time between same alert
    val maxPerDay: Int = 10,

    // Conditions
    val activeDays: List<Int> = listOf(1,2,3,4,5,6,7),  // 1=Mon ... 7=Sun
    val activeHoursStart: Int? = null,  // 0-23, null = all day
    val activeHoursEnd: Int? = null,

    // Target
    val targetMedicationIds: List<String> = emptyList(),  // Empty = all
    val targetMarker: String? = null,                     // For lab alerts

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val createdBy: String = "system",   // userId or "system"

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null
) {
    enum class TriggerType(val displayName: String, val category: String) {
        DOSE_DUE("Dosis programada", "adherence"),
        DOSE_OVERDUE("Dosis vencida", "adherence"),
        DOSE_MISSED("Dosis no tomada", "adherence"),
        LOW_STOCK("Stock bajo", "inventory"),
        EXPIRING_SOON("Próximo a expirar", "inventory"),
        LAB_ABNORMAL("Resultado anormal", "labs"),
        LAB_CRITICAL("Resultado crítico", "labs"),
        LAB_OVERDUE("Análisis vencido", "labs"),
        ADHERENCE_LOW("Adherencia baja", "adherence"),
        INJECTION_SITE_ROTATION("Rotación de sitio", "safety"),
        APPOINTMENT_REMINDER("Cita médica", "appointments"),
        CUSTOM("Personalizada", "custom")
    }

    fun shouldTrigger(now: Instant = Instant.now()): Boolean {
        if (!isEnabled) return false

        // Check active days
        val dayOfWeek = now.atZone(java.time.ZoneId.systemDefault()).dayOfWeek.value
        if (dayOfWeek !in activeDays) return false

        // Check active hours
        val hour = now.atZone(java.time.ZoneId.systemDefault()).hour
        if (activeHoursStart != null && hour < activeHoursStart!!) return false
        if (activeHoursEnd != null && hour >= activeHoursEnd!!) return false

        return true
    }

    fun matchesMedication(medicationId: String): Boolean {
        return targetMedicationIds.isEmpty() || medicationId in targetMedicationIds
    }

    fun matchesMarker(marker: String): Boolean {
        return targetMarker == null || targetMarker == marker
    }
}