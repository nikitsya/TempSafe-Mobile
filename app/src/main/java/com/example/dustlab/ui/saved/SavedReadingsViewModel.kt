package com.example.dustlab.ui.saved

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.dustlab.data.local.LocalPreferences
import com.example.dustlab.model.TemperatureReading

class SavedReadingsViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalPreferences(application)

    var readings by mutableStateOf(storage.getReadings())
        private set

    var darkTheme by mutableStateOf(storage.getDarkTheme())
        private set

    fun saveReading(reading: TemperatureReading) {
        storage.saveReading(reading)
        readings = storage.getReadings()
    }

    fun deleteReading(reading: TemperatureReading) {
        storage.deleteReading(reading.id)
        readings = storage.getReadings()
    }

    fun setDarkTheme(enabled: Boolean) {
        storage.setDarkTheme(enabled)
        darkTheme = enabled
    }
}
