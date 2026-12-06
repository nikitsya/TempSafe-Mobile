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
import com.example.tempsafemobile.model.TemperatureReading
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey val id: String,
    val boxId: String,
    val timestamp: Long,
    val temperatureC: Double,
    val imageUrl: String?
) {
    fun toReading() = TemperatureReading(id, boxId, timestamp, temperatureC, imageUrl)

    companion object {
        fun fromReading(reading: TemperatureReading) = ReadingEntity(
            reading.id, reading.boxId, reading.timestamp, reading.temperatureC, reading.imageUrl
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

    @Query("DELETE FROM readings WHERE id = :id")
    suspend fun delete(id: String)
}

@Database(entities = [ReadingEntity::class], version = 1, exportSchema = false)
abstract class ReadingDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao

    companion object {
        @Volatile private var instance: ReadingDatabase? = null

        fun getInstance(context: Context): ReadingDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, ReadingDatabase::class.java, "tempsafe_readings"
            ).build().also { instance = it }
        }
    }
}
