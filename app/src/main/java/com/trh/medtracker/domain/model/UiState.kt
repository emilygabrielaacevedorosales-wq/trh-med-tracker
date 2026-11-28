package com.trh.medtracker.domain.model

import com.trh.medtracker.data.local.entity.*
import java.time.Instant
import java.util.List

/**
 * Sealed class hierarchy for UI states - enables exhaustive when handling in Compose.
 */

// Base state for any screen
sealed interface UiState<out T> {
    data class Success<out T>(val data: T) : UiState<T>
    data class Loading<out T>(val data: T? = null) : UiState<T>
    data class Error<out T>(val message: String, val throwable: Throwable? = null, val data: T? = null) : UiState<T>
    data class Empty<out T>(val message: String = "No hay datos") : UiState<T>
}

// Home screen state
sealed interface HomeState : UiState<HomeState.Content> {
    data class Content(
        val upcomingDoses: List<DoseScheduleWithMedication>,
        val todayProgress: TodayProgress,
        val lowStockMeds: List<Medication>,
        val criticalAlerts: List<Alert>,
        val adherenceSummary: AdherenceSummary
    ) : HomeState

    data class TodayProgress(
        val totalScheduled: Int,
        val taken: Int,
        val pending: Int,
        val overdue: Int,
        val adherencePercent: Int
    )

    data class AdherenceSummary(
        val weeklyRate: Double,
        val monthlyRate: Double,
        val trend: TrendDirection
    )

    enum class TrendDirection { IMPROVING, STABLE, DECLINING }
}

// Medication list state
sealed interface MedicationListState : UiState<MedicationListState.Content> {
    data class Content(
        val medications: List<Medication>,
        val filter: MedicationFilter,
        val sort: MedicationSort
    ) : MedicationListState

    enum class MedicationFilter { ALL, ACTIVE, INACTIVE, LOW_STOCK, EXPIRING }
    enum class MedicationSort { NAME, TYPE, NEXT_DOSE, CREATED_DATE }
}

// Medication detail state
sealed interface MedicationDetailState : UiState<MedicationDetailState.Content> {
    data class Content(
        val medication: Medication,
        val upcomingSchedules: List<DoseSchedule>,
        val recentEvents: List<DoseEvent>,
        val adherence: AdherenceResult,
        val nextInjectionSite: InjectionSite?,
        val stockStatus: StockStatus
    ) : MedicationDetailState

    data class StockStatus(
        val current: Int,
        val threshold: Int,
        val daysRemaining: Int?,
        val status: StockLevel
    )

    enum class StockLevel { OK, LOW, CRITICAL, OUT }
}

// Dose logging state
sealed interface DoseLogState : UiState<DoseLogState.Content> {
    data class Content(
        val medication: Medication,
        val schedule: DoseSchedule?,
        val defaultAmount: Double,
        val defaultUnit: String,
        val availableSites: List<InjectionSite>,
        val suggestedSite: InjectionSite?
    ) : DoseLogState

    data class Success(val event: DoseEvent) : DoseLogState
    data class ValidationError(val errors: Map<String, String>) : DoseLogState
}

// Labs state
sealed interface LabsState : UiState<LabsState.Content> {
    data class Content(
        val results: List<LabResultWithRange>,
        val groupedByMarker: Map<String, List<LabResultWithRange>>,
        val abnormalCount: Int,
        val criticalCount: Int,
        val lastSync: Instant?
    ) : LabsState

    data class MarkerDetail(
        val marker: String,
        val results: List<LabResultWithRange>,
        val referenceRange: ReferenceRange?,
        val trend: TrendAnalysis
    ) : LabsState
}

data class LabResultWithRange(
    val result: LabResult,
    val referenceRange: ReferenceRange?
)

data class TrendAnalysis(
    val direction: TrendDirection,
    val changePercent: Double?,
    val isInTherapeuticRange: Boolean,
    val prediction: String?
)

enum class TrendDirection { UP, DOWN, STABLE, UNKNOWN }

// Adherence state
sealed interface AdherenceState : UiState<AdherenceState.Content> {
    data class Content(
        val overall: AdherenceResult,
        val byMedication: List<MedicationAdherenceStats>,
        val byWeek: List<WeeklyAdherence>,
        val selectedPeriod: Period
    ) : AdherenceState

    enum class Period { WEEK, MONTH, QUARTER, YEAR, CUSTOM }
}

data class WeeklyAdherence(
    val weekStart: Instant,
    val weekEnd: Instant,
    val adherenceRate: Double,
    val onTimeRate: Double,
    val totalDoses: Int
)

data class MedicationAdherenceStats(
    val medicationId: String,
    val medicationName: String,
    val medicationType: String,
    val totalScheduled: Int,
    val totalTaken: Int,
    val adherenceRate: Double,
    val onTimeRate: Double
)

// Settings state
sealed interface SettingsState : UiState<SettingsState.Content> {
    data class Content(val settings: AppSettings) : SettingsState
    data class BiometricPrompt(reason: String) : SettingsState
    data class DiscreteModeConfirm(currentName: String, currentIcon: String) : SettingsState
    data class ExportReady(val filePath: String, val format: AppSettings.ExportFormat) : SettingsState
    data class ImportResult(val success: Boolean, val imported: Int, val errors: List<String>) : SettingsState
}

// OCR state
sealed interface OcrState : UiState<OcrState.Content> {
    data class Content(val imageUri: String?) : OcrState
    data class Processing(val progress: Int) : OcrState
    data class Result(val extractedText: String, val parsedResults: List<ParsedLabResult>) : OcrState
    data class ParseError(val rawText: String, val error: String) : OcrState
}

data class ParsedLabResult(
    val marker: String,
    val value: Double,
    val unit: String,
    val referenceRange: String?,
    val flag: String?,
    val confidence: Double
)

// Alert/Notification state
data class Alert(
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val triggerType: AlertRule.TriggerType,
    val medicationId: String?,
    val marker: String?,
    val timestamp: Instant,
    val isRead: Boolean = false,
    val actionUrl: String? = null
)