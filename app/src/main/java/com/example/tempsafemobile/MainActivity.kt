package com.example.tempsafemobile

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tempsafemobile.ui.SavedReadingsDestination
import com.example.tempsafemobile.ui.SettingsDestination
import com.example.tempsafemobile.ui.about.AboutScreen
import com.example.tempsafemobile.ui.account.SignInScreen
import com.example.tempsafemobile.ui.account.SignInViewModel
import com.example.tempsafemobile.ui.dashboard.DashboardScreen
import com.example.tempsafemobile.ui.dashboard.DashboardViewModel
import com.example.tempsafemobile.ui.saved.SavedReadingsViewModel
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dashboardViewModel: DashboardViewModel = viewModel()
            val savedViewModel: SavedReadingsViewModel = viewModel()
            val signInViewModel: SignInViewModel = viewModel()
            val darkTheme = savedViewModel.darkTheme

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                        detectDarkMode = { darkTheme }
                    ),
                    navigationBarStyle = SystemBarStyle.auto(
                        // Keep the standard contrast backgrounds on older Android versions.
                        lightScrim = Color.argb(0xe6, 0xff, 0xff, 0xff),
                        darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                        detectDarkMode = { darkTheme }
                    )
                )
            }

            TempSafeTheme(darkTheme = darkTheme) {
                val messages = remember { SnackbarHostState() }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(messages) }) { innerPadding ->
                    val account = signInViewModel.state.account
                    if (account == null) {
                        SignInScreen(
                            state = signInViewModel.state,
                            onSignIn = signInViewModel::signIn,
                            modifier = Modifier.padding(innerPadding)
                        )
                        return@Scaffold
                    }
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") { entry ->
                            val boxId = account.boxIds.firstOrNull()
                            val accountBusy = signInViewModel.state.busy
                            LaunchedEffect(account, accountBusy, entry) {
                                if (boxId == null || accountBusy) {
                                    dashboardViewModel.clearReading()
                                } else {
                                    entry.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                        dashboardViewModel.observeLatestReading(
                                            boxId, signInViewModel::sessionExpired
                                        )
                                    }
                                }
                            }
                            val latest = dashboardViewModel.state.reading
                            val saved =
                                savedViewModel.readings.firstOrNull { it.id == latest?.id && it.boxId == boxId }
                            LaunchedEffect(latest, saved) {
                                if (saved != null && saved.temperatureState == null &&
                                    latest?.temperatureState in setOf("Normal", "Warning", "Alert")
                                ) {
                                    latest?.toSavedReading()
                                        ?.let { savedViewModel.fillMissingStatus(it) }
                                }
                            }
                            val scope = rememberCoroutineScope()
                            DashboardScreen(
                                state = dashboardViewModel.state,
                                isReadingSaved = saved != null,
                                boxId = boxId,
                                onBookmarkChange = { reading, save ->
                                    savedViewModel.setReadingSaved(reading, save) { succeeded ->
                                        scope.launch {
                                            messages.currentSnackbarData?.dismiss()
                                            val message = when {
                                                save && succeeded -> R.string.reading_saved
                                                save -> R.string.reading_save_failed
                                                succeeded -> R.string.reading_removed
                                                else -> R.string.reading_remove_failed
                                            }
                                            messages.showSnackbar(getString(message))
                                        }
                                    }
                                },
                                onOpenAlerts = { navController.navigate("alerts") },
                                onOpenSavedReadings = {
                                    navController.navigate("saved")
                                },
                                onOpenSettings = {
                                    navController.navigate("settings")
                                },
                                onOpenAbout = {
                                    navController.navigate("about")
                                },
                                onOpenAccount = {
                                    navController.navigate("account")
                                }
                            )
                        }

                        composable("alerts") {
                            account.boxIds.firstOrNull()?.let { boxId ->
                                com.example.tempsafemobile.ui.alerts.AlertsScreen(
                                    boxId, signInViewModel::sessionExpired
                                ) { navController.popBackStack() }
                            }
                        }

                        composable("saved") {
                            SavedReadingsDestination(
                                viewModel = savedViewModel,
                                onBack = { navController.popBackStack() })
                        }

                        composable("settings") {
                            SettingsDestination(
                                viewModel = savedViewModel,
                                onBack = { navController.popBackStack() })
                        }

                        composable("about") {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }

                        composable("account") {
                            SignInScreen(
                                state = signInViewModel.state,
                                onSignIn = signInViewModel::signIn,
                                onSignOut = {
                                    dashboardViewModel.clearReading()
                                    signInViewModel.signOut()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
