package com.trh.medtracker.presentation.settings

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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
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
import com.trh.medtracker.data.local.entity.AppSettings
import com.trh.medtracker.data.local.entity.AppTheme
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.presentation.common.SectionHeader
import com.trh.medtracker.presentation.common.TopAppBar
import com.trh.medtracker.util.ExtensionsKt
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appSettingsRepository: com.trh.medtracker.domain.model.RepositoryModels.AppSettingsRepository
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.compose.runtime.MutableStateFlow<com.trh.medracker.domain.model.UiState<SettingsState.Content>>(com.trh.medracker.domain.model.UiState.Loading())
    val uiState = _uiState

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val result = appSettingsRepository.get().first()
            _uiState.value = when (result) {
                is com.trh.medracker.domain.model.UiState.Success -> com.trh.medracker.domain.model.UiState.Success(SettingsState.Content(result.data))
                is com.trh.medracker.domain.model.UiState.Error -> com.trh.medracker.domain.model.UiState.Error(result.message, result.exception)
                else -> com.trh.medracker.domain.model.UiState.Loading()
            }
        }
    }

    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            appSettingsRepository.updateTheme(theme).getOrThrow()
            load()
        }
    }

    fun updateBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            appSettingsRepository.updateBiometricEnabled(enabled).getOrThrow()
            load()
        }
    }

    fun updateDiscreteMode(enabled: Boolean, appName: String, iconName: String) {
        viewModelScope.launch {
            appSettingsRepository.updateDiscreteMode(enabled, appName, iconName).getOrThrow()
            load()
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            appSettingsRepository.updateNotificationsEnabled(enabled).getOrThrow()
            load()
        }
    }

    fun updateQuietHours(enabled: Boolean, start: String, end: String) {
        viewModelScope.launch {
            appSettingsRepository.updateQuietHours(enabled, start, end).getOrThrow()
            load()
        }
    }

    fun updateLocale(language: String, region: String) {
        viewModelScope.launch {
            appSettingsRepository.updateLocale(language, region).getOrThrow()
            load()
        }
    }

    fun exportData(format: AppSettings.ExportFormat) {
        viewModelScope.launch {
            // TODO: Implement export
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = "Ajustes", showBack = true, onBack = onClose)
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (uiState) {
                is com.trh.medracker.domain.model.UiState.Loading -> {
                    androidx.compose.material3.Card(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                }
                is com.trh.medracker.domain.model.UiState.Success -> SettingsContent(
                    settings = uiState.data.settings,
                    onThemeChange = viewModel::updateTheme,
                    onBiometricChange = viewModel::updateBiometricEnabled,
                    onDiscreteModeChange = viewModel::updateDiscreteMode,
                    onNotificationsChange = viewModel::updateNotificationsEnabled,
                    onQuietHoursChange = viewModel::updateQuietHours,
                    onLocaleChange = viewModel::updateLocale,
                    onExport = viewModel::exportData
                )
                is com.trh.medracker.domain.model.UiState.Error -> ErrorScreen(message = uiState.message, onRetry = { viewModel.load() })
            }
        }
    }
}

@Composable
fun SettingsContent(
    settings: AppSettings,
    onThemeChange: (AppTheme) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onDiscreteModeChange: (Boolean, String, String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onQuietHoursChange: (Boolean, String, String) -> Unit,
    onLocaleChange: (String, String) -> Unit,
    onExport: (AppSettings.ExportFormat) -> Unit
) {
    var showDiscreteConfirm by remember { mutableStateOf(false) }
    var discreteAppName by remember { mutableStateOf(settings.discreteAppName) }
    var discreteIconName by remember { mutableStateOf(settings.discreteIconName) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Appearance
        item { SectionHeader(title = "Apariencia") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Tema", fontSize = 16.sp)
                            Text(text = "Apariencia de la app", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        androidx.compose.material3.SegmentedButton(
                            selected = { settings.theme == it },
                            onClick = onThemeChange,
                            single = setOf(AppTheme.SYSTEM, AppTheme.LIGHT, AppTheme.DARK)
                        ) { theme ->
                            androidx.compose.material3.SegmentedButtonDefaults.Icon(
                                icon = { Icon(theme.icon, contentDescription = null) },
                                label = { Text(theme.displayName) }
                            )
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Tamaño de fuente", fontSize = 16.sp)
                            Text(text = "Ajusta el tamaño del texto", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        androidx.compose.material3.Slider(
                            value = settings.fontScale,
                            onValueChange = { /* update */ },
                            valueRange = 0.85f..1.3f,
                            steps = 5
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Modo compacto", fontSize = 16.sp)
                            Text(text = "Reduce el espaciado", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.compactMode, onCheckedChange = { /* update */ })
                    }
                }
            }
        }

        // Notifications
        item { SectionHeader(title = "Notificaciones") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Activar notificaciones",
                        subtitle = "Recibe recordatorios de dosis y alertas",
                        trailing = { Switch(checked = settings.notificationsEnabled, onCheckedChange = onNotificationsChange) }
                    )
                    Divider()
                    SettingRow(
                        title = "Recordar antes de la dosis",
                        subtitle = settings.reminderTiming.displayName,
                        trailing = {
                            ExposedDropdownMenuBox(
                                expanded = { reminderExpanded },
                                onExpandedChange = { reminderExpanded = it }
                            ) { expanded ->
                                OutlinedTextField(
                                    value = settings.reminderTiming.displayName,
                                    onValueChange = { /* update */ },
                                    label = { Text("Timing") },
                                    readOnly = true,
                                    trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                                )
                                DropdownMenu(expanded = expanded, onDismissRequest = { reminderExpanded = false }) {
                                    com.trh.medtracker.data.local.entity.NotificationTiming.values().forEach { t ->
                                        DropdownMenuItem(onClick = { /* update */ reminderExpanded = false }) {
                                            Text(text = t.displayName)
                                        }
                                    }
                                }
                            }
                            var reminderExpanded by remember { mutableStateOf(false) }
                        }
                    )
                    Divider()
                    SettingRow(
                        title = "Horario silencioso",
                        subtitle = if (settings.quietHoursEnabled) "${settings.quietHoursStart} - ${settings.quietHoursEnd}" else "Desactivado",
                        trailing = { Switch(checked = settings.quietHoursEnabled, onCheckedChange = { enabled -> onQuietHoursChange(enabled, settings.quietHoursStart, settings.quietHoursEnd) }) }
                    )
                    if (settings.quietHoursEnabled) {
                        Divider()
                        SettingRow(
                            title = "Alertas críticas rompen silencio",
                            subtitle = "Sonido y vibración incluso en horario silencioso",
                            trailing = { Switch(checked = settings.criticalAlertsOverrideQuiet, onCheckedChange = { /* update */ }) }
                        )
                    }
                    Divider()
                    SettingRow(
                        title = "Duración de posponer",
                        subtitle = "${settings.snoozeDurationMinutes} min",
                        trailing = { /* slider */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Máx. posposiciones por dosis",
                        subtitle = "${settings.maxSnoozeCount}",
                        trailing = { /* stepper */ }
                    )
                }
            }
        }

        // Privacy & Security
        item { SectionHeader(title = "Privacidad y seguridad") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Bloqueo biométrico",
                        subtitle = "Huella/Face ID al abrir la app",
                        trailing = { Switch(checked = settings.biometricEnabled, onCheckedChange = onBiometricChange) }
                    )
                    if (settings.biometricEnabled) {
                        Divider()
                        SettingRow(
                            title = "Tiempo de espera",
                            subtitle = "${settings.biometricTimeoutMinutes} min",
                            trailing = { /* stepper */ }
                        )
                    }
                    Divider()
                    SettingRow(
                        title = "Bloquear al minimizar",
                        subtitle = "Requiere autenticación al volver a la app",
                        trailing = { Switch(checked = settings.lockOnBackground, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Cifrar datos locales",
                        subtitle = "Encripta la base de datos con SQLCipher",
                        trailing = { Switch(checked = settings.encryptData, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Modo discreto",
                        subtitle = if (settings.discreteModeEnabled) "Activo: ${settings.discreteAppName}" else "Desactivado",
                        trailing = {
                            Switch(checked = settings.discreteModeEnabled, onCheckedChange = { enabled ->
                                if (enabled) showDiscreteConfirm = true else onDiscreteModeChange(false, "", "")
                            })
                        }
                    )
                }
            }
        }

        // Discrete mode dialog
        if (showDiscreteConfirm) {
            DiscreteModeDialog(
                currentName = discreteAppName,
                currentIcon = discreteIconName,
                onConfirm = { name, icon ->
                    onDiscreteModeChange(true, name, icon)
                    showDiscreteConfirm = false
                },
                onDismiss = { showDiscreteConfirm = false }
            )
        }

        // Labs
        item { SectionHeader(title = "Análisis") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Sistema de unidades",
                        subtitle = settings.labUnitSystem.displayName,
                        trailing = {
                            ExposedDropdownMenuBox(
                                expanded = { unitExpanded },
                                onExpandedChange = { unitExpanded = it }
                            ) { expanded ->
                                OutlinedTextField(
                                    value = settings.labUnitSystem.displayName,
                                    onValueChange = { /* update */ },
                                    label = { Text("Unidades") },
                                    readOnly = true,
                                    trailingIcon = { Icon(if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ArrowDropDown, contentDescription = null) }
                                )
                                DropdownMenu(expanded = expanded, onDismissRequest = { unitExpanded = false }) {
                                    AppSettings.UnitSystem.values().forEach { u ->
                                        DropdownMenuItem(onClick = { /* update */ unitExpanded = false }) {
                                            Text(text = u.displayName)
                                        }
                                    }
                                }
                            }
                            var unitExpanded by remember { mutableStateOf(false) }
                        }
                    )
                    Divider()
                    SettingRow(
                        title = "Interpretación automática",
                        subtitle = "Colorea valores fuera de rango según WPATH",
                        trailing = { Switch(checked = settings.autoInterpretLabs, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Recordar análisis cada",
                        subtitle = "${settings.labReminderDays} días",
                        trailing = { /* stepper */ }
                    )
                }
            }
        }

        // Injections
        item { SectionHeader(title = "Inyecciones") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Forzar rotación de sitios",
                        subtitle = "Evita repetir el mismo sitio consecutivamente",
                        trailing = { Switch(checked = settings.enforceSiteRotation, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Días de enfriamiento",
                        subtitle = "${settings.siteCooldownDays} días antes de repetir sitio",
                        trailing = { /* stepper */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Seguimiento de dolor",
                        subtitle = "Registra nivel de dolor (0-10) en cada inyección",
                        trailing = { Switch(checked = settings.showPainTracking, onCheckedChange = { /* update */ }) }
                    )
                }
            }
        }

        // Sync & Backup
        item { SectionHeader(title = "Sincronización y respaldo") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Sincronización automática",
                        subtitle = "Backup a GitHub Gist",
                        trailing = { Switch(checked = settings.syncEnabled, onCheckedChange = { /* update */ }) }
                    )
                    if (settings.syncEnabled) {
                        Divider()
                        SettingRow(
                            title = "Frecuencia",
                            subtitle = "Cada ${settings.syncFrequencyHours} horas",
                            trailing = { /* stepper */ }
                        )
                        Divider()
                        SettingRow(
                            title = "Solo en WiFi",
                            subtitle = "Evita usar datos móviles",
                            trailing = { Switch(checked = settings.syncWifiOnly, onCheckedChange = { /* update */ }) }
                        )
                    }
                    Divider()
                    ExportButton(format = AppSettings.ExportFormat.PDF, onClick = { onExport(AppSettings.ExportFormat.PDF) })
                    ExportButton(format = AppSettings.ExportFormat.JSON, onClick = { onExport(AppSettings.ExportFormat.JSON) })
                    ExportButton(format = AppSettings.ExportFormat.CSV, onClick = { onExport(AppSettings.ExportFormat.CSV) })
                }
            }
        }

        // Language & Region
        item { SectionHeader(title = "Idioma y región") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Idioma",
                        subtitle = settings.localeLanguage,
                        trailing = { /* dropdown */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Región",
                        subtitle = settings.localeRegion,
                        trailing = { /* dropdown */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Formato de fecha",
                        subtitle = settings.dateFormat,
                        trailing = { /* dropdown */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Formato de hora",
                        subtitle = settings.timeFormat,
                        trailing = { /* dropdown */ }
                    )
                }
            }
        }

        // Advanced
        item { SectionHeader(title = "Avanzado") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingRow(
                        title = "Modo depuración",
                        subtitle = "Logs detallados y opciones de desarrollador",
                        trailing = { Switch(checked = settings.debugMode, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Funciones experimentales",
                        subtitle = "Acceso anticipado a nuevas características",
                        trailing = { Switch(checked = settings.experimentalFeatures, onCheckedChange = { /* update */ }) }
                    )
                    Divider()
                    SettingRow(
                        title = "Nivel de log",
                        subtitle = settings.logLevel,
                        trailing = { /* dropdown */ }
                    )
                    Divider()
                    SettingRow(
                        title = "Versión de la app",
                        subtitle = "1.0.0 (build 1)",
                        trailing = { }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, fontSize = 16.sp)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

@Composable
fun Divider() {
    androidx.compose.material3.Divider(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
fun ExportButton(
    format: AppSettings.ExportFormat,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = onClick) {
            Icon(format.icon, contentDescription = null, modifier = Modifier.size(20.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
            Text(format.displayName)
        }
        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
    }
}

@Composable
fun DiscreteModeDialog(
    currentName: String,
    currentIcon: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var appName by remember { mutableStateOf(currentName) }
    var iconName by remember { mutableStateOf(currentIcon) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modo discreto") },
        text = { Text("Cambia el nombre y el icono de la app en el launcher para mayor privacidad.") },
        confirmButton = {
            Button(onClick = { onConfirm(appName, iconName) }) { Text("Aplicar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancelar") }
        }
    ) {
        Column(modifier = Modifier.padding(16.dp).width(300.dp)) {
            OutlinedTextField(
                value = appName,
                onValueChange = { appName = it },
                label = { Text("Nombre discreto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = iconName,
                onValueChange = { iconName = it },
                label = { Text("Icono (nombre de recurso)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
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