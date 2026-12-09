package com.example.tempsafemobile.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tempsafemobile.model.TemperatureReading
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey val id: String,
    val boxId: String,
    val timestamp: Long,
    val temperatureC: Double,
    val imageUrl: String?,
    val temperatureState: String?
) {
    fun toReading() =
        TemperatureReading(id, boxId, timestamp, temperatureC, imageUrl, temperatureState)

    companion object {
        fun fromReading(reading: TemperatureReading) = ReadingEntity(
            reading.id,
            reading.boxId,
            reading.timestamp,
            reading.temperatureC,
            reading.imageUrl,
            reading.temperatureState
        )
    }
}

@Dao
interface ReadingDao {
    @Query("SELECT * FROM readings ORDER BY timestamp DESC")
    fun observeReadings(): Flow<List<ReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(reading: ReadingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun importReadings(readings: List<ReadingEntity>)

    @Query(
        """UPDATE readings SET temperatureState = :status
        WHERE id = :id AND boxId = :boxId AND timestamp = :time AND temperatureC = :temperature
        AND temperatureState IS NULL"""
    )
    suspend fun fillMissingStatus(
        id: String,
        boxId: String,
        time: Long,
        temperature: Double,
        status: String
    )

    @Query("DELETE FROM readings WHERE id = :id")
    suspend fun delete(id: String)
}

@Database(entities = [ReadingEntity::class], version = 2, exportSchema = false)
abstract class ReadingDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE readings ADD COLUMN temperatureState TEXT")
            }
        }

        @Volatile
        private var instance: ReadingDatabase? = null

        fun getInstance(context: Context): ReadingDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, ReadingDatabase::class.java, "tempsafe_readings"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
