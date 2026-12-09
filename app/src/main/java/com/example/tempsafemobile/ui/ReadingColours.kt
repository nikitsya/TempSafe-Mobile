package com.example.tempsafemobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.tempsafemobile.R
import java.util.Locale

internal data class ReadingStyle(val label: Int?, val colour: Color)

@Composable
internal fun readingStyle(state: String?): ReadingStyle {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (state?.lowercase(Locale.ROOT)) {
        "normal" -> ReadingStyle(
            R.string.range_normal,
            if (dark) Color(0xFF80DBC2) else Color(0xFF006B55)
        )

        "warning" -> ReadingStyle(
            R.string.range_warning,
            if (dark) Color(0xFFFFD65C) else Color(0xFF856000)
        )

        "alert" -> ReadingStyle(R.string.range_alert, MaterialTheme.colorScheme.error)
        else -> ReadingStyle(null, MaterialTheme.colorScheme.onSurface)
    }
}
