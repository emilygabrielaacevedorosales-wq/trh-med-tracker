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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Row
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.trh.medracker.domain.model.UiState
import com.trh.medtracker.data.local.entity.LabResult
import com.trh.medtracker.data.local.entity.LabUnit
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AddLabResultViewModel @Inject constructor(
    private val labResultRepository: com.trh.medtracker.domain.model.RepositoryModels.LabResultRepository
) : androidx.lifecycle.ViewModel() {

    fun saveLabResult(result: LabResult) {
        viewModelScope.launch {
            labResultRepository.insert(result).getOrThrow()
        }
    }
}

@Composable
fun AddLabResultScreen(
    viewModel: AddLabResultViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Form state
    var marker by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(LabUnit.PG_ML) }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now()) }
    var labName by remember { mutableStateOf("") }
    var referenceRangeLow by remember { mutableStateOf("") }
    var referenceRangeHigh by remember { mutableStateOf("") }
    var referenceRangeUnit by remember { mutableStateOf(LabUnit.PG_ML) }
    var flag by remember { mutableStateOf(LabResult.LabFlag.NORMAL) }
    var interpretation by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var cycleDay by remember { mutableStateOf<Int?>(null) }
    var fasting by remember { mutableStateOf(false) }
    var source by remember { mutableStateOf(LabResult.Source.MANUAL) }

    val markersList = remember { listOf("Estradiol (E2)", "Testosterona total", "Testosterona libre", "SHBG", "Progesterona", "LH", "FSH", "Prolactina", "TSH", "T3 libre", "T4 libre", "Cortisol", "DHEA-S", "Androstenediona", "Hematocrito", "Hemoglobina", "Glucosa", "Colesterol total", "HDL", "LDL", "Triglicéridos", "Creatinina", "ALT", "AST", "GGT", "Otro") }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Nuevo resultado",
                showBack = true,
                onBack = onCancel,
                actions = {
                    IconButton(onClick = {
                        if (validateForm()) {
                            saveResult()
                        }
                    }) {
                        Icon(Icons.Filled.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                item { SectionHeader(title = "Marcador") }
                item {
                    ExposedDropdownMenuBox(
                        expanded = { markerExpanded },
                        onExpandedChange = { markerExpanded = it }
                    ) { expanded ->
                        OutlinedTextField(
                            value = marker,
                            onValueChange = { marker = it },
                            label = { Text("Marcador *") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                        )
                        DropdownMenu(expanded = expanded, onDismissRequest = { markerExpanded = false }) {
                            markersList.forEach { m ->
                                DropdownMenuItem(onClick = { marker = m; markerExpanded = false }) { Text(text = m) }
                            }
                            DropdownMenuItem(onClick = { markerExpanded = false }) {
                                OutlinedTextField(
                                    value = customMarker,
                                    onValueChange = { customMarker = it },
                                    label = { Text("Otro...") },
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    singleLine = true
                                )
                            }
                        }
                    }
                    var markerExpanded by remember { mutableStateOf(false) }
                    var customMarker by remember { mutableStateOf("") }
                }

                item { SectionHeader(title = "Valor y unidad") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it },
                            label = { Text("Valor *") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        ExposedDropdownMenuBox(
                            expanded = { unitExpanded },
                            onExpandedChange = { unitExpanded = it }
                        ) { expanded ->
                            OutlinedTextField(
                                value = unit.symbol,
                                onValueChange = { unit = LabUnit.values().firstOrNull { it.symbol == it } ?: LabUnit.PG_ML },
                                label = { Text("Unidad") },
                                modifier = Modifier.weight(1f),
                                readOnly = true,
                                trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenu(expanded = expanded, onDismissRequest = { unitExpanded = false }) {
                                LabUnit.values().forEach { u ->
                                    DropdownMenuItem(onClick = { unit = u; unitExpanded = false }) { Text(text = u.symbol) }
                                }
                            }
                        }
                        var unitExpanded by remember { mutableStateOf(false) }
                    }
                }

                item { SectionHeader(title = "Fecha y hora") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            onValueChange = { /* date picker */ },
                            label = { Text("Fecha *") },
                            modifier = Modifier.weight(1f),
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) }
                        )
                        OutlinedTextField(
                            value = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                            onValueChange = { /* time picker */ },
                            label = { Text("Hora") },
                            modifier = Modifier.weight(1f),
                            readOnly = true
                        )
                    }
                }

                item { SectionHeader(title = "Laboratorio (opcional)") }
                item {
                    OutlinedTextField(
                        value = labName,
                        onValueChange = { labName = it },
                        label = { Text("Nombre del laboratorio") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item { SectionHeader(title = "Rango de referencia (opcional)") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = referenceRangeLow,
                            onValueChange = { referenceRangeLow = it },
                            label = { Text("Mín") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = referenceRangeHigh,
                            onValueChange = { referenceRangeHigh = it },
                            label = { Text("Máx") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        ExposedDropdownMenuBox(
                            expanded = { refUnitExpanded },
                            onExpandedChange = { refUnitExpanded = it }
                        ) { expanded ->
                            OutlinedTextField(
                                value = referenceRangeUnit.symbol,
                                onValueChange = { referenceRangeUnit = LabUnit.values().firstOrNull { it.symbol == it } ?: LabUnit.PG_ML },
                                label = { Text("Unidad") },
                                modifier = Modifier.weight(1f),
                                readOnly = true,
                                trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenu(expanded = expanded, onDismissRequest = { refUnitExpanded = false }) {
                                LabUnit.values().forEach { u ->
                                    DropdownMenuItem(onClick = { referenceRangeUnit = u; refUnitExpanded = false }) { Text(text = u.symbol) }
                                }
                            }
                        }
                        var refUnitExpanded by remember { mutableStateOf(false) }
                    }
                }

                item { SectionHeader(title = "Indicador") }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LabUnit.values().take(5).forEach { f ->
                            val selected = flag == f
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selected, onClick = { flag = f })
                                androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                                Text(text = f.displayName)
                            }
                        }
                    }
                }

                item { SectionHeader(title = "Contexto adicional") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = fasting, onCheckedChange = { fasting = it })
                            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                            Text("En ayunas")
                        }
                        OutlinedTextField(
                            value = cycleDay?.toString() ?: "",
                            onValueChange = { cycleDay = it.toIntOrNull() },
                            label = { Text("Día del ciclo") },
                            modifier = Modifier.width(120.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                item { SectionHeader(title = "Notas e interpretación") }
                item {
                    OutlinedTextField(
                        value = interpretation,
                        onValueChange = { interpretation = it },
                        label = { Text("Interpretación personal") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            }
        }
    }

    private fun validateForm(): Boolean {
        return marker.isNotBlank() && value.isNotBlank()
    }

    private fun saveResult() {
        val result = LabResult(
            marker = marker,
            value = value.toDoubleOrNull() ?: 0.0,
            unit = unit,
            date = date.atTime(time).atZone(ZoneId.systemDefault()).toInstant(),
            labName = labName.takeIf { it.isNotBlank() },
            referenceRangeLow = referenceRangeLow.toDoubleOrNull(),
            referenceRangeHigh = referenceRangeHigh.toDoubleOrNull(),
            referenceRangeUnit = if (referenceRangeLow.isNotBlank() && referenceRangeHigh.isNotBlank()) referenceRangeUnit else null,
            flag = flag,
            interpretation = interpretation.takeIf { it.isNotBlank() },
            notes = notes.takeIf { it.isNotBlank() },
            cycleDay = cycleDay,
            timeOfDay = time,
            fasting = fasting,
            source = source,
            createdAt = Instant.now()
        )
        viewModel.saveLabResult(result)
        onSave()
    }
}