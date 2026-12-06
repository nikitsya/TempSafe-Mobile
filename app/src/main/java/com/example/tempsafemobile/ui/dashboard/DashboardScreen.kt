package com.example.tempsafemobile.ui.dashboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.dashboard_brand),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                DashboardAction(R.drawable.ic_account, R.string.account_title, onOpenAccount)
                DashboardAction(R.drawable.ic_settings, R.string.settings_title, onOpenSettings)
                DashboardAction(R.drawable.ic_info, R.string.about_title, onOpenAbout)
            }
            Spacer(Modifier.height(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraLarge)
                    .padding(24.dp)
            ) {
                when {
                    boxId == null -> Text(stringResource(R.string.account_no_containers))
                    else -> {
                        val reading = state.reading?.takeIf { it.boxId == boxId }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painterResource(R.drawable.ic_demo_container),
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                                )
                                Column {
                                    Text(stringResource(R.string.dashboard_subtitle),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(stringResource(R.string.container_label, boxId),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            androidx.compose.material3.HorizontalDivider(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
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

            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onOpenSavedReadings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.saved_readings_title))
            }

        }
    }
}

@Composable
private fun DashboardAction(icon: Int, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        androidx.compose.material3.Icon(painterResource(icon), contentDescription = stringResource(label))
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
            val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val (label, colour) = when (reading.temperatureState?.lowercase(Locale.ROOT)) {
                "normal" -> R.string.range_normal to if (dark) Color(0xFF80DBC2) else Color(0xFF006B55)
                "warning" -> R.string.range_warning to if (dark) Color(0xFFFFCB80) else Color(0xFF855000)
                "alert" -> R.string.range_alert to MaterialTheme.colorScheme.error
                else -> null to MaterialTheme.colorScheme.onSurface
            }
            if (label != null) {
                Surface(shape = MaterialTheme.shapes.large, color = colour.copy(alpha = 0.10f)) {
                    Text(stringResource(label), color = colour,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge)
                }
            }
            Text(
                stringResource(R.string.temperature_value, reading.temperatureC),
                color = colour,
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
