package com.trh.medtracker.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trh.medtracker.data.local.entity.AlertSeverity
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medracker.domain.model.UiState
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToMedications: () -> Unit,
    onNavigateToLabs: () -> Unit,
    onNavigateToAdherence: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scaffoldState = remember { androidx.compose.material3.ScaffoldState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        scaffoldState = scaffoldState,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("TRH Med Tracker", fontWeight = FontWeight.Medium) },
                actions = {
                    IconButton(onClick = { onNavigateToSettings() }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        },
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = { onNavigateToMedications() },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir medicamento")
            }
        },
        bottomBar = {
            androidx.compose.material3.NavigationBar {
                NavBarItem("Inicio", Icons.Filled.Home, selected = true, onClick = {})
                NavBarItem("Medicamentos", Icons.Filled.Medication, selected = false, onClick = onNavigateToMedications)
                NavBarItem("Análisis", Icons.Filled.Science, selected = false, onClick = onNavigateToLabs)
                NavBarItem("Adherencia", Icons.Filled.TrendingUp, selected = false, onClick = onNavigateToAdherence)
                NavBarItem("Ajustes", Icons.Filled.Settings, selected = false, onClick = onNavigateToSettings)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is UiState.Loading -> {
                    CenteredCircularProgress()
                }
                is UiState.Error -> {
                    ErrorScreen(message = uiState.message, onRetry = { viewModel.loadData() })
                }
                is UiState.Success -> {
                    HomeContent(
                        content = uiState.data,
                        onNavigateToMedications = onNavigateToMedications,
                        onNavigateToLabs = onNavigateToLabs,
                        onNavigateToAdherence = onNavigateToAdherence,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                is UiState.Empty -> {
                    EmptyScreen(message = uiState.message)
                }
            }
        }
    }
}

@Composable
fun NavBarItem(
    label: String,
    icon: androidx.compose.material.icons.Icons.Filled,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        },
        label = {
            Text(text = label, fontSize = 10.sp, maxLines = 1)
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
fun HomeContent(
    content: UiState.HomeState.Content,
    onNavigateToMedications: () -> Unit,
    onNavigateToLabs: () -> Unit,
    onNavigateToAdherence: () -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp, bottom = 100.dp), // Bottom padding for FAB + nav bar
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        // Today Progress Card
        item {
            TodayProgressCard(progress = content.todayProgress)
        }

        // Adherence Summary Card
        item {
            AdherenceSummaryCard(summary = content.adherenceSummary)
        }

        // Upcoming Doses
        if (content.upcomingDoses.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Próximas dosis",
                    actionText = "Ver todo",
                    onActionClick = onNavigateToMedications
                )
            }
            items(content.upcomingDoses.take(5)) { doseWithMed ->
                DoseScheduleCard(
                    schedule = doseWithMed.schedule,
                    medication = doseWithMed.medication,
                    onTakenClick = { viewModel.onDoseTaken(doseWithMed.schedule.id, doseWithMed.medication.id) },
                    onSkipClick = { viewModel.onDoseSkipped(doseWithMed.schedule.id) }
                )
            }
        } else {
            item {
                EmptyStateCard(
                    title = "No hay dosis programadas",
                    subtitle = "Añade tu primer medicamento para empezar",
                    actionText = "Añadir medicamento",
                    onActionClick = onNavigateToMedications
                )
            }
        }

        // Low Stock Alerts
        if (content.lowStockMeds.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Stock bajo",
                    actionText = "Ver medicamentos",
                    onActionClick = onNavigateToMedications
                )
            }
            items(content.lowStockMeds) { med ->
                LowStockCard(medication = med)
            }
        }

        // Critical Alerts
        if (content.criticalAlerts.isNotEmpty()) {
            item {
                SectionHeader(title = "Alertas")
            }
            items(content.criticalAlerts) { alert ->
                AlertCard(alert = alert)
            }
        }
    }
}

@Composable
fun TodayProgressCard(progress: UiState.HomeState.TodayProgress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Progreso de hoy",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${progress.taken} de ${progress.totalScheduled}",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${progress.adherencePercent}% adherencia",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProgressStat("Tomadas", progress.taken.toString(), MaterialTheme.colorScheme.primary)
                ProgressStat("Pendientes", progress.pending.toString(), MaterialTheme.colorScheme.secondary)
                ProgressStat("Vencidas", progress.overdue.toString(), MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ProgressStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(2.dp))
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AdherenceSummaryCard(summary: UiState.HomeState.AdherenceSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Adherencia", fontSize = 18.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AdherenceStat(
                    label = "Semanal",
                    value = "${(summary.weeklyRate * 100).roundToInt()}%",
                    trend = summary.trend
                )
                AdherenceStat(
                    label = "Mensual",
                    value = "${(summary.monthlyRate * 100).roundToInt()}%",
                    trend = UiState.HomeState.TrendDirection.STABLE
                )
            }
        }
    }
}

@Composable
fun AdherenceStat(label: String, value: String, trend: UiState.HomeState.TrendDirection) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (trend) {
                UiState.HomeState.TrendDirection.IMPROVING -> Icon(Icons.Filled.TrendingUp, contentDescription = "Mejorando", tint = MaterialTheme.colorScheme.primary)
                UiState.HomeState.TrendDirection.DECLINING -> Icon(Icons.Filled.TrendingDown, contentDescription = "Empeorando", tint = MaterialTheme.colorScheme.error)
                UiState.HomeState.TrendDirection.STABLE -> Icon(Icons.Filled.Remove, contentDescription = "Estable", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(4.dp))
            Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionHeader(title: String, actionText: String = "", onActionClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        if (actionText.isNotBlank() && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionText, fontSize = 14.sp)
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = medication.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${medication.displayDose} • ${medication.route.displayName}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = schedule.scheduledTime.formatTime(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTakenClick,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Tomada")
                }
                Button(
                    onClick = onSkipClick,
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Omitir")
                }
            }
        }
    }
}

@Composable
fun LowStockCard(medication: Medication) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Inventory,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp).padding(end = 12.dp)
            )
            Column {
                Text(text = medication.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "Stock: ${medication.currentStock} (umbral: ${medication.lowStockThreshold})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun AlertCard(alert: UiState.Alert) {
    val (icon, color) = when (alert.severity) {
        AlertSeverity.CRITICAL -> Icons.Filled.Error to MaterialTheme.colorScheme.error
        AlertSeverity.WARNING -> Icons.Filled.Warning to MaterialTheme.colorScheme.warning
        else -> Icons.Filled.Info to MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp).padding(end = 12.dp)
            )
            Column {
                Text(text = alert.title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(text = alert.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onActionClick) {
                Text(actionText)
            }
        }
    }
}

@Composable
fun CenteredCircularProgress() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(16.dp))
            Text(text = "Error", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(text = message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
fun EmptyScreen(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}