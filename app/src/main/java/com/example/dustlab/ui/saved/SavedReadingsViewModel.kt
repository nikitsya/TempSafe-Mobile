package com.example.dustlab.ui.saved

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dustlab.data.local.LocalPreferences
import com.example.dustlab.data.local.ThemePreferences
import com.example.dustlab.model.TemperatureReading
import kotlinx.coroutines.launch

class SavedReadingsViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalPreferences(application)
    private val themePreferences = ThemePreferences(application)

    var readings by mutableStateOf(storage.getReadings())
        private set

    var darkTheme by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            themePreferences.darkTheme.collect { darkTheme = it }
        }
    }

    fun saveReading(reading: TemperatureReading) {
        storage.saveReading(reading)
        readings = storage.getReadings()
    }

    fun deleteReading(reading: TemperatureReading) {
        storage.deleteReading(reading.id)
        readings = storage.getReadings()
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setDarkTheme(enabled) }
    }
}
