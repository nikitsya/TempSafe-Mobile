package com.example.tempsafemobile.ui.saved

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.painterResource
import com.example.tempsafemobile.ui.readingStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tempsafemobile.R
import com.example.tempsafemobile.ui.BackButton
import com.example.tempsafemobile.model.TemperatureReading
import com.example.tempsafemobile.ui.theme.TempSafeTheme
import java.text.DateFormat
import java.util.Locale
import java.util.Date

@Composable
fun SavedReadingsScreen(
    readings: List<TemperatureReading>,
    onDelete: (TemperatureReading) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    hasError: Boolean = false,
    loadingFailed: Boolean = false,
    onErrorAction: () -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButton(onClick = onBack)
                Text(stringResource(R.string.saved_readings_title), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(16.dp))
            if (hasError) {
                Text(stringResource(R.string.readings_storage_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onErrorAction) {
                    Text(stringResource(if (loadingFailed) R.string.storage_error_retry else R.string.storage_error_dismiss))
                }
            }
            if (readings.isEmpty() && !loadingFailed) {
                Text(stringResource(R.string.saved_readings_empty))
            } else if (readings.isNotEmpty()) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(readings, key = { it.id }) { reading ->
                        val recordedAt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(reading.timestamp))
                        val deleteDescription = stringResource(R.string.saved_reading_delete_description, recordedAt)
                        val (label, colour) = readingStyle(reading.temperatureState)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val status = stringResource(label ?: R.string.range_unknown)
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = colour.copy(alpha = 0.14f),
                                modifier = Modifier.semantics { stateDescription = status }
                            ) {
                                Box(Modifier.sizeIn(minWidth = 76.dp, minHeight = 64.dp)
                                    .padding(8.dp), contentAlignment = Alignment.Center) {
                                    Text(stringResource(R.string.saved_reading_temperature, reading.temperatureC),
                                        color = colour, style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                val time = Date(reading.timestamp)
                                Text(DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.UK).format(time),
                                    style = MaterialTheme.typography.titleSmall)
                                Text(DateFormat.getTimeInstance(DateFormat.SHORT, Locale.UK).format(time),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDelete(reading) }) {
                                Icon(painterResource(R.drawable.ic_delete_reading), deleteDescription)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Saved readings")
@Composable
private fun SavedReadingsPreview() {
    TempSafeTheme {
        SavedReadingsScreen(
            readings = listOf(
                TemperatureReading("sample-1", "demo", 1796472000000L, 4.5),
                TemperatureReading("sample-2", "demo", 1796468400000L, 5.2)
            ),
            onDelete = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty saved readings")
@Composable
private fun EmptySavedReadingsPreview() {
    TempSafeTheme {
        SavedReadingsScreen(readings = emptyList(), onDelete = {}, onBack = {})
    }
}
