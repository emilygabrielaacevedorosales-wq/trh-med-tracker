package com.trh.medtracker.presentation.labs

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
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
import com.trh.medtracker.data.local.entity.LabResult
import com.trh.medtracker.data.local.entity.ReferenceRange
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.LoadingOverlay
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LabDetailViewModel @Inject constructor(
    private val labResultRepository: com.trh.medtracker.domain.model.RepositoryModels.LabResultRepository,
    private val referenceRangeRepository: com.trh.medtracker.domain.model.RepositoryModels.ReferenceRangeRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<LabDetailState.Content>>(UiState.Loading())
    val uiState = _uiState

    private var marker: String? = null

    fun load(marker: String) {
        this.marker = marker
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            val resultsResult = labResultRepository.getByMarker(marker).first()
            val rangeResult = referenceRangeRepository.getByMarkerAndPopulation(marker, "default").first()

            when {
                resultsResult is UiState.Success -> {
                    val results = resultsResult.data.sortedByDescending { it.date }
                    val range = (rangeResult as? UiState.Success)?.data
                    _uiState.value = UiState.Success(LabDetailState.Content(
                        marker = marker,
                        results = results,
                        referenceRange = range,
                        trend = calculateTrend(results)
                    ))
                }
                resultsResult is UiState.Error -> _uiState.value = UiState.Error(resultsResult.message, resultsResult.exception)
                else -> _uiState.value = UiState.Loading()
            }
        }
    }

    private fun calculateTrend(results: List<LabResult>): LabDetailState.TrendAnalysis {
        if (results.size < 2) return LabDetailState.TrendAnalysis(LabDetailState.TrendDirection.UNKNOWN, null, false, null)
        val latest = results[0].value
        val previous = results[1].value
        val change = if (previous != 0.0) ((latest - previous) / previous) * 100 else 0.0
        val direction = when {
            change > 5 -> LabDetailState.TrendDirection.UP
            change < -5 -> LabDetailState.TrendDirection.DOWN
            else -> LabDetailState.TrendDirection.STABLE
        }
        return LabDetailState.TrendAnalysis(direction, change, true, null)
    }
}

@Composable
fun LabDetailScreen(
    viewModel: LabDetailViewModel,
    marker: String,
    onClose: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = marker,
                showBack = true,
                onBack = onClose,
                actions = {
                    IconButton(onClick = { /* edit */ }) { Icon(Icons.Filled.Edit, contentDescription = "Editar") }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> LoadingOverlay()
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load(marker) })
                is UiState.Success -> LabDetailContent(content = uiState.data)
            }
        }
    }
}

@Composable
fun LabDetailContent(content: LabDetailState.Content) {
    val range = content.referenceRange
    val trend = content.trend

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Current value card
        item {
            val latest = content.results.firstOrNull()
            latest?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (result.flag) {
                            LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW -> MaterialTheme.colorScheme.errorContainer
                            LabResult.LabFlag.HIGH, LabResult.LabFlag.LOW -> MaterialTheme.colorScheme.warningContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = content.marker, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                                Text(text = result.date.formatDateTime(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            androidx.compose.material3.Badge(
                                badgeContent = { Text(result.flag.displayName, fontSize = 10.sp) },
                                colors = androidx.compose.material3.BadgeDefaults.badgeColors(
                                    containerColor = when (result.flag) {
                                        LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW -> MaterialTheme.colorScheme.error
                                        LabResult.LabFlag.HIGH, LabResult.LabFlag.LOW -> MaterialTheme.colorScheme.warning
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            ) { androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp)) }
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ValueStat("Valor actual", "${"%.2f".format(result.value)} ${result.unit}")
                            range?.let {
                                ValueStat("Rango ref.", "${"%.2f".format(it.low)} - ${"%.2f".format(it.high)} ${it.unit}")
                            }
                            ValueStat("Tendencia", when (trend.direction) {
                                LabDetailState.TrendDirection.UP -> "↑ Subiendo"
                                LabDetailState.TrendDirection.DOWN -> "↓ Bajando"
                                LabDetailState.TrendDirection.STABLE -> "→ Estable"
                                else -> "?"
                            })
                        }
                    }
                }
            }
        }

        // Reference range info
        range?.let {
            item {
                SectionHeader(title = "Rango de referencia")
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow("Población", it.populationKey)
                        InfoRow("Rango", "${"%.2f".format(it.low)} - ${"%.2f".format(it.high)} ${it.unit}")
                        it.ageRange?.let { InfoRow("Edad", "${it.start}-${it.end} años") }
                        it.route?.let { InfoRow("Vía", it.displayName) }
                        it.source?.let { InfoRow("Fuente", it) }
                        it.notes?.let { InfoRow("Notas", it) }
                    }
                }
            }
        }

        // Trend chart placeholder
        item {
            SectionHeader(title = "Evolución temporal")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "📈 Gráfico de tendencia (MPAndroidChart)", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // History list
        item {
            SectionHeader(title = "Historial completo")
        }
        items(content.results) { result ->
            LabHistoryItem(result = result)
        }
    }
}

@Composable
fun ValueStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun LabHistoryItem(result: LabResult) {
    val flagColor = when (result.flag) {
        LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW -> MaterialTheme.colorScheme.error
        LabResult.LabFlag.HIGH, LabResult.LabFlag.LOW -> MaterialTheme.colorScheme.warning
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = result.date.formatDateTime(), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(text = result.labName ?: "Laboratorio", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp).weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "${"%.2f".format(result.value)} ${result.unit}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.End) {
                    androidx.compose.material3.Badge(
                        badgeContent = { Text(result.flag.displayName, fontSize = 9.sp) },
                        colors = androidx.compose.material3.BadgeDefaults.badgeColors(containerColor = flagColor)
                    ) { androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp)) }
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