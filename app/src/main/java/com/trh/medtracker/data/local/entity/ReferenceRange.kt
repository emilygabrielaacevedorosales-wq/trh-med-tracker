package com.trh.medtracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Entity(
    tableName = "reference_ranges",
    indices = [
        Index("marker"),
        Index("populationKey"),
        Index("source"),
        Index("version")
    ]
)
// @Serializable
data class ReferenceRange(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val marker: String,               // e.g., "Estradiol", "Testosterone_total"
    val displayName: String,
    val unit: LabUnit,

    // Population definition
    val populationKey: String,        // e.g., "transfem_hrt", "transmasc_hrt", "cis_female_follicular"
    val populationDescription: String,
    val sexAssignedAtBirth: Sex? = null,
    val genderIdentity: Gender? = null,
    val ageMin: Int? = null,
    val ageMax: Int? = null,
    val tannerStage: Int? = null,
    val cyclePhase: CyclePhase? = null,
    val hrtRegimen: String? = null,   // e.g., "E2_oral_4mg", "T_gel_50mg"

    // Range values
    val min: Double,
    val max: Double,
    val optimalMin: Double? = null,   // Therapeutic target range
    val optimalMax: Double? = null,

    // Critical thresholds
    val criticalLow: Double? = null,
    val criticalHigh: Double? = null,

    // Source & versioning
    val source: RangeSource,
    val sourceUrl: String? = null,
    val citation: String? = null,
    val version: String = "1.0",
    val effectiveDate: Instant,
    val expirationDate: Instant? = null,

    // Flags
    val isActive: Boolean = true,
    val isDefault: Boolean = false,   // Default for population

    // Metadata
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),

    // Sync
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null
) {
    enum class Sex(val displayName: String) {
        MALE("Masculino"),
        FEMALE("Femenino"),
        INTERSEX("Intersex")
    }

    enum class Gender(val displayName: String) {
        MAN("Hombre"),
        WOMAN("Mujer"),
        NON_BINARY("No binario"),
        GENDERFLUID("Género fluido"),
        AGENDER("Agénero"),
        OTHER("Otro")
    }

    enum class CyclePhase(val displayName: String) {
        FOLLICULAR("Folicular"),
        OVULATORY("Ovulatoria"),
        LUTEAL("Lútea"),
        MENSTRUAL("Menstrual"),
        PERIMENOPAUSE("Perimenopausia"),
        POSTMENOPAUSE("Postmenopausia")
    }

    enum class RangeSource(val displayName: String) {
        ENDOCRINE_SOCIETY("Endocrine Society Guidelines"),
        WPATH("WPATH Standards of Care"),
        LOCAL_GUIDELINES("Guías locales"),
        CLINICAL_STUDY("Estudio clínico"),
        LAB_PROVIDER("Proveedor de laboratorio"),
        CUSTOM("Personalizado"),
        COMMUNITY("Comunidad (revisado)")
    }

    val populationId: String
        get() = populationKey

    fun matches(populationKey: String): Boolean = this.populationKey == populationKey

    fun evaluate(value: Double): LabResult.LabFlag {
        return when {
            criticalLow != null && value < criticalLow!! -> LabResult.LabFlag.CRITICAL_LOW
            criticalHigh != null && value > criticalHigh!! -> LabResult.LabFlag.CRITICAL_HIGH
            value < min -> LabResult.LabFlag.LOW
            value > max -> LabResult.LabFlag.HIGH
            else -> LabResult.LabFlag.NORMAL
        }
    }

    fun isOptimal(value: Double): Boolean {
        return optimalMin != null && optimalMax != null &&
               value >= optimalMin!! && value <= optimalMax!!
    }

    fun getInterpretation(value: Double): String {
        return when (evaluate(value)) {
            LabResult.LabFlag.CRITICAL_LOW -> "Valor críticamente bajo - Contacte a su médico urgentemente"
            LabResult.LabFlag.CRITICAL_HIGH -> "Valor críticamente alto - Contacte a su médico urgentemente"
            LabResult.LabFlag.LOW -> "Por debajo del rango de referencia para $populationDescription"
            LabResult.LabFlag.HIGH -> "Por encima del rango de referencia para $populationDescription"
            LabResult.LabFlag.NORMAL -> if (isOptimal(value)) {
                "En rango terapéutico óptimo para $populationDescription"
            } else {
                "Dentro del rango de referencia para $populationDescription"
            }
        }
    }
}