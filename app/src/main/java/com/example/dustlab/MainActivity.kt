package com.example.dustlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dustlab.ui.dashboard.DashboardScreen
import com.example.dustlab.ui.dashboard.DashboardViewModel
import com.example.dustlab.ui.theme.TempSafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dashboardViewModel: DashboardViewModel = viewModel()

            TempSafeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DashboardScreen(
                        reading = dashboardViewModel.reading,
                        onNextSample = dashboardViewModel::showNextSample,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
