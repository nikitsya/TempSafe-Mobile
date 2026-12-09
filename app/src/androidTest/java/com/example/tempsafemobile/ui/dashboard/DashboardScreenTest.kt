package com.example.tempsafemobile.ui.dashboard

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tempsafemobile.data.remote.LatestReading
import com.example.tempsafemobile.data.remote.ReadingFreshness
import com.example.tempsafemobile.model.TemperatureReading
import com.example.tempsafemobile.ui.alerts.AlertHistory
import com.example.tempsafemobile.ui.alerts.AlertsContent
import com.example.tempsafemobile.ui.saved.SavedReadingsScreen
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.text.DateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale

class DashboardScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val reading = LatestReading(
        "sample-1", "TS-01", 22.4, 1796551200000L, ReadingFreshness.STALE, "Normal"
    )

    @Test
    fun latestMeasurementShowsItsTimeAndSavesTheSameValue() {
        var saved: TemperatureReading? = null
        show(DashboardState(reading = reading), onSave = { saved = it })
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText(recordedAt()).assertIsDisplayed()
        compose.onNodeWithText("No recent measurement.")
            .assertIsDisplayed()
        compose.onNodeWithText("Next sample").assertDoesNotExist()
        screenshot("dashboard-latest.png")
        compose.onNodeWithContentDescription("Save reading").performScrollTo().performClick()
        assertEquals(reading.toSavedReading(), saved)
    }

    @Test
    fun connectionFailureExplainsWhyThePreviousReadingRemains() {
        show(DashboardState(reading = reading, problem = ReadingProblem.CONNECTION))
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText(recordedAt()).assertIsDisplayed()
        compose.onNodeWithText("Could not connect to TempSafe. Retrying automatically.")
            .assertIsDisplayed()
        compose.onNodeWithText("Showing the last received reading.")
            .assertIsDisplayed()
        screenshot("dashboard-offline.png")
    }

    @Test
    fun sensorErrorDoesNotDisplayZeroAndCannotBeSaved() {
        show(DashboardState(reading = reading.copy(temperatureC = null)))
        compose.onNodeWithText("Temperature unavailable: the sensor reported an error.")
            .assertIsDisplayed()
        compose.onNodeWithText("0.0 °C").assertDoesNotExist()
        compose.onNodeWithContentDescription("Save reading").performScrollTo().assertIsNotEnabled()
        screenshot("dashboard-sensor-error.png")
    }

    @Test
    fun unknownTimeIsExplicitAndCannotBeSaved() {
        show(
            DashboardState(
                reading = reading.copy(
                    recordedAt = null,
                    freshness = ReadingFreshness.UNKNOWN
                )
            )
        )
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText("Measurement time unavailable").assertIsDisplayed()
        compose.onNodeWithContentDescription("Save reading").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun bookmarkAndDeleteReflectTheSavedList() {
        val saved = mutableStateListOf<TemperatureReading>()
        val viewingList = mutableStateOf(false)
        compose.setContent {
            TempSafeTheme(darkTheme = true) {
                Surface(Modifier.fillMaxSize()) {
                    if (viewingList.value) {
                        SavedReadingsScreen(
                            saved,
                            { saved.remove(it) },
                            { viewingList.value = false })
                    } else {
                        DashboardScreen(
                            DashboardState(reading), reading.boxId,
                            onBookmarkChange = { item, checked ->
                                if (checked) saved.add(item) else saved.remove(
                                    item
                                )
                            }, onOpenAlerts = {},
                            onOpenSavedReadings = { viewingList.value = true },
                            onOpenAbout = {}, onOpenSettings = {}, onOpenAccount = {},
                            isReadingSaved = saved.any { it.id == reading.id })
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("Save reading").performClick()
        compose.onNodeWithContentDescription("Remove saved reading").performClick()
        compose.runOnIdle { assertEquals(0, saved.size) }
        compose.onNodeWithContentDescription("Save reading").performClick()
        compose.onNodeWithContentDescription("Remove saved reading").assertIsDisplayed()
        compose.onNodeWithText("Saved readings").performClick()
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText("Container TS-01").assertDoesNotExist()
        compose.onNodeWithText("Status unavailable").assertDoesNotExist()
        screenshot("saved-temperature-tile.png")
        compose.onNodeWithContentDescription("Delete reading from", substring = true).performClick()
        compose.onNodeWithContentDescription("Back to dashboard").performClick()
        compose.onNodeWithContentDescription("Save reading").assertIsDisplayed()
    }

    @Test
    fun alertsDistinguishMissingMeasurementsFromADayWithoutAlerts() {
        val history =
            mutableStateOf(AlertHistory(emptyList(), false, Instant.parse("2026-12-06T11:45:00Z")))
        compose.setContent {
            TempSafeTheme(darkTheme = true) {
                Surface(Modifier.fillMaxSize()) {
                    AlertsContent("TS-01", history.value, false, {}, {
                        history.value = history.value.copy(hasMeasurements = true)
                    })
                }
            }
        }
        compose.onNodeWithText("No usable readings today").assertIsDisplayed()
        screenshot("alerts-empty-state.png")
        compose.onNodeWithContentDescription("Refresh alerts").performClick()
        compose.onNodeWithText("No alerts recorded today").assertIsDisplayed()
    }

    private fun show(
        state: DashboardState,
        onSave: (TemperatureReading) -> Unit = {}
    ) {
        compose.setContent {
            TempSafeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DashboardScreen(
                        state, "TS-01", { item, _ -> onSave(item) },
                        onOpenAlerts = {}, onOpenSavedReadings = {}, onOpenSettings = {},
                        onOpenAbout = {}, onOpenAccount = {}
                    )
                }
            }
        }
    }

    private fun recordedAt(): String = "Recorded " +
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, Locale.UK)
                .format(Date(reading.recordedAt!!))

    private fun screenshot(name: String) {
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        File(cache, name).outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
