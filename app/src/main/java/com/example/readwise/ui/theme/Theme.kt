package com.example.readwise.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.readwise.ui.theme.DarkColorScheme
import com.example.readwise.ui.theme.LightColorScheme
import com.example.readwise.ui.theme.ReadWiseShapes

@Composable
fun ReadWiseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ReadWiseTypography,
        shapes = ReadWiseShapes,
        content = content
    )
}