package com.example.tempsafemobile.data.remote

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Instant

class LatestReadingTest {
    private val response = ReadingResponse(
        sampleId = "sample-1", boxId = "TS-01", temperatureC = 22.4,
        observedAt = "2026-12-06T10:20:30Z", clockReliable = true,
        quality = "valid", freshness = "stale"
    )

    @Test
    fun decimalStringAndOffsetAreReadFromTheApiFormat() {
        val json = """
            {"sample_id":"sample-1","box_id":"TS-01","temperature_c":"22.40",
             "observed_at":"2026-12-06T11:20:30.123+01:00",
             "clock_reliable":true,"quality":"valid","freshness":"stale"}
        """.trimIndent()
        val reading = Gson().fromJson(json, ReadingResponse::class.java).toLatestReading("TS-01")
        assertEquals(22.4, reading.temperatureC!!, 0.0)
        assertEquals(Instant.parse("2026-12-06T10:20:30.123Z").toEpochMilli(), reading.recordedAt)
        assertEquals(ReadingFreshness.STALE, reading.freshness)
        assertEquals("sample-1", reading.toSavedReading()?.id)
        assertEquals(reading.recordedAt, reading.toSavedReading()?.timestamp)
    }

    @Test
    fun sensorErrorDoesNotBecomeZeroDegreesOrASavedReading() {
        val reading = response.copy(temperatureC = null, quality = "sensor_error")
            .toLatestReading("TS-01")
        assertNull(reading.temperatureC)
        assertEquals(response.toLatestReading("TS-01").recordedAt, reading.recordedAt)
        assertNull(reading.toSavedReading())
    }

    @Test
    fun unreliableClockDoesNotInventAMeasurementTime() {
        val reading = response.copy(observedAt = null, clockReliable = false, freshness = "unknown")
            .toLatestReading("TS-01")
        assertEquals(22.4, reading.temperatureC!!, 0.0)
        assertNull(reading.recordedAt)
        assertNull(reading.toSavedReading())
    }

    @Test
    fun malformedOrInconsistentResponsesAreRejected() {
        listOf(
            null, ReadingResponse(),
            response.copy(sampleId = ""),
            response.copy(boxId = "OTHER"),
            response.copy(temperatureC = null),
            response.copy(temperatureC = Double.NaN),
            response.copy(temperatureC = 81.0),
            response.copy(quality = "sensor_error"),
            response.copy(quality = null),
            response.copy(freshness = null),
            response.copy(clockReliable = null),
            response.copy(clockReliable = false),
            response.copy(observedAt = null),
            response.copy(observedAt = "2026-12-06T10:20:30"),
            response.copy(observedAt = "not a time")
        ).forEach { invalid ->
            assertThrows(InvalidReadingResponse::class.java) { invalid.toLatestReading("TS-01") }
        }
    }

    @Test
    fun validTemperatureBoundariesAndZeroArePreserved() {
        listOf(-40.0, 0.0, 80.0).forEach { temperature ->
            assertEquals(
                temperature,
                response.copy(temperatureC = temperature).toLatestReading("TS-01").temperatureC!!,
                0.0
            )
        }
    }
}
