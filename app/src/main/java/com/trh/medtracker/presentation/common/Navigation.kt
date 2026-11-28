package com.trh.medtracker.presentation.common

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.trh.medtracker.presentation.adherence.AdherenceScreen
import com.trh.medtracker.presentation.adherence.AdherenceViewModel
import com.trh.medtracker.presentation.home.HomeScreen
import com.trh.medtracker.presentation.home.HomeViewModel
import com.trh.medtracker.presentation.labs.LabDetailScreen
import com.trh.medtracker.presentation.labs.LabsScreen
import com.trh.medtracker.presentation.labs.LabsViewModel
import com.trh.medtracker.presentation.medication.AddEditMedicationScreen
import com.trh.medtracker.presentation.medication.MedicationDetailScreen
import com.trh.medtracker.presentation.medication.MedicationListScreen
import com.trh.medtracker.presentation.medication.MedicationViewModel
import com.trh.medtracker.presentation.onboarding.OnboardingScreen
import com.trh.medtracker.presentation.onboarding.OnboardingViewModel
import com.trh.medtracker.presentation.settings.SettingsScreen
import com.trh.medtracker.presentation.settings.SettingsViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavGraphBuilder

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val startDestination = "onboarding"

    NavHost(navController, startDestination) {
        // Onboarding
        composable("onboarding") {
            OnboardingScreen(
                viewModel = hiltViewModel(),
                onFinish = { navController.navigate("home") { popUpTo("onboarding") { inclusive = true } } }
            )
        }

        // Main tabs
        composable("home") {
            HomeScreen(
                viewModel = hiltViewModel(),
                onNavigateToMedications = { navController.navigate("medications") },
                onNavigateToLabs = { navController.navigate("labs") },
                onNavigateToAdherence = { navController.navigate("adherence") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }

        composable("medications") {
            MedicationListScreen(
                viewModel = hiltViewModel(),
                onAddMedication = { navController.navigate("medications/add") },
                onMedicationClick = { med -> navController.navigate("medications/${med.id}") }
            )
        }

        composable(
            route = "medications/add",
            arguments = listOf()
        ) {
            AddEditMedicationScreen(
                viewModel = hiltViewModel(),
                medicationId = null,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route = "medications/edit/${medicationId}",
            arguments = listOf(navArgument("medicationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicationId = backStackEntry.getString()!!
            AddEditMedicationScreen(
                viewModel = hiltViewModel(),
                medicationId = medicationId,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route = "medications/${medicationId}",
            arguments = listOf(navArgument("medicationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicationId = backStackEntry.getString()!!
            MedicationDetailScreen(
                viewModel = hiltViewModel(),
                medicationId = medicationId,
                onLogDose = { scheduleId, medId ->
                    navController.navigate("dose/log/$scheduleId/$medId")
                },
                onEdit = { medId -> navController.navigate("medications/edit/$medId") }
            )
        }

        composable("labs") {
            LabsScreen(
                viewModel = hiltViewModel(),
                onAddLab = { navController.navigate("labs/add") },
                onMarkerClick = { marker -> navController.navigate("labs/marker/$marker") }
            )
        }

        composable("labs/add") {
            AddLabResultScreen(
                viewModel = hiltViewModel(),
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route = "labs/marker/${marker}",
            arguments = listOf(navArgument("marker") { type = NavType.StringType })
        ) { backStackEntry ->
            val marker = backStackEntry.getString()!!
            LabDetailScreen(
                viewModel = hiltViewModel(),
                marker = marker,
                onClose = { navController.popBackStack() }
            )
        }

        composable("adherence") {
            AdherenceScreen(
                viewModel = hiltViewModel(),
                onMedicationClick = { medId -> navController.navigate("medications/$medId") }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = hiltViewModel(),
                onClose = { /* handled by nav bar */ }
            )
        }

        // Dose logging
        composable(
            route = "dose/log/${scheduleId}/${medicationId}",
            arguments = listOf(
                navArgument("scheduleId") { type = NavType.StringType },
                navArgument("medicationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val scheduleId = backStackEntry.getString()!!
            val medicationId = backStackEntry.getString()!!
            DoseLogScreen(
                viewModel = hiltViewModel(),
                scheduleId = scheduleId,
                medicationId = medicationId,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        // OCR Review
        composable("labs/ocr-review") {
            OcrReviewScreen(
                viewModel = hiltViewModel(),
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}