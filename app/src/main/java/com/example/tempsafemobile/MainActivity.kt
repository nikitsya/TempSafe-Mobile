package com.example.tempsafemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tempsafemobile.ui.SavedReadingsDestination
import com.example.tempsafemobile.ui.SettingsDestination
import com.example.tempsafemobile.ui.dashboard.DashboardScreen
import com.example.tempsafemobile.ui.dashboard.DashboardViewModel
import com.example.tempsafemobile.ui.saved.SavedReadingsViewModel
import com.example.tempsafemobile.ui.theme.TempSafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val dashboardViewModel: DashboardViewModel = viewModel()
            val savedViewModel: SavedReadingsViewModel = viewModel()

            TempSafeTheme(darkTheme = savedViewModel.darkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                reading = dashboardViewModel.reading,
                                onNextSample = dashboardViewModel::showNextSample,
                                onSaveReading = savedViewModel::saveReading,
                                onOpenSavedReadings = {
                                    navController.navigate("saved")
                                },
                                onOpenSettings = {
                                    navController.navigate("settings")
                                }
                            )
                        }

                        composable("saved") {
                            SavedReadingsDestination(viewModel = savedViewModel, onBack = { navController.popBackStack() })
                        }

                        composable("settings") {
                            SettingsDestination(viewModel = savedViewModel, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
