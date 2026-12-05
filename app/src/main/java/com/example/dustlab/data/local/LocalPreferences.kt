package com.example.dustlab.data.local

import android.content.Context
import com.example.dustlab.model.TemperatureReading
import org.json.JSONArray
import org.json.JSONObject

/** Local storage for saved demonstration readings and the user's theme choice. */
class LocalPreferences(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "tempsafe_preferences", Context.MODE_PRIVATE
    )

    fun getReadings(): List<TemperatureReading> {
        val json = preferences.getString(READINGS_KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                TemperatureReading(
                    id = item.getString("id"),
                    boxId = item.getString("boxId"),
                    timestamp = item.getLong("timestamp"),
                    temperatureC = item.getDouble("temperatureC"),
                    imageUrl = if (item.isNull("imageUrl")) null else item.getString("imageUrl")
                )
            }
        } catch (error: org.json.JSONException) {
            android.util.Log.e("LocalPreferences", "Could not read saved readings", error)
            emptyList()
        }
    }

    fun saveReading(reading: TemperatureReading) {
        val updated = getReadings().filterNot { it.id == reading.id } + reading
        writeReadings(updated)
    }

    fun deleteReading(id: String) {
        writeReadings(getReadings().filterNot { it.id == id })
    }

    fun getDarkTheme(): Boolean = preferences.getBoolean(DARK_THEME_KEY, false)

    fun setDarkTheme(enabled: Boolean) {
        preferences.edit().putBoolean(DARK_THEME_KEY, enabled).apply()
    }

    private fun writeReadings(readings: List<TemperatureReading>) {
        val array = JSONArray()
        readings.forEach { reading ->
            array.put(JSONObject().apply {
                put("id", reading.id)
                put("boxId", reading.boxId)
                put("timestamp", reading.timestamp)
                put("temperatureC", reading.temperatureC)
                put("imageUrl", reading.imageUrl ?: JSONObject.NULL)
            })
        }
        preferences.edit().putString(READINGS_KEY, array.toString()).apply()
    }

    private companion object {
        const val READINGS_KEY = "saved_readings"
        const val DARK_THEME_KEY = "dark_theme"
    }
}
