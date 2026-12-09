package com.example.tempsafemobile.ui.alerts

import com.example.tempsafemobile.data.remote.ReadingResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class AlertHistoryTest {
    private val start = Instant.parse("2026-12-06T10:00:00Z")
    private fun reading(seconds: Long, state: String) = ReadingResponse(
        temperatureC = 9.5, quality = "valid", clockReliable = true,
        observedAt = start.plusSeconds(seconds).toString(), temperatureState = state
    )

    @Test
    fun groupsContinuousAlertsAndSplitsAtWarningsOrReportingGaps() {
        val rows = listOf(
            reading(0, "Alert"), reading(90, "Alert"), reading(95, "Warning"),
            reading(100, "Alert"), reading(195, "Alert")
        )
        val episodes = groupAlerts(rows, start.plusSeconds(210)).episodes
        assertEquals(3, episodes.size)
        assertTrue(episodes.first().ongoing)
        assertEquals(start.plusSeconds(90), episodes.last().last)
        assertFalse(groupAlerts(rows, start.plusSeconds(300)).episodes.first().ongoing)
    }

    @Test
    fun distinguishesMissingDataFromRecordedNormalTemperatures() {
        assertFalse(groupAlerts(emptyList(), start).hasMeasurements)
        val normal = groupAlerts(listOf(reading(0, "Normal")), start)
        assertTrue(normal.hasMeasurements)
        assertTrue(normal.episodes.isEmpty())
    }
}
