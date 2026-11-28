package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "dose_schedules",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("medicationId"),
        Index("scheduledTime"),
        Index("status")
    ]
)
// @Serializable
data class DoseSchedule(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val medicationId: String,

    val scheduledTime: Instant,
    val windowStart: Instant,       // Earliest time to take (for reminders)
    val windowEnd: Instant,         // Latest time to take (auto-skip after this)

    val status: DoseStatus = DoseStatus.PENDING,

    val doseAmount: Double,         // Can override medication default
    val doseUnit: String,

    // For injectables - planned site
    val plannedSite: InjectionSite? = null,

    // Recurrence
    val isRecurring: Boolean = true,
    val recurrenceRule: String? = null,  // RFC 5545 RRULE

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null
) {
    val isInWindow: Boolean
        get() = Instant.now() >= windowStart && Instant.now() <= windowEnd

    val isPastWindow: Boolean
        get() = Instant.now() > windowEnd

    val isUpcoming: Boolean
        get() = Instant.now() < windowStart

    val timeUntilWindow: Long
        get() = if (isUpcoming) windowStart.toEpochMilli() - Instant.now().toEpochMilli() else 0

    val timeUntilEnd: Long
        get() = if (isInWindow) windowEnd.toEpochMilli() - Instant.now().toEpochMilli() else 0

    val isOverdue: Boolean
        get() = Instant.now() > windowEnd && status == DoseStatus.PENDING

    fun copyAsTaken(
        actualTime: Instant = Instant.now(),
        actualSite: InjectionSite? = null,
        actualAmount: Double? = null
    ): DoseSchedule {
        return copy(
            status = DoseStatus.TAKEN,
            updatedAt = actualTime,
            syncStatus = SyncStatus.PENDING
        )
    }

    fun copyAsMissed(): DoseSchedule {
        return copy(
            status = DoseStatus.MISSED,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }

    fun copyAsSkipped(): DoseSchedule {
        return copy(
            status = DoseStatus.SKIPPED,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }

    fun copyWithStatus(newStatus: DoseStatus): DoseSchedule {
        return copy(
            status = newStatus,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }
}