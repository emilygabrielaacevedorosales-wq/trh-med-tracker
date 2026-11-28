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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Row
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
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
import com.trh.medtracker.data.local.entity.LabUnit
import com.trh.medtracker.domain.model.ParsedLabResult
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class OcrReviewViewModel @Inject constructor(
    private val labResultRepository: com.trh.medtracker.domain.model.RepositoryModels.LabResultRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<List<ParsedLabResult>>>(UiState.Loading())
    val uiState = _uiState

    var pendingResults = mutableStateOf<List<ParsedLabResult>>(emptyList())

    fun setResults(results: List<ParsedLabResult>) {
        pendingResults.value = results
        _uiState.value = UiState.Success(results)
    }

    fun saveSelected(results: List<ParsedLabResult>) {
        viewModelScope.launch {
            val entities = results.map { parsed ->
                LabResult(
                    marker = parsed.marker,
                    value = parsed.value,
                    unit = LabUnit.values().firstOrNull { it.symbol == parsed.unit } ?: LabUnit.PG_ML,
                    date = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant(),
                    referenceRangeLow = parsed.referenceRange?.split("-").firstOrNull()?.trim()?.toDoubleOrNull(),
                    referenceRangeHigh = parsed.referenceRange?.split("-").lastOrNull()?.trim()?.toDoubleOrNull(),
                    referenceRangeUnit = LabUnit.values().firstOrNull { it.symbol == parsed.unit } ?: LabUnit.PG_ML,
                    flag = parsed.flag?.let { LabResult.LabFlag.valueOf(it.uppercase()) } ?: LabResult.LabFlag.NORMAL,
                    source = LabResult.Source.OCR,
                    createdAt = Instant.now()
                )
            }
            labResultRepository.insertAll(entities).getOrThrow()
        }
    }
}

@Composable
fun OcrReviewScreen(
    viewModel: OcrReviewViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Revisar resultados OCR",
                showBack = true,
                onBack = onCancel,
                actions = {
                    IconButton(onClick = {
                        val selected = viewModel.pendingResults.value.filter { it.confidence > 0.5 }
                        viewModel.saveSelected(selected)
                        onSave()
                    }) {
                        Icon(Icons.Filled.Save, contentDescription = "Guardar seleccionados")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> {
                    androidx.compose.material3.Card(
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                androidx.compose.material3.CircularProgressIndicator()
                                androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                                Text("Procesando imagen…", fontSize = 16.sp)
                            }
                        }
                    }
                }
                is UiState.Success -> OcrReviewContent(results = uiState.data)
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { /* retry OCR */ })
            }
        }
    }
}

@Composable
fun OcrReviewContent(results: List<ParsedLabResult>) {
    var selectedItems by remember { mutableStateOf<MutableSet<Int>>(mutableSetOf()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        item {
            Text(
                text = "Revisa y corrige los resultados detectados (${results.size} encontrados)",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        itemsIndexed(results) { index, parsed ->
            val isSelected = index in selectedItems
            val confidenceColor = when {
                parsed.confidence >= 0.8 -> MaterialTheme.colorScheme.primary
                parsed.confidence >= 0.5 -> MaterialTheme.colorScheme.warning
                else -> MaterialTheme.colorScheme.error
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceContainerLow
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { selected ->
                                if (selected) selectedItems.add(index) else selectedItems.remove(index)
                            }
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                        Column {
                            Text(text = parsed.marker, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Confianza: ${(parsed.confidence * 100).roundToInt()}%", fontSize = 11.sp, color = confidenceColor)
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = parsed.marker,
                            onValueChange = { /* update parsed */ },
                            label = { Text("Marcador") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = parsed.value.toString(),
                            onValueChange = { /* update parsed */ },
                            label = { Text("Valor") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = parsed.unit,
                            onValueChange = { /* update parsed */ },
                            label = { Text("Unidad") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    parsed.referenceRange?.let {
                        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                        Text(text = "Rango detectado: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    parsed.flag?.let { flag ->
                        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.Badge(
                            badgeContent = { Text(flag, fontSize = 10.sp) },
                            colors = androidx.compose.material3.BadgeDefaults.badgeColors(
                                containerColor = when (flag.uppercase()) {
                                    "CRITICAL_HIGH", "CRITICAL_LOW" -> MaterialTheme.colorScheme.error
                                    "HIGH", "LOW" -> MaterialTheme.colorScheme.warning
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        ) { androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp)) }
                    }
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