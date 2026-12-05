package com.example.dustlab.ui.saved

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dustlab.data.local.ReadingRepository
import com.example.dustlab.data.local.ThemePreferences
import com.example.dustlab.model.TemperatureReading
import kotlinx.coroutines.launch

class SavedReadingsViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = ReadingRepository(application)
    private val themePreferences = ThemePreferences(application)

    var readings by mutableStateOf(emptyList<TemperatureReading>())
        private set

    var darkTheme by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            storage.prepare()
            storage.readings.collect { readings = it }
        }
        viewModelScope.launch {
            themePreferences.darkTheme.collect { darkTheme = it }
        }
    }

    fun saveReading(reading: TemperatureReading) {
        viewModelScope.launch { storage.save(reading) }
    }

    fun deleteReading(reading: TemperatureReading) {
        viewModelScope.launch { storage.delete(reading.id) }
    }

    fun updateDarkTheme(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setDarkTheme(enabled) }
    }
}
