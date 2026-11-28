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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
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
import com.trh.medtracker.data.local.entity.MedicationType
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.Chip
import com.trh.medtracker.presentation.common.EmptyStateCard
import com.trh.medtracker.presentation.common.LoadingOverlay
import com.trh.medtracker.presentation.common.SearchBar
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MedicationListViewModel @Inject constructor(
    private val medicationRepository: com.trh.medtracker.domain.model.RepositoryModels.MedicationRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<UiState<MedicationListState.Content>>(UiState.Loading())
    val uiState = _uiState

    var filter by mutableStateOf(MedicationListState.MedicationFilter.ACTIVE)
    var searchQuery by mutableStateOf("")

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading()
            val result = when (filter) {
                MedicationListState.MedicationFilter.ALL -> medicationRepository.getAll()
                MedicationListState.MedicationFilter.ACTIVE -> medicationRepository.getAllActive()
                MedicationListState.MedicationFilter.INACTIVE -> medicationRepository.getInactive()
                MedicationListState.MedicationFilter.LOW_STOCK -> medicationRepository.getLowStock()
                MedicationListState.MedicationFilter.EXPIRING -> medicationRepository.getExpiringSoon(30)
            }.first()

            _uiState.value = when (result) {
                is UiState.Success -> UiState.Success(MedicationListState.Content(result.data, filter, MedicationListState.MedicationSort.NAME))
                is UiState.Error -> UiState.Error(result.message, result.exception)
                else -> UiState.Loading()
            }
        }
    }

    fun onFilterChange(newFilter: MedicationListState.MedicationFilter) {
        filter = newFilter
        load()
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        if (query.isBlank()) load()
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch {
            medicationRepository.delete(id).getOrThrow()
            load()
        }
    }
}

@Composable
fun MedicationListScreen(
    viewModel: MedicationListViewModel,
    onAddMedication: () -> Unit,
    onMedicationClick: (Medication) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = "Mis medicamentos",
                actions = {
                    androidx.compose.material3.IconButton(onClick = { /* filter dialog */ }) {
                        Icon(Icons.Filled.FilterList, contentDescription = "Filtrar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMedication, containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir medicamento")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> LoadingOverlay()
                is UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load() })
                is UiState.Success -> MedicationListContent(
                    content = uiState.data,
                    searchQuery = viewModel.searchQuery,
                    onSearchChange = viewModel::onSearchChange,
                    onFilterChange = viewModel::onFilterChange,
                    onMedicationClick = onMedicationClick,
                    onDelete = viewModel::deleteMedication
                )
                is UiState.Empty -> EmptyScreen(message = uiState.message)
            }
        }
    }
}

@Composable
fun MedicationListContent(
    content: MedicationListState.Content,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFilterChange: (MedicationListState.MedicationFilter) -> Unit,
    onMedicationClick: (Medication) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        SearchBar(query = searchQuery, onQueryChange = onSearchChange, onClear = { onSearchChange("") }, modifier = Modifier.padding(16.dp))

        // Filter chips
        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MedicationListState.MedicationFilter.values().forEach { filter ->
                Chip(
                    label = filter.displayName,
                    selected = content.filter == filter,
                    onClick = { onFilterChange(filter) }
                )
            }
        }

        // List
        androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
        val filteredMeds = content.medications.filter { searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) }

        if (filteredMeds.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.Medication,
                title = "No hay medicamentos",
                subtitle = if (searchQuery.isNotBlank()) "Prueba otra búsqueda" else "Añade tu primer medicamento",
                actionText = "Añadir medicamento",
                onActionClick = onAddMedication // needs to be passed
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(filteredMeds) { med ->
                    MedicationCard(
                        medication = med,
                        onClick = { onMedicationClick(med) },
                        onDelete = { onDelete(med.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationCard(
    medication: Medication,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeColor = when (medication.type) {
        MedicationType.ESTRADIOL -> Color(0xFFE91E63)
        MedicationType.PROGESTERONE -> Color(0xFF9C27B0)
        MedicationType.TESTOSTERONE -> Color(0xFF2196F3)
        MedicationType.ANTI_ANDROGEN -> Color(0xFF673AB7)
        MedicationType.GNRH_ANALOG -> Color(0xFF00BCD4)
        else -> MaterialTheme.colorScheme.primary
    }

    val isLowStock = medication.currentStock <= medication.lowStockThreshold && medication.lowStockThreshold > 0

    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(typeColor.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape)
                    .padding(end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = medication.type.displayName[0].toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = typeColor)
            }

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(text = medication.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                androidx.compose.foundation.layout.Spacer(Modifier.height(2.dp))
                Text(
                    text = "${medication.displayDose} • ${medication.route.displayName} • ${medication.frequencyUnit.displayName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isLowStock) {
                    androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
                    androidx.compose.material3.Text(
                        text = "⚠ Stock bajo: ${medication.currentStock} unidades",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Status badge
            if (!medication.isActive) {
                androidx.compose.material3.Badge(
                    badgeContent = { Text("Inactivo", fontSize = 10.sp) },
                    colors = androidx.compose.material3.BadgeDefaults.badgeColors(
                        containerColor = MaterialTheme.colorScheme.outlineVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp))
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

@Composable
fun EmptyScreen(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MedicationListState() = com.trh.medtracker.domain.model.UiState