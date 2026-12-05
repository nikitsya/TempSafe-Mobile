package com.example.dustlab.ui.saved

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dustlab.model.TemperatureReading
import com.example.dustlab.ui.theme.TempSafeTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedReadingsScreen(
    readings: List<TemperatureReading>,
    onDelete: (TemperatureReading) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp)) {
            Text("Saved readings", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (readings.isEmpty()) {
                Text("No saved readings yet. Save a reading from the home screen.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(readings, key = { it.id }) { reading ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(String.format(Locale.UK, "%.1f °C", reading.temperatureC),
                                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                    Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                                        .format(Date(reading.timestamp)))
                                }
                                TextButton(onClick = { onDelete(reading) }) { Text("Delete") }
                            }
                        }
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
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty saved readings")
@Composable
private fun EmptySavedReadingsPreview() {
    TempSafeTheme {
        SavedReadingsScreen(readings = emptyList(), onDelete = {})
    }
}
