package com.example.tempsafemobile.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.tempsafemobile.data.demo.DemoTemperatureReadings
import com.example.tempsafemobile.model.TemperatureReading
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    reading: TemperatureReading,
    onNextSample: () -> Unit,
    onSaveReading: (TemperatureReading) -> Unit,
    onOpenSavedReadings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDetails by rememberSaveable { mutableStateOf(false) }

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
            Spacer(modifier = Modifier.height(40.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.sample_data_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Image(
                    painter = painterResource(R.drawable.ic_demo_container),
                    contentDescription = stringResource(R.string.container_illustration),
                    modifier = Modifier.size(112.dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                )
                Crossfade(
                    targetState = reading,
                    animationSpec = tween(200),
                    label = "Temperature sample"
                ) { sample ->
                    ReadingSummary(reading = sample)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onNextSample,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.next_sample))
            }
            TextButton(
                onClick = { onSaveReading(reading) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.save_current_reading))
            }
            TextButton(
                onClick = onOpenSavedReadings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.saved_readings_title))
            }
            TextButton(
                onClick = onOpenAccount,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.account_title))
            }
            TextButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.settings_title))
            }
            TextButton(
                onClick = onOpenAbout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.about_title))
            }
            TextButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(
                        if (showDetails) R.string.hide_reading_details
                        else R.string.show_reading_details
                    )
                )
            }
            AnimatedVisibility(visible = showDetails) {
                Text(
                    text = stringResource(R.string.sample_data_explanation),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReadingSummary(reading: TemperatureReading) {
    val recordedAt = remember(reading.timestamp) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.UK)
            .format(Date(reading.timestamp))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.container_label, reading.boxId),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.temperature_value, reading.temperatureC),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.recorded_at, recordedAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    TempSafeTheme {
        Surface {
            DashboardScreen(
                reading = DemoTemperatureReadings.readings.first(),
                onNextSample = {},
                onSaveReading = {},
                onOpenSavedReadings = {},
                onOpenSettings = {},
                onOpenAbout = {},
                onOpenAccount = {}
            )
        }
    }
}
