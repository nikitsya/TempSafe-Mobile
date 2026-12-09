package com.example.tempsafemobile.ui.dashboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.tempsafemobile.ui.readingStyle
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardState,
    boxId: String?,
    onBookmarkChange: (TemperatureReading, Boolean) -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenSavedReadings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
    isReadingSaved: Boolean = false
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
            Spacer(Modifier.height(32.dp))
            if (boxId == null) {
                Text(stringResource(R.string.account_no_containers))
            } else {
                val reading = state.reading?.takeIf { it.boxId == boxId }
                val savedReading = reading?.toSavedReading()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_demo_container), null,
                        modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.container_label, boxId),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                    androidx.compose.material3.IconToggleButton(
                        checked = isReadingSaved,
                        onCheckedChange = { checked ->
                            savedReading?.let {
                                onBookmarkChange(
                                    it,
                                    checked
                                )
                            }
                        },
                        enabled = savedReading != null
                    ) {
                        Icon(
                            painterResource(if (isReadingSaved) R.drawable.ic_bookmark_saved else R.drawable.ic_save_reading),
                            contentDescription = stringResource(if (isReadingSaved) R.string.remove_saved_reading else R.string.save_current_reading),
                            tint = if (isReadingSaved) Color(0xFFDCA000) else LocalContentColor.current
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (reading != null) {
                    Crossfade(reading, animationSpec = tween(200), label = "Latest temperature") {
                        ReadingSummary(it)
                    }
                } else if (state.loading || state.problem == null) {
                    CircularProgressIndicator(Modifier.size(32.dp))
                    Text(stringResource(R.string.reading_loading))
                }
                state.problem?.let { problem ->
                    Text(
                        stringResource(problem.messageResource()),
                        color = MaterialTheme.colorScheme.error
                    )
                    if (reading != null) Text(stringResource(R.string.reading_showing_previous))
                }
            }
            Spacer(Modifier.height(32.dp))
            HorizontalDivider()
            if (boxId != null) {
                DashboardLink(R.drawable.ic_alert_history, R.string.alerts_today, onOpenAlerts)
            }
            DashboardLink(
                R.drawable.ic_reading_history,
                R.string.saved_readings_title,
                onOpenSavedReadings
            )

        }
    }
}

@Composable
private fun DashboardLink(icon: Int, label: Int, open: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = open)
            .heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary)
        Text(
            stringResource(label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium
        )
        Icon(
            painterResource(R.drawable.ic_open_readings),
            null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DashboardAction(icon: Int, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        androidx.compose.material3.Icon(
            painterResource(icon),
            contentDescription = stringResource(label)
        )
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
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (reading.temperatureC != null) {
            val (label, colour) = readingStyle(reading.temperatureState)
            Text(
                stringResource(R.string.temperature_value, reading.temperatureC),
                color = colour,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start
            )
            if (label != null) {
                Text(
                    stringResource(label),
                    color = colour,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        } else {
            Text(
                stringResource(R.string.reading_sensor_error),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Start
            )
        }
        Text(
            if (recordedAt != null) stringResource(R.string.recorded_at, recordedAt)
            else stringResource(R.string.reading_time_unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start
        )
        if (reading.freshness == ReadingFreshness.STALE) {
            Text(stringResource(R.string.reading_stale), textAlign = TextAlign.Start)
        } else if (reading.freshness == ReadingFreshness.UNKNOWN && recordedAt != null) {
            Text(stringResource(R.string.reading_freshness_unknown), textAlign = TextAlign.Start)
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
                    reading = LatestReading(
                        "preview",
                        "TS-01",
                        22.4,
                        1796551200000L,
                        ReadingFreshness.STALE
                    )
                ),
                boxId = "TS-01",
                onBookmarkChange = { _, _ -> },
                onOpenAlerts = {}, onOpenSavedReadings = {},
                onOpenSettings = {},
                onOpenAbout = {},
                onOpenAccount = {}
            )
        }
    }
}
