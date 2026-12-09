package com.example.tempsafemobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.tempsafemobile.ui.saved.SavedReadingsScreen
import com.example.tempsafemobile.ui.saved.SavedReadingsViewModel
import com.example.tempsafemobile.ui.settings.SettingsScreen

/** Use the same view model for the dashboard, saved readings, and settings. */
@Composable
fun SavedReadingsDestination(
    viewModel: SavedReadingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    SavedReadingsScreen(
        readings = viewModel.readings,
        onDelete = viewModel::deleteReading,
        onBack = onBack,
        modifier = modifier,
        hasError = viewModel.readingsError,
        loadingFailed = viewModel.readingsLoadingFailed,
        onErrorAction = if (viewModel.readingsLoadingFailed) viewModel::retryLoadingReadings else viewModel::dismissReadingsError
    )
}

@Composable
fun SettingsDestination(
    viewModel: SavedReadingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsScreen(
        darkTheme = viewModel.darkTheme,
        onDarkThemeChange = viewModel::updateDarkTheme,
        onBack = onBack,
        modifier = modifier,
        hasError = viewModel.themeError,
        loadingFailed = viewModel.themeLoadingFailed,
        onErrorAction = if (viewModel.themeLoadingFailed) viewModel::retryLoadingTheme else viewModel::dismissThemeError
    )
}
