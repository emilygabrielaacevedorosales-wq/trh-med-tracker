package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "lab_results",
    foreignKeys = [
        ForeignKey(
            entity = ReferenceRange::class,
            parentColumns = ["id"],
            childColumns = ["referenceRangeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("referenceRangeId"),
        Index("testDate"),
        Index("marker"),
        Index("syncStatus")
    ]
)
// @Serializable
data class LabResult(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val marker: String,               // e.g., "Estradiol", "Testosterone", "SHBG"
    val displayName: String,          // User-friendly name
    val value: Double,                // Numeric value
    val unit: LabUnit,

    val testDate: Instant,
    val labName: String? = null,      // e.g., "LabCorp", "Quest", "Hospital"
    val reportId: String? = null,     // Lab report identifier

    // Reference range at time of test (snapshot)
    val referenceRangeId: String? = null,
    val refMin: Double? = null,
    val refMax: Double? = null,
    val refUnit: LabUnit? = null,
    val refPopulation: String? = null, // e.g., "Female, 20-40", "Male, Tanner Stage 5"

    // Interpretation
    val flag: LabFlag = LabFlag.NORMAL,
    val interpretation: String? = null,  // e.g., "Suppressed", "Therapeutic range"

    // Context
    val cycleDay: Int? = null,        // Day of cycle if applicable
    val timeOfDay: String? = null,    // HH:mm when drawn
    val fasting: Boolean = false,
    val notes: String? = null,

    // Medications at time of test (snapshot)
    val activeMedications: List<String> = emptyList(),  // Medication IDs

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,

    // Source
    val source: ResultSource = ResultSource.MANUAL
) {
    enum class LabFlag(val displayName: String, val colorRes: Int) {
        LOW("Bajo", 0xFF2196F3),           // Blue
        NORMAL("Normal", 0xFF4CAF50),      // Green
        HIGH("Alto", 0xFFFF9800),          // Amber
        CRITICAL_LOW("Crítico bajo", 0xFFF44336),  // Red
        CRITICAL_HIGH("Crítico alto", 0xFFB71C1C)  // Dark Red
    }

    enum class ResultSource(val displayName: String) {
        MANUAL("Entrada manual"),
        OCR("OCR desde foto"),
        CSV_IMPORT("Importación CSV"),
        HL7_FHIR("HL7/FHIR"),
        APPLE_HEALTH("Apple Health"),
        GOOGLE_FIT("Google Fit")
    }

    val isAbnormal: Boolean
        get() = flag != LabFlag.NORMAL

    val isCritical: Boolean
        get() = flag in setOf(LabFlag.CRITICAL_LOW, LabFlag.CRITICAL_HIGH)

    val displayValue: String
        get() = String.format("%.2f %s", value, unit.symbol)

    val displayReferenceRange: String?
        get() = if (refMin != null && refMax != null) {
            "${refMin?.let { String.format("%.2f", it) }} - ${refMax?.let { String.format("%.2f", it) }} ${refUnit?.symbol ?: unit.symbol}"
        } else null

    val normalizedValue: Double?
        get() = if (refUnit != null && refUnit != unit) {
            convertUnit(value, unit, refUnit!!)
        } else {
            value
        }

    private fun convertUnit(value: Double, from: LabUnit, to: LabUnit): Double {
        // Simplified conversion - in production use a proper unit conversion library
        return when {
            from == LabUnit.PG_ML && to == LabUnit.PMOL_L -> value * 3.671  // Estradiol
            from == LabUnit.NG_DL && to == LabUnit.NMOL_L -> value * 0.0347  // Testosterone
            from == LabUnit.NG_ML && to == LabUnit.NMOL_L -> value * 3.47    // Progesterone
            else -> value
        }
    }

    fun copyWithInterpretation(newInterpretation: String, newFlag: LabFlag): LabResult {
        return copy(
            interpretation = newInterpretation,
            flag = newFlag,
            updatedAt = Instant.now(),
            syncStatus = SyncStatus.PENDING
        )
    }
}