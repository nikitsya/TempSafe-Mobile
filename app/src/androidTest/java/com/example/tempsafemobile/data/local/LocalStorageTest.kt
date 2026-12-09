package com.example.tempsafemobile.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tempsafemobile.model.TemperatureReading
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalStorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun roomSavesReplacesAndDeletesReadings() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, ReadingDatabase::class.java).build()
        try {
            val dao = database.readingDao()
            val reading = TemperatureReading("test", "box", 1234L, 4.5, null)
            dao.save(ReadingEntity.fromReading(reading))
            assertEquals(listOf(reading), dao.observeReadings().first().map { it.toReading() })

            val updated = reading.copy(temperatureC = 5.0)
            dao.save(ReadingEntity.fromReading(updated))
            assertEquals(listOf(updated), dao.observeReadings().first().map { it.toReading() })

            dao.delete(reading.id)
            assertTrue(dao.observeReadings().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun roomKeepsReadingAfterDatabaseIsReopened() = runBlocking {
        val name = "test_readings_${UUID.randomUUID()}.db"
        val reading =
            TemperatureReading("persistent-test", "box", 1234L, 4.5, temperatureState = "Warning")
        try {
            val first = Room.databaseBuilder(context, ReadingDatabase::class.java, name).build()
            try {
                first.readingDao().save(ReadingEntity.fromReading(reading))
            } finally {
                first.close()
            }

            val reopened = Room.databaseBuilder(context, ReadingDatabase::class.java, name).build()
            try {
                val saved = reopened.readingDao().observeReadings().first().map { it.toReading() }
                assertEquals(listOf(reading), saved)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun upgradingKeepsOldReadingsWithoutInventingAStatus() = runBlocking {
        val name = "test_upgrade_${UUID.randomUUID()}.db"
        try {
            context.openOrCreateDatabase(name, 0, null).use { legacy ->
                legacy.execSQL("CREATE TABLE readings (id TEXT NOT NULL PRIMARY KEY, boxId TEXT NOT NULL, timestamp INTEGER NOT NULL, temperatureC REAL NOT NULL, imageUrl TEXT)")
                legacy.execSQL("INSERT INTO readings VALUES ('old', 'TS-01', 1234, 4.5, NULL)")
                legacy.version = 1
            }
            val database = Room.databaseBuilder(context, ReadingDatabase::class.java, name)
                .addMigrations(ReadingDatabase.MIGRATION_1_2).build()
            try {
                val old = database.readingDao().observeReadings().first().single()
                assertEquals(TemperatureReading("old", "TS-01", 1234L, 4.5), old.toReading())
            } finally {
                database.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }

    @Test
    fun themePreferenceCanBeChangedAndReadAgain() = runBlocking {
        val preferences = ThemePreferences(context)
        val original = preferences.darkTheme.first()
        try {
            preferences.setDarkTheme(true)
            assertTrue(ThemePreferences(context).darkTheme.first())
            preferences.setDarkTheme(false)
            assertFalse(ThemePreferences(context).darkTheme.first())
        } finally {
            preferences.setDarkTheme(original)
        }
    }
}
