package com.example.tempsafemobile.ui.saved

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tempsafemobile.data.local.ReadingRepository
import com.example.tempsafemobile.data.local.ThemePreferences
import com.example.tempsafemobile.model.TemperatureReading
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SavedReadingsViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = ReadingRepository(application)
    private val themePreferences = ThemePreferences(application)

    var readings by mutableStateOf(emptyList<TemperatureReading>())
        private set

    var darkTheme by mutableStateOf(false)
        private set

    var readingsError by mutableStateOf(false)
        private set
    var readingsLoadingFailed by mutableStateOf(false)
        private set
    var themeError by mutableStateOf(false)
        private set
    var themeLoadingFailed by mutableStateOf(false)
        private set
    private var readingsJob: Job? = null
    private var themeJob: Job? = null

    init {
        retryLoadingReadings()
        retryLoadingTheme()
    }

    fun retryLoadingTheme() {
        themeJob?.cancel()
        themeError = false
        themeLoadingFailed = false
        themeJob = viewModelScope.launch {
            try {
                themePreferences.darkTheme.collect { darkTheme = it }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("SavedReadingsViewModel", "Could not load theme", error)
                themeLoadingFailed = true
                themeError = true
            }
        }
    }

    fun retryLoadingReadings() {
        readingsJob?.cancel()
        readingsError = false
        readingsLoadingFailed = false
        readingsJob = viewModelScope.launch {
            try {
                storage.prepare()
                storage.readings.collect { readings = it }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("SavedReadingsViewModel", "Could not load readings", error)
                readingsLoadingFailed = true
                readingsError = true
            }
        }
    }

    fun setReadingSaved(
        reading: TemperatureReading,
        save: Boolean,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val succeeded = try {
                if (save) storage.save(reading) else storage.delete(reading.id)
                if (!readingsLoadingFailed) readingsError = false
                true
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("SavedReadingsViewModel", "Could not update saved reading", error)
                readingsError = true
                false
            }
            onResult(succeeded)
        }
    }

    suspend fun fillMissingStatus(reading: TemperatureReading) {
        try {
            storage.fillMissingStatus(reading)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e("SavedReadingsViewModel", "Could not update saved status", error)
        }
    }

    fun deleteReading(reading: TemperatureReading) {
        setReadingSaved(reading, save = false)
    }

    fun updateDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            try {
                themePreferences.setDarkTheme(enabled)
                if (!themeLoadingFailed) themeError = false
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("SavedReadingsViewModel", "Could not save theme", error)
                themeError = true
            }
        }
    }

    fun dismissReadingsError() {
        readingsError = false
    }

    fun dismissThemeError() {
        themeError = false
    }
}
