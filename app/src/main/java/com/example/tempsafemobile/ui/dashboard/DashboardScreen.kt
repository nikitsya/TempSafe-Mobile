package com.example.tempsafemobile.ui.dashboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tempsafemobile.R
import com.example.tempsafemobile.data.remote.LatestReading
import com.example.tempsafemobile.data.remote.ReadingFreshness
import com.example.tempsafemobile.model.TemperatureReading
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardState,
    signedIn: Boolean,
    boxId: String?,
    onSaveReading: (TemperatureReading) -> Unit,
    onOpenSavedReadings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.dashboard_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))

            when {
                !signedIn -> {
                    Text(stringResource(R.string.dashboard_sign_in))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onOpenAccount, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.account_sign_in))
                    }
                }
                boxId == null -> Text(stringResource(R.string.account_no_containers))
                else -> {
                    val reading = state.reading?.takeIf { it.boxId == boxId }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            stringResource(R.string.latest_reading_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_demo_container),
                            contentDescription = stringResource(R.string.container_illustration),
                            modifier = Modifier.size(112.dp),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            stringResource(R.string.container_label, boxId),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (reading != null) {
                            Crossfade(
                                targetState = reading,
                                animationSpec = tween(200),
                                label = "Latest temperature"
                            ) { latest -> ReadingSummary(latest) }
                        } else if (state.loading || state.problem == null) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            Text(stringResource(R.string.reading_loading))
                        }
                        state.problem?.let { problem ->
                            Text(
                                stringResource(problem.messageResource()),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.error
                            )
                            if (reading != null) {
                                Text(
                                    stringResource(R.string.reading_showing_previous),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    val savedReading = reading?.toSavedReading()
                    Button(
                        onClick = { savedReading?.let(onSaveReading) },
                        enabled = savedReading != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.save_current_reading))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onOpenSavedReadings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.saved_readings_title))
            }
            if (signedIn) {
                TextButton(onClick = onOpenAccount, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.account_title))
                }
            }
            TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.settings_title))
            }
            TextButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.about_title))
            }
        }
    }
}

@Composable
private fun ReadingSummary(reading: LatestReading) {
    val recordedAt = remember(reading.recordedAt) {
        reading.recordedAt?.let { time ->
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, Locale.UK)
                .format(Date(time))
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (reading.temperatureC != null) {
            Text(
                stringResource(R.string.temperature_value, reading.temperatureC),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                stringResource(R.string.reading_sensor_error),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
        Text(
            if (recordedAt != null) stringResource(R.string.recorded_at, recordedAt)
            else stringResource(R.string.reading_time_unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (reading.freshness == ReadingFreshness.STALE) {
            Text(stringResource(R.string.reading_stale), textAlign = TextAlign.Center)
        } else if (reading.freshness == ReadingFreshness.UNKNOWN && recordedAt != null) {
            Text(stringResource(R.string.reading_freshness_unknown), textAlign = TextAlign.Center)
        }
    }
}

private fun ReadingProblem.messageResource(): Int = when (this) {
    ReadingProblem.CONNECTION -> R.string.reading_connection_error
    ReadingProblem.SERVER -> R.string.reading_server_error
    ReadingProblem.INVALID_RESPONSE -> R.string.reading_response_error
    ReadingProblem.NO_READINGS -> R.string.reading_none
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    TempSafeTheme {
        Surface {
            DashboardScreen(
                state = DashboardState(
                    reading = LatestReading("preview", "TS-01", 22.4, 1796551200000L, ReadingFreshness.STALE)
                ),
                signedIn = true,
                boxId = "TS-01",
                onSaveReading = {},
                onOpenSavedReadings = {},
                onOpenSettings = {},
                onOpenAbout = {},
                onOpenAccount = {}
            )
        }
    }
}
