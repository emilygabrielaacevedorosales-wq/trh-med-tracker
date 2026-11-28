package com.trh.medtracker.presentation.medication

import android.app.DatePickerDialog
import android.content.Context
import android.widget.TimePicker
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilledButton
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.trh.medtracker.data.local.entity.FrequencyUnit
import com.trh.medtracker.data.local.entity.InjectionSite
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.MedicationType
import com.trh.medtracker.data.local.entity.Route
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medracker.domain.model.UiState
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AddEditMedicationViewModel @Inject constructor(
    private val medicationRepository: com.trh.medtracker.domain.model.RepositoryModels.MedicationRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<Medication?>>(UiState.Loading())
    val uiState = _uiState

    private var medicationId: String? = null

    fun load(medicationId: String?) {
        this.medicationId = medicationId
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            if (medicationId != null) {
                val result = medicationRepository.getById(medicationId).first()
                _uiState.value = when (result) {
                    is UiState.Success -> UiState.Success(result.data)
                    is UiState.Error -> UiState.Error(result.message, result.exception)
                    else -> UiState.Loading()
                }
            } else {
                _uiState.value = UiState.Success(null)
            }
        }
    }

    fun saveMedication(medication: Medication) {
        viewModelScope.launch {
            val result = if (medicationId != null) {
                medicationRepository.update(medication.copy(id = medicationId!!, updatedAt = Instant.now()))
            } else {
                medicationRepository.insert(medication.copy(createdAt = Instant.now(), updatedAt = Instant.now()))
            }
            result.getOrThrow()
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun AddEditMedicationScreen(
    viewModel: AddEditMedicationViewModel,
    medicationId: String?,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scaffoldState = remember { androidx.compose.material3.ScaffoldState() }

    // Form state
    var name by remember { mutableStateOf("") }
    var genericName by remember { mutableStateOf("") }
    var brandName by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MedicationType.ESTRADIOL) }
    var strength by remember { mutableStateOf("") }
    var strengthUnit by remember { mutableStateOf("mg") }
    var route by remember { mutableStateOf(Route.ORAL) }
    var doseAmount by remember { mutableStateOf("") }
    var doseUnit by remember { mutableStateOf("mg") }
    var frequencyUnit by remember { mutableStateOf(FrequencyUnit.DAILY) }
    var frequencyValue by remember { mutableStateOf(1) }
    var timeOfDay by remember { mutableStateOf("08:00") }
    var withFood by remember { mutableStateOf(false) }
    var instructions by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var isActive by remember { mutableStateOf(true) }
    var isPrn by remember { mutableStateOf(false) }
    var currentStock by remember { mutableStateOf(0) }
    var lowStockThreshold by remember { mutableStateOf(5) }
    var refillReminderDays by remember { mutableStateOf(14) }
    var requiresSiteRotation by remember { mutableStateOf(false) }
    var allowedSites by remember { mutableStateOf<MutableSet<InjectionSite>>(mutableSetOf()) }

    // Load existing medication
    LaunchedEffect(medicationId) {
        viewModel.load(medicationId)
    }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            uiState.data?.let { med ->
                name = med.name
                genericName = med.genericName ?: ""
                brandName = med.brandName ?: ""
                type = med.type
                strength = med.strength.toString()
                strengthUnit = med.strengthUnit
                route = med.route
                doseAmount = med.doseAmount.toString()
                doseUnit = med.doseUnit
                frequencyUnit = med.frequencyUnit
                frequencyValue = med.frequencyValue
                timeOfDay = med.timeOfDay
                withFood = med.withFood
                instructions = med.instructions ?: ""
                startDate = med.startDate.atZone(ZoneId.systemDefault()).toLocalDate()
                endDate = med.endDate?.atZone(ZoneId.systemDefault()).toLocalDate()
                isActive = med.isActive
                isPrn = med.isPrn
                currentStock = med.currentStock
                lowStockThreshold = med.lowStockThreshold
                refillReminderDays = med.refillReminderDays
                requiresSiteRotation = med.requiresSiteRotation
                allowedSites = mutableSetOf() // TODO: load from entity
            }
        }
    }

    val isEditing = medicationId != null

    Scaffold(
        scaffoldState = scaffoldState,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = if (isEditing) "Editar medicamento" else "Nuevo medicamento",
                showBack = true,
                onBack = onCancel,
                actions = {
                    IconButton(onClick = {
                        if (validateForm()) {
                            saveMedication()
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
                // Basic info section
                item { SectionHeader(title = "Información básica") }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = genericName,
                        onValueChange = { genericName = it },
                        label = { Text("Nombre genérico") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = brandName,
                        onValueChange = { brandName = it },
                        label = { Text("Marca comercial") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    TypeSelector(selectedType = type, onTypeChange = { type = it })
                }

                // Strength section
                item { SectionHeader(title = "Concentración") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = strength,
                            onValueChange = { strength = it },
                            label = { Text("Valor *") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        ExposedDropdownMenuBox(
                            expanded = { strengthUnitExpanded },
                            onExpandedChange = { strengthUnitExpanded = it }
                        ) { expanded ->
                            OutlinedTextField(
                                value = strengthUnit,
                                onValueChange = { strengthUnit = it },
                                label = { Text("Unidad") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenu(expanded = expanded, onDismissRequest = { strengthUnitExpanded = false }) {
                                listOf("mg", "mcg", "mg/mL", "UI", "g", "%").forEach { unit ->
                                    DropdownMenuItem(onClick = { strengthUnit = unit; strengthUnitExpanded = false }) {
                                        Text(text = unit)
                                    }
                                }
                            }
                        }
                        var strengthUnitExpanded by remember { mutableStateOf(false) }
                    }
                }

                // Route section
                item { SectionHeader(title = "Vía de administración") }
                item { RouteSelector(selectedRoute = route, onRouteChange = { route = it }) }

                // Dosing section
                item { SectionHeader(title = "Dosis y frecuencia") }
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
                item { FrequencySelector(selectedFreq = frequencyUnit, onFreqChange = { frequencyUnit = it }, frequencyValue = frequencyValue, onValueChange = { frequencyValue = it }) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = { timeExpanded },
                            onExpandedChange = { timeExpanded = it }
                        ) { expanded ->
                            OutlinedTextField(
                                value = timeOfDay,
                                onValueChange = { timeOfDay = it },
                                label = { Text("Hora *") },
                                modifier = Modifier.weight(1f),
                                readOnly = true,
                                trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            // Time picker would go here
                        }
                        var timeExpanded by remember { mutableStateOf(false) }
                        androidx.compose.material3.TextButton(onClick = { /* add another time */ }) {
                            Text("+ Hora")
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Con comida", fontSize = 16.sp)
                        Checkbox(checked = withFood, onCheckedChange = { withFood = it })
                    }
                }
                item {
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instrucciones") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }

                // Dates section
                item { SectionHeader(title = "Fechas") }
                item { DateSelector(label = "Fecha de inicio *", date = startDate, onDateChange = { startDate = it }) }
                item { DateSelector(label = "Fecha de fin (opcional)", date = endDate, onDateChange = { endDate = it }, optional = true) }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Activo", fontSize = 16.sp)
                        Checkbox(checked = isActive, onCheckedChange = { isActive = it })
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Según necesidad (PRN)", fontSize = 16.sp)
                        Checkbox(checked = isPrn, onCheckedChange = { isPrn = it })
                    }
                }

                // Inventory section
                item { SectionHeader(title = "Inventario") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = currentStock.toString(),
                            onValueChange = { currentStock = it.toIntOrNull() ?: 0 },
                            label = { Text("Stock actual") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lowStockThreshold.toString(),
                            onValueChange = { lowStockThreshold = it.toIntOrNull() ?: 5 },
                            label = { Text("Avisar si ≤") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = refillReminderDays.toString(),
                            onValueChange = { refillReminderDays = it.toIntOrNull() ?: 14 },
                            label = { Text("Recordar recarga (días)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                // Injection sites section
                if (route in setOf(Route.INJECTION_IM, Route.INJECTION_SC)) {
                    item { SectionHeader(title = "Sitios de inyección") }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rotar sitios", fontSize = 16.sp)
                            Checkbox(checked = requiresSiteRotation, onCheckedChange = { requiresSiteRotation = it })
                        }
                    }
                    if (requiresSiteRotation) {
                        item { InjectionSiteSelector(selectedSites = allowedSites) }
                    }
                }
            }
        }
    }

    private fun validateForm(): Boolean {
        return name.isNotBlank() && strength.isNotBlank() && doseAmount.isNotBlank() && timeOfDay.isNotBlank()
    }

    private fun saveMedication() {
        val med = Medication(
            name = name,
            genericName = genericName.takeIf { it.isNotBlank() },
            brandName = brandName.takeIf { it.isNotBlank() },
            type = type,
            strength = strength.toDoubleOrNull() ?: 0.0,
            strengthUnit = strengthUnit,
            route = route,
            doseAmount = doseAmount.toDoubleOrNull() ?: 0.0,
            doseUnit = doseUnit,
            frequencyUnit = frequencyUnit,
            frequencyValue = frequencyValue,
            timeOfDay = timeOfDay,
            withFood = withFood,
            instructions = instructions.takeIf { it.isNotBlank() },
            startDate = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            endDate = endDate?.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            isActive = isActive,
            isPrn = isPrn,
            currentStock = currentStock,
            lowStockThreshold = lowStockThreshold,
            refillReminderDays = refillReminderDays,
            requiresSiteRotation = requiresSiteRotation,
            // allowedSites = allowedSites.toList()
        )
        viewModel.saveMedication(med)
        onSave()
    }
}

@Composable
fun TypeSelector(selectedType: MedicationType, onTypeChange: (MedicationType) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(MedicationType.values()) { t ->
            val selected = selectedType == t
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = { onTypeChange(t) })
                    androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                    Text(text = t.displayName, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun RouteSelector(selectedRoute: Route, onRouteChange: (Route) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Route.values()) { r ->
            val selected = selectedRoute == r
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = { onRouteChange(r) })
                    androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                    Text(text = r.displayName, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun FrequencySelector(
    selectedFreq: FrequencyUnit,
    onFreqChange: (FrequencyUnit) -> Unit,
    frequencyValue: Int,
    onValueChange: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FrequencyUnit.values()) { f ->
            val selected = selectedFreq == f
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = { onFreqChange(f) })
                    androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                    Column {
                        Text(text = f.displayName, fontSize = 16.sp)
                        if (f == FrequencyUnit.EVERY_X_DAYS) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "Cada", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedTextField(
                                    value = frequencyValue.toString(),
                                    onValueChange = { onValueChange(it.toIntOrNull() ?: 1) },
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                                Text(text = "días", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelector(
    label: String,
    date: LocalDate?,
    onDateChange: (LocalDate?) -> Unit,
    optional: Boolean = false
) {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val displayText = date?.format(formatter) ?: (if (optional) "Seleccionar fecha" else "")

    OutlinedTextField(
        value = displayText,
        onValueChange = { /* handled by click */ },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
        onClick = { /* DatePickerDialog */ }
    )
}

@Composable
fun InjectionSiteSelector(selectedSites: MutableSet<InjectionSite>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(InjectionSite.values()) { site ->
            val selected = site in selectedSites
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        RoundedCornerShape(12.dp)
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = selected, onCheckedChange = {
                        if (it) selectedSites.add(site) else selectedSites.remove(site)
                    })
                    androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                    Text(text = site.displayName, fontSize = 16.sp)
                }
                Text(text = site.bodyRegion, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}