package com.example.tempsafemobile.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tempsafemobile.R
import com.example.tempsafemobile.ui.BackButton
import com.example.tempsafemobile.ui.theme.TempSafeTheme

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    hasError: Boolean = false,
    loadingFailed: Boolean = false,
    onErrorAction: () -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(24.dp)) {
            BackButton(onClick = onBack)
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(16.dp))
            if (hasError) {
                Text(
                    stringResource(R.string.theme_storage_error),
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = onErrorAction) {
                    Text(stringResource(if (loadingFailed) R.string.storage_error_retry else R.string.storage_error_dismiss))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = darkTheme,
                        role = Role.Switch,
                        onValueChange = onDarkThemeChange
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.settings_dark_theme),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(checked = darkTheme, onCheckedChange = null)
            }
        }
    }
}

@Preview(showBackground = true, name = "Settings - light")
@Composable
private fun SettingsLightPreview() {
    TempSafeTheme(darkTheme = false) {
        SettingsScreen(darkTheme = false, onDarkThemeChange = {}, onBack = {})
    }
}

@Preview(showBackground = true, name = "Settings - dark")
@Composable
private fun SettingsDarkPreview() {
    TempSafeTheme(darkTheme = true) {
        SettingsScreen(darkTheme = true, onDarkThemeChange = {}, onBack = {})
    }
}
