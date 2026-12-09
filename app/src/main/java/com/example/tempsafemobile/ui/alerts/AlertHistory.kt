package com.example.tempsafemobile.ui.alerts

import com.example.tempsafemobile.data.remote.ReadingResponse
import com.example.tempsafemobile.data.remote.TempSafeService
import java.time.Instant
import java.time.ZoneId

internal val dublin = ZoneId.of("Europe/Dublin")

internal data class Episode(
    val start: Instant,
    val last: Instant,
    val temperature: Double,
    val ongoing: Boolean
)

internal data class AlertHistory(
    val episodes: List<Episode>,
    val hasMeasurements: Boolean,
    val checked: Instant
)

internal suspend fun loadAlerts(service: TempSafeService, box: String, now: Instant): AlertHistory {
    val day = now.atZone(dublin).toLocalDate().toString()
    val rows = mutableListOf<ReadingResponse>()
    var cursor: Long? = null
    do {
        val page = service.history(box, day, day, cursor)
        for (row in page) {
            val seq = requireNotNull(row.sequence)
            require(row.boxId == box && (cursor == null || seq < cursor))
            cursor = seq
            rows.add(row)
        }
    } while (page.size == 100)
    return groupAlerts(rows.asReversed(), now)
}

internal fun groupAlerts(rows: List<ReadingResponse>, now: Instant): AlertHistory {
    val episodes = mutableListOf<Episode>()
    var continuing = false
    var measured = false
    for (row in rows) {
        val time = row.observedAt?.takeIf { row.clockReliable == true }?.let(Instant::parse)
        if (time == null || row.quality != "valid" || row.temperatureC == null ||
            row.temperatureState !in listOf("Normal", "Warning", "Alert")
        ) {
            continuing = false
            continue
        }
        measured = true
        if (row.temperatureState != "Alert") {
            continuing = false
            continue
        }
        val previous = episodes.lastOrNull()
        if (continuing && previous != null && time >= previous.last && time <= previous.last.plusSeconds(
                90
            )
        ) {
            episodes[episodes.lastIndex] =
                previous.copy(last = time, temperature = row.temperatureC)
        } else {
            episodes.add(Episode(time, time, row.temperatureC, false))
        }
        continuing = true
    }
    if (continuing) {
        val last = episodes.last()
        episodes[episodes.lastIndex] =
            last.copy(ongoing = now >= last.last && now <= last.last.plusSeconds(90))
    }
    return AlertHistory(episodes.asReversed(), measured, now)
}
