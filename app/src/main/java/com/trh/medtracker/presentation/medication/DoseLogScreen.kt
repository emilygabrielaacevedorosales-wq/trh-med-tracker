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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Row
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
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
import com.trh.medtracker.data.local.entity.DoseEvent
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.presentation.common.getDoseStatusIcon
import com.trh.medtracker.data.local.entity.InjectionSite
import com.trh.medtracker.data.local.entity.Medication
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
class DoseLogViewModel @Inject constructor(
    private val doseEventRepository: com.trh.medtracker.domain.model.RepositoryModels.DoseEventRepository,
    private val doseScheduleRepository: com.trh.medtracker.domain.model.RepositoryModels.DoseScheduleRepository,
    private val doseScheduler: com.trh.medtracker.domain.scheduler.DoseScheduler
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<Medication?>>(UiState.Loading())
    val uiState = _uiState

    fun loadMedication(medicationId: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            // In real implementation, use medicationRepository
            _uiState.value = UiState.Success(null) // placeholder
        }
    }

    fun logDose(
        scheduleId: String,
        medicationId: String,
        takenAt: Instant,
        doseAmount: Double,
        doseUnit: String,
        status: DoseStatus,
        injectionSite: InjectionSite?,
        painLevel: Int?,
        withFood: Boolean,
        moodBefore: Int?,
        moodAfter: Int?,
        notes: String?
    ) {
        viewModelScope.launch {
            val event = DoseEvent(
                medicationId = medicationId,
                scheduleId = scheduleId,
                takenAt = takenAt,
                scheduledAt = takenAt, // TODO: get from schedule
                doseAmount = doseAmount,
                doseUnit = doseUnit,
                status = status,
                injectionSite = injectionSite,
                painLevel = painLevel,
                withFood = withFood,
                moodBefore = moodBefore,
                moodAfter = moodAfter,
                notes = notes,
                createdAt = Instant.now()
            )
            doseEventRepository.insert(event).getOrThrow()
            doseScheduleRepository.updateStatus(scheduleId, status).getOrThrow()
            // Trigger reschedule
            doseScheduler.generateScheduleForMedication(medicationId).collect { }
        }
    }
}

@Composable
fun DoseLogScreen(
    viewModel: DoseLogViewModel,
    scheduleId: String,
    medicationId: String,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Form state
    var takenAt by remember { mutableStateOf(Instant.now()) }
    var doseAmount by remember { mutableStateOf("") }
    var doseUnit by remember { mutableStateOf("mg") }
    var status by remember { mutableStateOf(DoseStatus.TAKEN) }
    var injectionSite by remember { mutableStateOf<InjectionSite?>(null) }
    var painLevel by remember { mutableStateOf<Int?>(null) }
    var withFood by remember { mutableStateOf(false) }
    var moodBefore by remember { mutableStateOf<Int?>(null) }
    var moodAfter by remember { mutableStateOf<Int?>(null) }
    var notes by remember { mutableStateOf("") }
    var showSiteDialog by remember { mutableStateOf(false) }
    var showPainDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Registrar dosis",
                showBack = true,
                onBack = onCancel,
                actions = {
                    IconButton(onClick = {
                        if (validateForm()) {
                            saveDose()
                        }
                    }) {
                        Icon(Icons.Filled.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                item { SectionHeader(title = "Cuándo") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = takenAt.atZone(ZoneId.systemDefault()).toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            onValueChange = { /* date picker */ },
                            label = { Text("Fecha") },
                            modifier = Modifier.weight(1f),
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) }
                        )
                        OutlinedTextField(
                            value = takenAt.atZone(ZoneId.systemDefault()).toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                            onValueChange = { /* time picker */ },
                            label = { Text("Hora") },
                            modifier = Modifier.weight(1f),
                            readOnly = true
                        )
                    }
                }

                item { SectionHeader(title = "Estado") }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DoseStatus.values().forEach { s ->
                            val selected = status == s
                            androidx.compose.material3.FilterChip(
                                selected = selected,
                                onClick = { status = s },
                                label = { Text(s.displayName) },
                                leadingIcon = { Icon(getDoseStatusIcon(s), contentDescription = null) },
                                colors = androidx.compose.material3.FilterChipDefaults.colors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        }
                    }
                }

                if (status == DoseStatus.TAKEN || status == DoseStatus.PARTIAL) {
                    item { SectionHeader(title = "Dosis tomada") }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = doseAmount,
                                onValueChange = { doseAmount = it },
                                label = { Text("Cantidad *") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = doseUnit,
                                onValueChange = { doseUnit = it },
                                label = { Text("Unidad") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("¿Con comida?", fontSize = 16.sp)
                            Checkbox(checked = withFood, onCheckedChange = { withFood = it })
                        }
                    }
                }

                // Injection site (for injectables)
                item {
                    val showSite = injectionSite != null || showSiteDialog
                    if (showSite) {
                        SectionHeader(title = "Sitio de inyección")
                    }
                }
                if (injectionSite != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { showSiteDialog = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp).padding(end = 12.dp))
                                    Column {
                                        Text(text = injectionSite!!.displayName, fontSize = 16.sp)
                                        Text(text = injectionSite!!.bodyRegion, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }
                        }
                    }
                }

                // Pain level
                if (painLevel != null || showPainDialog) {
                    item {
                        SectionHeader(title = "Nivel de dolor (0-10)")
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Slider(
                                    value = (painLevel ?: 0).toFloat(),
                                    onValueChange = { painLevel = it.roundToInt() },
                                    valueRange = 0f..10f,
                                    steps = 10
                                )
                                Text(text = "Dolor: ${painLevel ?: 0}/10", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                // Mood tracking
                item { SectionHeader(title = "Estado de ánimo") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MoodSelector(label = "Antes", value = moodBefore, onValueChange = { moodBefore = it })
                        MoodSelector(label = "Después", value = moodAfter, onValueChange = { moodAfter = it })
                    }
                }

                item { SectionHeader(title = "Notas") }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                }
            }
        }
    }

    // Site selection dialog
    if (showSiteDialog) {
        SiteSelectionDialog(
            selectedSite = injectionSite,
            onSelect = { site ->
                injectionSite = site
                showSiteDialog = false
            },
            onDismiss = { showSiteDialog = false }
        )
    }

    private fun validateForm(): Boolean {
        if (status == DoseStatus.TAKEN || status == DoseStatus.PARTIAL) {
            return doseAmount.isNotBlank()
        }
        return true
    }

    private fun saveDose() {
        viewModel.logDose(
            scheduleId = scheduleId,
            medicationId = medicationId,
            takenAt = takenAt,
            doseAmount = doseAmount.toDoubleOrNull() ?: 0.0,
            doseUnit = doseUnit,
            status = status,
            injectionSite = injectionSite,
            painLevel = painLevel,
            withFood = withFood,
            moodBefore = moodBefore,
            moodAfter = moodAfter,
            notes = notes.takeIf { it.isNotBlank() }
        )
        onSave()
    }
}

@Composable
fun MoodSelector(
    label: String,
    value: Int?,
    onValueChange: (Int?) -> Unit
) {
    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            (1..5).forEach { i ->
                val selected = value == i
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            androidx.compose.foundation.shape.CircleShape
                        )
                        .fillMaxWidth()
                        .clickable { onValueChange(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "$i", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun SiteSelectionDialog(
    selectedSite: InjectionSite?,
    onSelect: (InjectionSite) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar sitio de inyección") },
        text = {
            Column(modifier = Modifier.width(300.dp)) {
                InjectionSite.values().forEach { site ->
                    val selected = selectedSite == site
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelect(site) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 12.dp))
                            Text(text = site.displayName, fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp))
                        }
                        Text(text = site.bodyRegion, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 12.dp))
                    }
                }
            }
        }
    )
}