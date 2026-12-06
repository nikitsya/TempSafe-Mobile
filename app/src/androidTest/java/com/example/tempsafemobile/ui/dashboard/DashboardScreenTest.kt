package com.example.tempsafemobile.ui.dashboard

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tempsafemobile.data.remote.LatestReading
import com.example.tempsafemobile.data.remote.ReadingFreshness
import com.example.tempsafemobile.model.TemperatureReading
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class DashboardScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val reading = LatestReading(
        "sample-1", "TS-01", 22.4, 1796551200000L, ReadingFreshness.STALE
    )

    @Test
    fun latestMeasurementShowsItsTimeAndSavesTheSameValue() {
        var saved: TemperatureReading? = null
        show(DashboardState(reading = reading), onSave = { saved = it })
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText(recordedAt()).assertIsDisplayed()
        compose.onNodeWithText("No recent measurement. This is the last recorded reading.")
            .assertIsDisplayed()
        compose.onNodeWithText("Next sample").assertDoesNotExist()
        screenshot("dashboard-latest.png")
        compose.onNodeWithText("Save reading").performScrollTo().performClick()
        assertEquals(reading.toSavedReading(), saved)
    }

    @Test
    fun connectionFailureExplainsWhyThePreviousReadingRemains() {
        show(DashboardState(reading = reading, problem = ReadingProblem.CONNECTION))
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText(recordedAt()).assertIsDisplayed()
        compose.onNodeWithText("Could not connect to TempSafe. Retrying automatically.")
            .assertIsDisplayed()
        compose.onNodeWithText("Showing the last reading received, with its original measurement time.")
            .assertIsDisplayed()
        screenshot("dashboard-offline.png")
    }

    @Test
    fun sensorErrorDoesNotDisplayZeroAndCannotBeSaved() {
        show(DashboardState(reading = reading.copy(temperatureC = null)))
        compose.onNodeWithText("Temperature unavailable: the sensor reported an error.")
            .assertIsDisplayed()
        compose.onNodeWithText("0.0 °C").assertDoesNotExist()
        compose.onNodeWithText("Save reading").performScrollTo().assertIsNotEnabled()
        screenshot("dashboard-sensor-error.png")
    }

    @Test
    fun unknownTimeIsExplicitAndCannotBeSaved() {
        show(DashboardState(reading = reading.copy(recordedAt = null, freshness = ReadingFreshness.UNKNOWN)))
        compose.onNodeWithText("22.4 °C").assertIsDisplayed()
        compose.onNodeWithText("Measurement time unavailable").assertIsDisplayed()
        compose.onNodeWithText("Save reading").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun signedOutScreenHidesCachedDataAndOffersSignIn() {
        show(DashboardState(reading = reading), signedIn = false)
        compose.onNodeWithText("Sign in").assertIsDisplayed()
        compose.onNodeWithText("22.4 °C").assertDoesNotExist()
        compose.onNodeWithText("Save reading").assertDoesNotExist()
        compose.onNodeWithText("Saved readings").assertIsDisplayed()
        screenshot("dashboard-signed-out.png")
    }

    private fun show(
        state: DashboardState,
        signedIn: Boolean = true,
        onSave: (TemperatureReading) -> Unit = {}
    ) {
        compose.setContent {
            TempSafeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DashboardScreen(
                        state, signedIn, "TS-01", onSave,
                        onOpenSavedReadings = {}, onOpenSettings = {},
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
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
