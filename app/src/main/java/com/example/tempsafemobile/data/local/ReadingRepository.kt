package com.example.tempsafemobile.data.local

import android.content.Context
import com.example.tempsafemobile.model.TemperatureReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ReadingRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = ReadingDatabase.getInstance(appContext).readingDao()
    private val migrationLock = Mutex()
    private var migrationComplete = false

    val readings = dao.observeReadings().map { entries -> entries.map { it.toReading() } }

    suspend fun prepare() = migrationLock.withLock {
        if (!migrationComplete) {
            val preferences =
                appContext.getSharedPreferences("tempsafe_preferences", Context.MODE_PRIVATE)
            if (!preferences.getBoolean("room_migration_complete", false)) {
                val oldReadings = withContext(Dispatchers.IO) {
                    LocalPreferences(appContext).getReadings(failOnInvalidData = true)
                }
                dao.importReadings(oldReadings.map { ReadingEntity.fromReading(it) })
                withContext(Dispatchers.IO) {
                    check(preferences.edit().putBoolean("room_migration_complete", true).commit())
                }
            }
            migrationComplete = true
        }
    }

    suspend fun save(reading: TemperatureReading) {
        prepare()
        dao.save(ReadingEntity.fromReading(reading))
    }

    suspend fun fillMissingStatus(reading: TemperatureReading) {
        val status = reading.temperatureState ?: return
        prepare()
        dao.fillMissingStatus(
            reading.id,
            reading.boxId,
            reading.timestamp,
            reading.temperatureC,
            status
        )
    }

    suspend fun delete(id: String) {
        prepare()
        dao.delete(id)
    }
}
