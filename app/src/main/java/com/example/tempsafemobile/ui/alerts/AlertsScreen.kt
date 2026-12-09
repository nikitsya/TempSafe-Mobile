package com.example.tempsafemobile.ui.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tempsafemobile.R
import com.example.tempsafemobile.data.remote.TempSafeClient
import com.example.tempsafemobile.ui.BackButton
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.UK).withZone(dublin)
private val checkedTime = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.UK).withZone(dublin)

@Composable
fun AlertsScreen(boxId: String, onSessionExpired: () -> Unit, onBack: () -> Unit) {
    var request by remember { mutableIntStateOf(0) }
    var history by remember(boxId, request) { mutableStateOf<AlertHistory?>(null) }
    var failed by remember(boxId, request) { mutableStateOf(false) }
    LaunchedEffect(boxId, request) {
        try {
            history = loadAlerts(TempSafeClient.service, boxId, Instant.now())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (error is HttpException && error.code() == 401) onSessionExpired() else failed = true
        }
    }
    AlertsContent(boxId, history, failed, onBack, onRefresh = { request++ })
}

@Composable
internal fun AlertsContent(
    boxId: String,
    history: AlertHistory?,
    failed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .padding(horizontal = 20.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButton(onBack)
                Text(
                    stringResource(R.string.alerts_today), modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onRefresh, enabled = failed || history != null) {
                    Icon(
                        painterResource(R.drawable.ic_refresh),
                        stringResource(R.string.refresh_alerts)
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_demo_container),
                            null,
                            modifier = Modifier.size(34.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                stringResource(R.string.container_label, boxId),
                                style = MaterialTheme.typography.titleMedium
                            )
                            history?.let {
                                Text(
                                    stringResource(
                                        R.string.alerts_checked,
                                        checkedTime.format(it.checked)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                when {
                    failed -> item {
                        AlertsNotice(
                            R.drawable.ic_alert_history,
                            R.string.alerts_load_error
                        )
                    }

                    history == null -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    history.episodes.isEmpty() -> item {
                        if (history.hasMeasurements) AlertsNotice(
                            R.drawable.ic_check,
                            R.string.alerts_none
                        )
                        else AlertsNotice(
                            R.drawable.ic_reading_gap,
                            R.string.alerts_no_measurements
                        )
                    }

                    else -> items(history.episodes) { episode ->
                        ListItem(
                            leadingContent = {
                                Icon(
                                    painterResource(R.drawable.ic_alert_history),
                                    null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            headlineContent = {
                                Text(
                                    if (episode.ongoing) "${clock.format(episode.start)} · Ongoing"
                                    else if (episode.start == episode.last) clock.format(episode.start)
                                    else "${clock.format(episode.start)} – ${clock.format(episode.last)}"
                                )
                            },
                            supportingContent = { Text("Last alert reading") },
                            trailingContent = {
                                Text(
                                    stringResource(R.string.temperature_value, episode.temperature),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertsNotice(icon: Int, label: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(
                painterResource(icon), null, modifier = Modifier
                    .padding(18.dp)
                    .size(32.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
    }
}
