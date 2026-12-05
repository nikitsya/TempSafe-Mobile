package com.example.tempsafemobile.ui.dashboard

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.tempsafemobile.data.demo.DemoTemperatureReadings
import com.example.tempsafemobile.model.TemperatureReading

class DashboardViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val samples = DemoTemperatureReadings.readings
    private var sampleIndex by mutableIntStateOf(
        (savedStateHandle.get<Int>(SAMPLE_INDEX_KEY) ?: 0).coerceIn(samples.indices)
    )

    val reading: TemperatureReading
        get() = samples[sampleIndex]

    fun showNextSample() {
        sampleIndex = (sampleIndex + 1) % samples.size
        savedStateHandle[SAMPLE_INDEX_KEY] = sampleIndex
        Log.d("DashboardViewModel", "Showing temperature sample ${reading.id}")
    }

    private companion object {
        const val SAMPLE_INDEX_KEY = "sample_index"
    }
}
