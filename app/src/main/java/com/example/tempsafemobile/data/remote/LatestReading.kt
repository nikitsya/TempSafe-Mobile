package com.example.tempsafemobile.data.remote

import com.example.tempsafemobile.model.TemperatureReading
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

enum class ReadingFreshness { FRESH, STALE, UNKNOWN }

data class LatestReading(
    val id: String,
    val boxId: String,
    val temperatureC: Double?,
    val recordedAt: Long?,
    val freshness: ReadingFreshness,
    val temperatureState: String? = null
) {
    fun toSavedReading(): TemperatureReading? {
        val time = recordedAt ?: return null
        val temperature = temperatureC ?: return null
        return TemperatureReading(id, boxId, time, temperature, temperatureState = temperatureState)
    }
}

class InvalidReadingResponse : Exception()

fun ReadingResponse?.toLatestReading(expectedBoxId: String): LatestReading {
    val response = this ?: throw InvalidReadingResponse()
    val id = response.sampleId?.takeIf { it.isNotBlank() } ?: throw InvalidReadingResponse()
    if (response.boxId != expectedBoxId) throw InvalidReadingResponse()

    val temperature = response.temperatureC
    when (response.quality) {
        "valid" -> if (temperature == null || !temperature.isFinite() || temperature !in -40.0..80.0) {
            throw InvalidReadingResponse()
        }

        "sensor_error" -> if (temperature != null) throw InvalidReadingResponse()
        else -> throw InvalidReadingResponse()
    }

    val recordedAt = when (response.clockReliable) {
        true -> try {
            OffsetDateTime.parse(response.observedAt ?: throw InvalidReadingResponse())
                .toInstant().toEpochMilli()
        } catch (error: DateTimeParseException) {
            throw InvalidReadingResponse()
        }

        false -> {
            if (response.observedAt != null) throw InvalidReadingResponse()
            null
        }

        null -> throw InvalidReadingResponse()
    }
    val freshness = when (response.freshness) {
        "fresh" -> ReadingFreshness.FRESH
        "stale" -> ReadingFreshness.STALE
        "unknown" -> ReadingFreshness.UNKNOWN
        else -> throw InvalidReadingResponse()
    }
    return LatestReading(
        id,
        expectedBoxId,
        temperature,
        recordedAt,
        freshness,
        response.temperatureState
    )
}
