package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(tableName = "medications")
// // @Serializable  // Temporarily disabled for kapt compatibility
data class Medication(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val genericName: String? = null,
    val brandName: String? = null,

    val type: MedicationType,

    val strength: Double,           // e.g., 1.0, 2.0, 50.0
    val strengthUnit: String,       // e.g., "mg", "mcg", "mg/mL"

    val route: Route,

    val manufacturer: String? = null,
    val batchNumber: String? = null,
    val expirationDate: Instant? = null,

    // Dosing configuration
    val doseAmount: Double,         // e.g., 1.0, 2.0, 0.5
    val doseUnit: String,           // e.g., "mg", "mL", "patch", "pump"

    val frequencyUnit: FrequencyUnit,
    val frequencyValue: Int = 1,    // For EVERY_X_DAYS or CUSTOM

    val timeOfDay: String,          // HH:mm format (24h) - can be multiple comma-separated
    val withFood: Boolean = false,
    val instructions: String? = null,

    // Injection site rotation (for injectables)
    val requiresSiteRotation: Boolean = false,
    // val allowedSites: List<InjectionSite> = emptyList(),

    // Tracking
    val startDate: Instant,
    val endDate: Instant? = null,
    val isActive: Boolean = true,
    val isPrn: Boolean = false,     // As needed

    // Inventory
    val currentStock: Int = 0,
    val lowStockThreshold: Int = 5,
    val refillReminderDays: Int = 14,

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val deletedAt: Instant? = null,

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,

    // Custom fields (JSON)
    // val customFields: Map<String, String> = emptyMap()
) {
    companion object {
        fun create(
            name: String,
            type: MedicationType,
            strength: Double,
            strengthUnit: String,
            route: Route,
            doseAmount: Double,
            doseUnit: String,
            frequencyUnit: FrequencyUnit,
            timeOfDay: String,
            startDate: Instant
        ): Medication {
            return Medication(
                name = name,
                type = type,
                strength = strength,
                strengthUnit = strengthUnit,
                route = route,
                doseAmount = doseAmount,
                doseUnit = doseUnit,
                frequencyUnit = frequencyUnit,
                timeOfDay = timeOfDay,
                startDate = startDate
            )
        }
    }

    val displayStrength: String
        get() = "$strength $strengthUnit"

    val displayDose: String
        get() = "$doseAmount $doseUnit"

    val isInjectable: Boolean
        get() = route in setOf(Route.INJECTION_IM, Route.INJECTION_SC, Route.SUBCUTANEOUS_IMPLANT)

    val isTransdermal: Boolean
        get() = route in setOf(Route.TRANSDERMAL_PATCH, Route.TRANSDERMAL_GEL)

    val timesOfDay: List<String>
        get() = timeOfDay.split(",").map { it.trim() }.filter { it.isNotBlank() }

    fun copyWithUpdatedStock(newStock: Int): Medication {
        return copy(
            currentStock = newStock,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }

    fun copyAsTaken(): Medication {
        return copy(
            currentStock = maxOf(0, currentStock - 1),
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }
}