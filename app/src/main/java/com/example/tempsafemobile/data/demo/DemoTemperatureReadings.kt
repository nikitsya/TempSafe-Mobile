package com.example.tempsafemobile.data.demo

import com.example.tempsafemobile.model.TemperatureReading

object DemoTemperatureReadings {
    val readings = listOf(
        TemperatureReading(
            id = "demo-1",
            boxId = "TS-01",
            timestamp = 1796464800000L,
            temperatureC = 22.4
        ),
        TemperatureReading(
            id = "demo-2",
            boxId = "TS-01",
            timestamp = 1796465100000L,
            temperatureC = 22.7
        ),
        TemperatureReading(
            id = "demo-3",
            boxId = "TS-01",
            timestamp = 1796465400000L,
            temperatureC = 22.5
        )
    )
}
