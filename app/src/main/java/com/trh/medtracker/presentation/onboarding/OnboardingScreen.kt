package com.trh.medtracker.presentation.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.trh.medtracker.presentation.common.AppTheme
import com.trh.medtracker.util.ExtensionsKt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : androidx.lifecycle.ViewModel() {
    var currentStep by mutableStateOf(0)
    var permissionsGranted by mutableStateOf(false)
    var biometricEnabled by mutableStateOf(false)
    var discreteModeEnabled by mutableStateOf(false)
    var firstMedicationAdded by mutableStateOf(false)

    val steps = listOf(
        OnboardingStep(
            title = "Bienvenido a TRH Med Tracker",
            description = "Tu compañero para la terapia hormonal sustitutiva. Adherencia, analíticas y correlación visual, todo en un solo lugar.",
            icon = Icons.Filled.LocalHospital,
            color = MaterialTheme.colorScheme.primary
        ),
        OnboardingStep(
            title = "Privacidad ante todo",
            description = "Tus datos nunca salen de tu dispositivo. Cifrado local, modo discreto, bloqueo biométrico. Tú tienes el control total.",
            icon = Icons.Filled.PrivacyTip,
            color = MaterialTheme.colorScheme.tertiary
        ),
        OnboardingStep(
            title = "Recordatorios que funcionan",
            description = "Notificaciones persistentes, recálculo inteligente si te saltas una dosis, rotación de sitios de inyección. Para que no falte ninguna.",
            icon = Icons.Filled.Notifications,
            color = MaterialTheme.colorScheme.secondary
        ),
        OnboardingStep(
            title = "Analíticas visuales",
            description = "Escanea tus resultados con OCR o introdúcelos manual. Gráficos de tendencia con rangos WPATH, alertas automáticas, export PDF para tu endocrino.",
            icon = Icons.Filled.Science,
            color = MaterialTheme.colorScheme.primary
        ),
        OnboardingStep(
            title = "Permisos necesarios",
            description = "Necesitamos acceso a notificaciones para recordatorios, y opcionalmente a biometría y cámara (OCR).",
            icon = Icons.Filled.Security,
            color = MaterialTheme.colorScheme.warning
        ),
        OnboardingStep(
            title = "¡Listo para empezar!",
            description = "Añade tu primer medicamento y comienza a registrar tus dosis hoy mismo.",
            icon = Icons.Filled.CheckCircle,
            color = MaterialTheme.colorScheme.primary
        )
    )

    fun nextStep() {
        if (currentStep < steps.size - 1) {
            currentStep++
        }
    }

    fun requestPermissions(launcher: androidx.activity.result.ActivityResultLauncher<Array<String>>) {
        launcher.launch(arrayOf(
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.CAMERA,
            Manifest.permission.USE_BIOMETRIC,
            Manifest.permission.USE_FINGERPRINT
        ))
    }

    fun onPermissionsResult(granted: Boolean) {
        permissionsGranted = granted
        if (granted && currentStep == 4) nextStep()
    }
}

data class OnboardingStep(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onFinish: () -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        viewModel.onPermissionsResult(allGranted)
    }

    val step = viewModel.steps[viewModel.currentStep]
    val isLastStep = viewModel.currentStep == viewModel.steps.size - 1

    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress indicator
            androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))
            Row(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                viewModel.steps.indices.forEach { index ->
                    val isActive = index <= viewModel.currentStep
                    Box(
                        modifier = Modifier
                            .size(if (index == viewModel.currentStep) 16.dp else 12.dp)
                            .weight(1f, true)
                            .background(
                                if (isActive) step.color else MaterialTheme.colorScheme.outlineVariant,
                                androidx.compose.foundation.shape.CircleShape
                            )
                    )
                }
            }

            // Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(step.icon, contentDescription = null, tint = step.color, modifier = Modifier.size(80.dp))
                    androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))
                    Text(
                        text = step.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
                    Text(
                        text = step.description,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Step-specific content
            when (viewModel.currentStep) {
                4 -> PermissionsStep(onRequest = { viewModel.requestPermissions(permissionLauncher) })
                5 -> FinalStep(
                    onAddFirstMed = { viewModel.firstMedicationAdded = true; onFinish() },
                    onSkip = onFinish
                )
            }

            // Navigation buttons
            androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (viewModel.currentStep > 0) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { viewModel.currentStep-- },
                        modifier = Modifier.weight(1f)
                    ) { Text("Atrás") }
                }
                Button(
                    onClick = {
                        if (isLastStep) {
                            onFinish()
                        } else {
                            viewModel.nextStep()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isLastStep) "Empezar" else "Siguiente")
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null)
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun PermissionsStep(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
        PermissionItem(
            icon = Icons.Filled.Notifications,
            title = "Notificaciones",
            description = "Recordatorios de dosis, alertas de stock, valores críticos",
            required = true
        )
        PermissionItem(
            icon = Icons.Filled.CameraAlt,
            title = "Cámara",
            description = "Escanear resultados de laboratorio (OCR)",
            required = false
        )
        PermissionItem(
            icon = Icons.Filled.Fingerprint,
            title = "Biometría",
            description = "Huella / Face ID para bloquear la app",
            required = false
        )
        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
            Text("Conceder permisos")
        }
    }
}

@Composable
fun PermissionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    required: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp).padding(end = 16.dp))
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    if (required) {
                        Text(text = "Requerido", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
                Text(text = description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun FinalStep(onAddFirstMed: () -> Unit, onSkip: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "¿Quieres añadir tu primer medicamento ahora?", fontSize = 16.sp, textAlign = TextAlign.Center)
                androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f)
                    ) { Text("Después") }
                    Button(
                        onClick = onAddFirstMed,
                        modifier = Modifier.weight(1f)
                    ) { Text("Añadir ahora") }
                }
            }
        }
    }
}