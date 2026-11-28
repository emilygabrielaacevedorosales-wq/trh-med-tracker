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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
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
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.EmptyStateCard
import com.trh.medtracker.presentation.common.LoadingOverlay
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LabsViewModel @Inject constructor(
    private val labResultRepository: com.trh.medtracker.domain.model.RepositoryModels.LabResultRepository,
    private val referenceRangeRepository: com.trh.medtracker.domain.model.RepositoryModels.ReferenceRangeRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<LabsState.Content>>(UiState.Loading())
    val uiState = _uiState

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            val resultsResult = labResultRepository.getAll().first()
            val rangesResult = referenceRangeRepository.getAllActive().first()

            when {
                resultsResult is UiState.Success && rangesResult is UiState.Success -> {
                    val results = resultsResult.data
                    val ranges = rangesResult.data.associateBy { it.marker }
                    val grouped = results.groupBy { it.marker }

                    _uiState.value = UiState.Success(LabsState.Content(
                        results = results.map { LabResultWithRange(it, ranges[it.marker]) },
                        groupedByMarker = grouped.mapValues { (_, list) -> list.map { LabResultWithRange(it, ranges[it.marker]) } },
                        abnormalCount = results.count { it.flag in setOf(LabResult.LabFlag.HIGH, LabResult.LabFlag.LOW, LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW) },
                        criticalCount = results.count { it.flag in setOf(LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW) },
                        lastSync = null
                    ))
                }
                resultsResult is UiState.Error -> _uiState.value = UiState.Error(resultsResult.message, resultsResult.exception)
                else -> _uiState.value = UiState.Loading()
            }
        }
    }
}

@Composable
fun LabsScreen(
    viewModel: LabsViewModel,
    onAddLab: () -> Unit,
    onMarkerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Análisis de laboratorio",
                actions = {
                    androidx.compose.material3.IconButton(onClick = onAddLab) {
                        Icon(Icons.Filled.Add, contentDescription = "Añadir resultado")
                    }
                    androidx.compose.material3.IconButton(onClick = { /* OCR */ }) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Escanear")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> LoadingOverlay()
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load() })
                is UiState.Success -> LabsContent(
                    content = uiState.data,
                    onMarkerClick = onMarkerClick
                )
            }
        }
    }
}

@Composable
fun LabsContent(
    content: LabsState.Content,
    onMarkerClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Alerts summary
        if (content.criticalCount > 0 || content.abnormalCount > 0) {
            item {
                SectionHeader(title = "Alertas")
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (content.criticalCount > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.warningContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (content.criticalCount > 0) {
                                AlertStat("Críticos", content.criticalCount.toString(), MaterialTheme.colorScheme.error)
                            }
                            AlertStat("Fuera de rango", content.abnormalCount.toString(), MaterialTheme.colorScheme.warning)
                        }
                    }
                }
            }
        }

        // Markers list
        item {
            SectionHeader(title = "Marcadores")
        }
        val markers = content.groupedByMarker.keys.toList().sorted()
        if (markers.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Sin resultados",
                    subtitle = "Añade tu primer análisis manual o escanea un PDF",
                    icon = Icons.Filled.Science,
                    actionText = "Añadir análisis",
                    onActionClick = onAddLab
                )
            }
        } else {
            items(markers) { marker ->
                val results = content.groupedByMarker[marker] ?: emptyList()
                val latest = results.maxByOrNull { it.result.date }
                val range = latest?.referenceRange
                val flag = latest?.result.flag ?: LabResult.LabFlag.NORMAL

                MarkerCard(
                    marker = marker,
                    latestValue = latest?.result.value ?: 0.0,
                    unit = latest?.result.unit ?: "",
                    flag = flag,
                    referenceRange = range?.let { "${it.low} - ${it.high} ${it.unit}" },
                    date = latest?.result.date.formatDate(),
                    onClick = { onMarkerClick(marker) }
                )
            }
        }
    }
}

@Composable
fun AlertStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MarkerCard(
    marker: String,
    latestValue: Double,
    unit: String,
    flag: LabResult.LabFlag,
    referenceRange: String?,
    date: String,
    onClick: () -> Unit
) {
    val (flagColor, flagLabel) = when (flag) {
        LabResult.LabFlag.CRITICAL_HIGH, LabResult.LabFlag.CRITICAL_LOW -> MaterialTheme.colorScheme.error to "Crítico"
        LabResult.LabFlag.HIGH, LabResult.LabFlag.LOW -> MaterialTheme.colorScheme.warning to "Fuera de rango"
        else -> MaterialTheme.colorScheme.primary to "Normal"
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
                Text(text = marker, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                androidx.compose.material3.Badge(
                    badgeContent = { Text(flagLabel, fontSize = 10.sp) },
                    colors = androidx.compose.material3.BadgeDefaults.badgeColors(containerColor = flagColor, contentColor = MaterialTheme.colorScheme.onError)
                ) {
                    androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp))
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "${"%.2f".format(latestValue)} $unit", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Column(horizontalAlignment = Alignment.End) {
                    referenceRange?.let {
                        Text(text = "Ref: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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