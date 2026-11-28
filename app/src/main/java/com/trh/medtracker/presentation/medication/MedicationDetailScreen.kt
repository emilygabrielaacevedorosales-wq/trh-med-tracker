package com.trh.medtracker.presentation.medication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.trh.medracker.domain.model.UiState
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.MedicationType
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.EmptyStateCard
import com.trh.medtracker.presentation.common.LoadingOverlay
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MedicationDetailViewModel @Inject constructor(
    private val medicationRepository: com.trh.medtracker.domain.model.RepositoryModels.MedicationRepository,
    private val doseScheduleRepository: com.trh.medtracker.domain.model.RepositoryModels.DoseScheduleRepository,
    private val doseEventRepository: com.trh.medtracker.domain.model.RepositoryModels.DoseEventRepository,
    private val doseScheduler: com.trh.medtracker.domain.scheduler.DoseScheduler
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<MedicationDetailState.Content>>(UiState.Loading())
    val uiState = _uiState

    private var medicationId: String? = null

    fun load(medicationId: String) {
        this.medicationId = medicationId
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            val medResult = medicationRepository.getById(medicationId).first()
            val schedResult = doseScheduleRepository.getByMedicationId(medicationId).first()
            val eventResult = doseEventRepository.getByMedicationId(medicationId).first()
            val adherenceResult = doseEventRepository.getAdherenceStats(medicationId, Instant.now().minus(30, java.time.temporal.ChronoUnit.DAYS), Instant.now()).first()

            when {
                medResult is UiState.Success && schedResult is UiState.Success && eventResult is UiState.Success -> {
                    val med = medResult.data!!
                    val schedules = schedResult.data
                    val events = eventResult.data
                    val adherence = (adherenceResult as? UiState.Success)?.data ?: com.trh.medtracker.domain.scheduler.AdherenceResult(0, 0, 0.0, 0.0, 0.0, 0.0)

                    _uiState.value = UiState.Success(MedicationDetailState.Content(
                        medication = med,
                        upcomingSchedules = schedules.filter { it.status != DoseStatus.TAKEN && it.status != DoseStatus.MISSED }.take(10),
                        recentEvents = events.take(20),
                        adherence = adherence,
                        nextInjectionSite = null, // TODO
                        stockStatus = MedicationDetailState.StockStatus(
                            current = med.currentStock,
                            threshold = med.lowStockThreshold,
                            daysRemaining = if (med.currentStock > 0) med.currentStock else null,
                            status = when {
                                med.currentStock <= 0 -> MedicationDetailState.StockLevel.OUT
                                med.currentStock <= med.lowStockThreshold -> MedicationDetailState.StockLevel.LOW
                                else -> MedicationDetailState.StockLevel.OK
                            }
                        )
                    ))
                }
                medResult is UiState.Error -> _uiState.value = UiState.Error(medResult.message, medResult.exception)
                else -> _uiState.value = UiState.Loading()
            }
        }
    }

    fun logDose(scheduleId: String, medicationId: String) {
        viewModelScope.launch {
            val now = Instant.now()
            val event = com.trh.medtracker.data.local.entity.DoseEvent(
                medicationId = medicationId,
                scheduleId = scheduleId,
                takenAt = now,
                scheduledAt = now, // TODO: get from schedule
                doseAmount = 0.0, // TODO
                doseUnit = "",
                status = DoseStatus.TAKEN,
                createdAt = now
            )
            doseEventRepository.insert(event).getOrThrow()
            doseScheduleRepository.updateStatus(scheduleId, DoseStatus.TAKEN).getOrThrow()
            load(medicationId)
        }
    }

    fun skipDose(scheduleId: String) {
        viewModelScope.launch {
            doseScheduleRepository.updateStatus(scheduleId, DoseStatus.SKIPPED).getOrThrow()
            load(medicationId!!)
        }
    }
}

@Composable
fun MedicationDetailScreen(
    viewModel: MedicationDetailViewModel,
    medicationId: String,
    onLogDose: (String, String) -> Unit,
    onEdit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Detalle",
                showBack = true,
                onBack = { /* nav pop */ },
                actions = {
                    IconButton(onClick = { onEdit(medicationId) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> LoadingOverlay()
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load(medicationId) })
                is UiState.Success -> MedicationDetailContent(
                    content = uiState.data,
                    onLogDose = onLogDose,
                    onSkipDose = viewModel::skipDose
                )
            }
        }
    }
}

@Composable
fun MedicationDetailContent(
    content: MedicationDetailState.Content,
    onLogDose: (String, String) -> Unit,
    onSkipDose: (String) -> Unit
) {
    val med = content.medication
    val typeColor = when (med.type) {
        MedicationType.ESTRADIOL -> Color(0xFFE91E63)
        MedicationType.PROGESTERONE -> Color(0xFF9C27B0)
        MedicationType.TESTOSTERONE -> Color(0xFF2196F3)
        MedicationType.ANTI_ANDROGEN -> Color(0xFF673AB7)
        MedicationType.GNRH_ANALOG -> Color(0xFF00BCD4)
        else -> MaterialTheme.colorScheme.primary
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Header card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = typeColor.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = med.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${med.genericName ?: ""} ${med.brandName?.let { "($it)" } ?: ""}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(
                            modifier = Modifier.size(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = med.type.displayName[0].toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = typeColor)
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InfoItem("Dosis", "${med.displayDose} • ${med.route.displayName}")
                        InfoItem("Frecuencia", "${med.frequencyValue} ${med.frequencyUnit.shortName}")
                        InfoItem("Horas", med.timesOfDay.joinToString(", "))
                    }
                }
            }
        }

        // Stock status
        item {
            val stock = content.stockStatus
            val (label, color) = when (stock.status) {
                MedicationDetailState.StockLevel.OK -> "Stock OK" to MaterialTheme.colorScheme.primary
                MedicationDetailState.StockLevel.LOW -> "Stock bajo" to MaterialTheme.colorScheme.warning
                MedicationDetailState.StockLevel.CRITICAL -> "Crítico" to MaterialTheme.colorScheme.error
                MedicationDetailState.StockLevel.OUT -> "Agotado" to MaterialTheme.colorScheme.error
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = color)
                        Text(text = "${stock.current} unidades", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp).weight(1f))
                    Text(text = "Umbral: ${stock.threshold}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Adherence summary
        item {
            SectionHeader(title = "Adherencia (30 días)")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AdherenceStat("Total", "${content.adherence.totalScheduled}")
                        AdherenceStat("Tomadas", "${content.adherence.totalTaken}")
                        AdherenceStat("Adherencia", "${(content.adherence.adherenceRate * 100).roundToInt()}%")
                        AdherenceStat("A tiempo", "${(content.adherence.onTimeRate * 100).roundToInt()}%")
                    }
                }
            }
        }

        // Upcoming doses
        item {
            SectionHeader(title = "Próximas dosis")
        }
        if (content.upcomingSchedules.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No hay dosis programadas",
                    subtitle = "Las dosis se generan automáticamente",
                    icon = Icons.Filled.Schedule
                )
            }
        } else {
            items(content.upcomingSchedules) { schedule ->
                DoseScheduleCard(
                    schedule = schedule,
                    medication = med,
                    onTakenClick = { onLogDose(schedule.id, med.id) },
                    onSkipClick = { onSkipDose(schedule.id) }
                )
            }
        }

        // Recent events
        item {
            SectionHeader(title = "Historial reciente")
        }
        if (content.recentEvents.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Sin historial",
                    subtitle = "Registra tu primera dosis",
                    icon = Icons.Filled.History
                )
            }
        } else {
            items(content.recentEvents) { event ->
                DoseEventCard(event = event)
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AdherenceStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DoseEventCard(event: com.trh.medtracker.data.local.entity.DoseEvent) {
    val statusColor = when (event.status) {
        DoseStatus.TAKEN -> MaterialTheme.colorScheme.primary
        DoseStatus.MISSED -> MaterialTheme.colorScheme.error
        DoseStatus.SKIPPED -> MaterialTheme.colorScheme.onSurfaceVariant
        DoseStatus.PARTIAL -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(12.dp)
                    .background(statusColor, androidx.compose.foundation.shape.CircleShape)
                    .padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = event.takenAt.formatDateTime(), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(text = "${event.doseAmount} ${event.doseUnit} • ${event.status.displayName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (event.injectionSite != null) {
                Text(text = event.injectionSite!!.displayName, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun DoseScheduleCard(
    schedule: DoseSchedule,
    medication: Medication,
    onTakenClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val statusColor = when (schedule.status) {
        DoseStatus.PENDING -> MaterialTheme.colorScheme.primary
        DoseStatus.TAKEN -> MaterialTheme.colorScheme.tertiary
        DoseStatus.OVERDUE -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = schedule.scheduledTime.formatTime(), fontSize = 18.sp, fontWeight = FontWeight.Medium, color = statusColor)
                Text(text = schedule.status.displayName, fontSize = 12.sp, color = statusColor)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.Button(
                    onClick = onTakenClick,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, size = 20.dp)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text("Tomada")
                }
                androidx.compose.material3.Button(
                    onClick = onSkipClick,
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, size = 20.dp)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text("Omitir")
                }
            }
        }
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
            Text(text = "Error", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
            Text(text = message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))
            androidx.compose.material3.Button(onClick = onRetry) { Text("Reintentar") }
        }
    }
}