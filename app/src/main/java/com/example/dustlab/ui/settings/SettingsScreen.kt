package com.example.dustlab.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dustlab.R
import com.example.dustlab.ui.theme.TempSafeTheme

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp)) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().toggleable(
                    value = darkTheme,
                    role = Role.Switch,
                    onValueChange = onDarkThemeChange
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.settings_dark_theme), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = darkTheme, onCheckedChange = null)
            }
        }
    }
}

@Preview(showBackground = true, name = "Settings - light")
@Composable
private fun SettingsLightPreview() {
    TempSafeTheme(darkTheme = false) {
        SettingsScreen(darkTheme = false, onDarkThemeChange = {})
    }
}

@Preview(showBackground = true, name = "Settings - dark")
@Composable
private fun SettingsDarkPreview() {
    TempSafeTheme(darkTheme = true) {
        SettingsScreen(darkTheme = true, onDarkThemeChange = {})
    }
}
