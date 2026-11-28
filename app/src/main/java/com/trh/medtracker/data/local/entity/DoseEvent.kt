package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "dose_events",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DoseSchedule::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("medicationId"),
        Index("scheduleId"),
        Index("takenAt"),
        Index("syncStatus")
    ]
)
// @Serializable
data class DoseEvent(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val medicationId: String,
    val scheduleId: String? = null,  // Null for PRN doses

    val takenAt: Instant,
    val scheduledAt: Instant? = null,  // What time it was supposed to be taken

    val doseAmount: Double,
    val doseUnit: String,

    val status: DoseStatus,

    // Injection site (for injectables)
    val injectionSite: InjectionSite? = null,
    val sitePainLevel: Int? = null,       // 0-10 scale
    val siteReaction: String? = null,     // Notes about reaction

    // Context
    val withFood: Boolean = false,
    val notes: String? = null,
    val moodBefore: Int? = null,          // 1-5 scale
    val moodAfter: Int? = null,           // 1-5 scale

    // Adherence calculation
    val deviationMinutes: Long = 0,       // Positive = late, negative = early

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,

    // Source
    val source: EventSource = EventSource.MANUAL
) {
    enum class EventSource(val displayName: String) {
        MANUAL("Manual"),
        NOTIFICATION("Notificación"),
        WIDGET("Widget"),
        WEAR("Reloj"),
        VOICE("Voz"),
        IMPORT("Importación")
    }

    val isOnTime: Boolean
        get() = abs(deviationMinutes) <= 30

    val isEarly: Boolean
        get() = deviationMinutes < -30

    val isLate: Boolean
        get() = deviationMinutes > 30

    val adherenceScore: Double
        get() = when {
            status == DoseStatus.TAKEN && isOnTime -> 1.0
            status == DoseStatus.TAKEN && isEarly -> 0.8
            status == DoseStatus.TAKEN && isLate -> 0.6
            status == DoseStatus.PARTIAL -> 0.5
            status == DoseStatus.SKIPPED -> 0.0
            else -> 0.0
        }

    fun copyWithNotes(newNotes: String?): DoseEvent {
        return copy(
            notes = newNotes,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }

    fun copyWithSite(site: InjectionSite, painLevel: Int? = null): DoseEvent {
        return copy(
            injectionSite = site,
            sitePainLevel = painLevel,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }
}