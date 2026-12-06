package com.example.tempsafemobile.model

data class TemperatureReading(
    val id: String,
    val boxId: String,
    // Time of the reading in milliseconds since the Unix epoch.
    val timestamp: Long,
    val temperatureC: Double,
    val imageUrl: String? = null,
    val temperatureState: String? = null
)
