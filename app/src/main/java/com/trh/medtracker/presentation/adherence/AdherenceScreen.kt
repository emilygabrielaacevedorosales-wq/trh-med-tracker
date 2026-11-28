package com.trh.medtracker.presentation.adherence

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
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
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.LoadingOverlay
import com.trh.medtracker.presentation.common.ProgressRing
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.StatCard
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AdherenceViewModel @Inject constructor(
    private val doseEventRepository: com.trh.medtracker.domain.model.RepositoryModels.DoseEventRepository,
    private val medicationRepository: com.trh.medtracker.domain.model.RepositoryModels.MedicationRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<AdherenceState.Content>>(UiState.Loading())
    val uiState = _uiState

    var selectedPeriod by remember { mutableStateOf(AdherenceState.Period.MONTH) }

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            val now = java.time.Instant.now()
            val (from, to) = when (selectedPeriod) {
                AdherenceState.Period.WEEK -> now.minus(7, java.time.temporal.ChronoUnit.DAYS) to now
                AdherenceState.Period.MONTH -> now.minus(30, java.time.temporal.ChronoUnit.DAYS) to now
                AdherenceState.Period.QUARTER -> now.minus(90, java.time.temporal.ChronoUnit.DAYS) to now
                AdherenceState.Period.YEAR -> now.minus(365, java.time.temporal.ChronoUnit.DAYS) to now
                else -> now.minus(30, java.time.temporal.ChronoUnit.DAYS) to now
            }

            val overallResult = doseEventRepository.getAdherenceStats("", from, to).first()
            val byMedResult = doseEventRepository.getAllAdherenceStats(from, to).first()

            when {
                overallResult is UiState.Success && byMedResult is UiState.Success -> {
                    val overall = overallResult.data
                    val byMed = byMedResult.data
                    _uiState.value = UiState.Success(AdherenceState.Content(
                        overall = overall,
                        byMedication = byMed,
                        byWeek = generateWeeklyData(from, to),
                        selectedPeriod = selectedPeriod
                    ))
                }
                overallResult is UiState.Error -> _uiState.value = UiState.Error(overallResult.message, overallResult.exception)
                else -> _uiState.value = UiState.Loading()
            }
        }
    }

    private fun generateWeeklyData(from: java.time.Instant, to: java.time.Instant): List<com.trh.medtracker.domain.model.WeeklyAdherence> {
        val weeks = mutableListOf<com.trh.medtracker.domain.model.WeeklyAdherence>()
        var current = from
        while (current.isBefore(to)) {
            val weekEnd = current.plus(7, java.time.temporal.ChronoUnit.DAYS)
            weeks.add(com.trh.medtracker.domain.model.WeeklyAdherence(current, weekEnd, 0.0, 0.0, 0))
            current = weekEnd
        }
        return weeks
    }

    fun onPeriodChange(period: AdherenceState.Period) {
        selectedPeriod = period
        load()
    }
}

@Composable
fun AdherenceScreen(
    viewModel: AdherenceViewModel,
    onMedicationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val selectedPeriod by remember { mutableStateOf(AdherenceState.Period.MONTH) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = "Adherencia")
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> LoadingOverlay()
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load() })
                is UiState.Success -> AdherenceContent(
                    content = uiState.data,
                    selectedPeriod = selectedPeriod,
                    onPeriodChange = { p -> selectedPeriod = p; viewModel.onPeriodChange(p) },
                    onMedicationClick = onMedicationClick
                )
            }
        }
    }
}

@Composable
fun AdherenceContent(
    content: AdherenceState.Content,
    selectedPeriod: AdherenceState.Period,
    onPeriodChange: (AdherenceState.Period) -> Unit,
    onMedicationClick: (String) -> Unit
) {
    val overall = content.overall
    val adherencePercent = (overall.adherenceRate * 100).roundToInt()
    val onTimePercent = (overall.onTimeRate * 100).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Period selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdherenceState.Period.values().forEach { period ->
                    val selected = selectedPeriod == period
                    androidx.compose.material3.FilterChip(
                        selected = selected,
                        onClick = { onPeriodChange(period) },
                        label = { Text(text = period.displayName, fontSize = 13.sp) },
                        colors = androidx.compose.material3.FilterChipDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                }
            }
        }

        // Main adherence ring
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProgressRing(
                            progress = overall.adherenceRate.toFloat(),
                            label = "Adherencia",
                            value = "$adherencePercent%",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        ProgressRing(
                            progress = overall.onTimeRate.toFloat(),
                            label = "A tiempo",
                            value = "$onTimePercent%",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCard("Programadas", overall.totalScheduled.toString())
                        StatCard("Tomadas", overall.totalTaken.toString())
                        StatCard("Puntuales", overall.totalOnTime.toString())
                        StatCard("Desviación", "${"%.1f".format(overall.averageDeviationMin)} min")
                    }
                }
            }
        }

        // Weekly chart placeholder
        item {
            SectionHeader(title = "Evolución semanal")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "📊 Gráfico semanal (MPAndroidChart)", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // By medication
        item {
            SectionHeader(title = "Por medicamento")
        }
        if (content.byMedication.isEmpty()) {
            item {
                androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(text = "Sin datos de adherencia aún", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(content.byMedication) { medAdherence ->
                MedicationAdherenceCard(
                    adherence = medAdherence,
                    onClick = { onMedicationClick(medAdherence.medicationId) }
                )
            }
        }

        // Heatmap placeholder
        item {
            SectionHeader(title = "Mapa de calor")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔥 Heatmap de adherencia", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(text = "Estilo GitHub contributions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun MedicationAdherenceCard(
    adherence: com.trh.medtracker.domain.model.MedicationAdherenceStats,
    onClick: () -> Unit
) {
    val rate = (adherence.adherenceRate * 100).roundToInt()
    val color = when {
        rate >= 90 -> MaterialTheme.colorScheme.primary
        rate >= 70 -> MaterialTheme.colorScheme.warning
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = adherence.medicationName, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(text = "$rate%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("Total", adherence.totalScheduled.toString())
                MiniStat("Tomadas", adherence.totalTaken.toString())
                MiniStat("A tiempo", "${(adherence.onTimeRate * 100).roundToInt()}%")
            }
        }
    }
}

@Composable
fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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