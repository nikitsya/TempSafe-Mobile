package com.example.dustlab.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.dustlab.ui.saved.SavedReadingsScreen
import com.example.dustlab.ui.saved.SavedReadingsViewModel
import com.example.dustlab.ui.settings.SettingsScreen

/** Use the same view model for the dashboard, saved readings, and settings. */
@Composable
fun SavedReadingsDestination(viewModel: SavedReadingsViewModel, modifier: Modifier = Modifier) {
    SavedReadingsScreen(
        readings = viewModel.readings,
        onDelete = viewModel::deleteReading,
        modifier = modifier
    )
}

@Composable
fun SettingsDestination(viewModel: SavedReadingsViewModel, modifier: Modifier = Modifier) {
    SettingsScreen(
        darkTheme = viewModel.darkTheme,
        onDarkThemeChange = viewModel::updateDarkTheme,
        modifier = modifier
    )
}
