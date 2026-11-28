package com.trh.medtracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.domain.model.RepositoryModels
import com.trh.medtracker.domain.model.UiState
import com.trh.medtracker.domain.scheduler.AdherenceResult
import com.trh.medtracker.domain.scheduler.DoseScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val medicationRepository: RepositoryModels.MedicationRepository,
    private val doseScheduleRepository: RepositoryModels.DoseScheduleRepository,
    private val doseEventRepository: RepositoryModels.DoseEventRepository,
    private val doseScheduler: DoseScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<HomeState.Content>>(UiState.Loading())
    val uiState = _uiState

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val now = java.time.Instant.now()
            val weekAgo = now.minus(7, java.time.temporal.ChronoUnit.DAYS)
            val monthAgo = now.minus(30, java.time.temporal.ChronoUnit.DAYS)

            // Combine all data sources
            combine(
                medicationRepository.observeAllActive(),
                doseScheduleRepository.observeUpcomingWithMedication(now, 10),
                doseScheduleRepository.observeCurrentlyDue(now),
                medicationRepository.getLowStock(),
                doseEventRepository.observeAllAdherenceStats(weekAgo, now),
                doseEventRepository.observeAllAdherenceStats(monthAgo, now)
            ) { medsResult, upcomingResult, dueResult, lowStockResult, weeklyAdherenceResult, monthlyAdherenceResult ->
                when {
                    medsResult is UiState.Success && upcomingResult is UiState.Success && dueResult is UiState.Success -> {
                        val medications = medsResult.data
                        val upcoming = upcomingResult.data
                        val due = dueResult.data
                        val lowStock = (lowStockResult as? UiState.Success)?.data ?: emptyList()

                        val takenToday = due.count { it.status == com.trh.medtracker.data.local.entity.DoseStatus.TAKEN }
                        val pendingToday = due.count { it.status == com.trh.medtracker.data.local.entity.DoseStatus.PENDING }
                        val overdueToday = due.count { it.isOverdue() }
                        val totalScheduledToday = takenToday + pendingToday + overdueToday
                        val adherencePercent = if (totalScheduledToday > 0) (takenToday * 100 / totalScheduledToday) else 100

                        val weekly = (weeklyAdherenceResult as? UiState.Success)?.data ?: emptyList()
                        val monthly = (monthlyAdherenceResult as? UiState.Success)?.data ?: emptyList()

                        val weeklyRate = if (weekly.isNotEmpty()) weekly.averageOf { it.adherenceRate } else 1.0
                        val monthlyRate = if (monthly.isNotEmpty()) monthly.averageOf { it.adherenceRate } else 1.0

                        val trend: UiState.HomeState.TrendDirection = when {
                            weeklyRate > monthlyRate + 0.05 -> UiState.HomeState.TrendDirection.IMPROVING
                            weeklyRate < monthlyRate - 0.05 -> UiState.HomeState.TrendDirection.DECLINING
                            else -> UiState.HomeState.TrendDirection.STABLE
                        }

                        _uiState.value = UiState.Success(UiState.HomeState.Content(
                            upcomingDoses = upcoming,
                            todayProgress = UiState.HomeState.TodayProgress(
                                totalScheduled = totalScheduledToday,
                                taken = takenToday,
                                pending = pendingToday,
                                overdue = overdueToday,
                                adherencePercent = adherencePercent
                            ),
                            lowStockMeds = lowStock,
                            criticalAlerts = buildCriticalAlerts(medications, due),
                            adherenceSummary = UiState.HomeState.AdherenceSummary(
                                weeklyRate = weeklyRate,
                                monthlyRate = monthlyRate,
                                trend = trend
                            )
                        ))
                    }
                    medsResult is UiState.Error -> _uiState.value = UiState.Error(medsResult.message, medsResult.exception)
                    upcomingResult is UiState.Error -> _uiState.value = UiState.Error(upcomingResult.message, upcomingResult.exception)
                    dueResult is UiState.Error -> _uiState.value = UiState.Error(dueResult.message, dueResult.exception)
                    else -> _uiState.value = UiState.Loading()
                }
            }.distinctUntilChanged()
        }
    }

    private fun buildCriticalAlerts(
        medications: List<Medication>,
        dueSchedules: List<com.trh.medtracker.data.local.dao.DoseScheduleWithMedication>
    ): List<UiState.Alert> {
        val alerts = mutableListOf<UiState.Alert>()
        val now = java.time.Instant.now()

        // Overdue doses
        for (schedule in dueSchedules.filter { it.schedule.isOverdue() }) {
            alerts.add(UiState.Alert(
                id = "overdue_${schedule.schedule.id}",
                title = "Dosis vencida: ${schedule.medication.name}",
                message = "Programada para ${schedule.schedule.scheduledTime.formatTime()}",
                severity = com.trh.medtracker.data.local.entity.AlertSeverity.WARNING,
                triggerType = com.trh.medtracker.data.local.entity.AlertRule.TriggerType.DOSE_OVERDUE,
                medicationId = schedule.medication.id,
                marker = null,
                timestamp = now
            ))
        }

        // Low stock
        for (med in medications.filter { it.isLowStock() }) {
            alerts.add(UiState.Alert(
                id = "lowstock_${med.id}",
                title = "Stock bajo: ${med.name}",
                message = "Quedan ${med.currentStock} unidades (umbral: ${med.lowStockThreshold})",
                severity = com.trh.medtracker.data.local.entity.AlertSeverity.INFO,
                triggerType = com.trh.medtracker.data.local.entity.AlertRule.TriggerType.LOW_STOCK,
                medicationId = med.id,
                marker = null,
                timestamp = now
            ))
        }

        return alerts
    }

    fun onDoseTaken(scheduleId: String, medicationId: String) {
        viewModelScope.launch {
            // TODO: Implement dose logging
        }
    }

    fun onDoseSkipped(scheduleId: String) {
        viewModelScope.launch {
            // TODO: Implement dose skipping
        }
    }
}