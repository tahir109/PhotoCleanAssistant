package com.photocleanassistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SafetyGreen,
    onPrimary = CloudWhite,
    secondary = DeepNavy,
    background = CloudWhite,
    onBackground = SoftSlate,
    surface = CloudWhite,
    onSurface = SoftSlate
)

private val DarkColors = darkColorScheme(
    primary = SafetyGreen,
    onPrimary = DeepNavy,
    background = DeepNavy,
    onBackground = CloudWhite,
    surface = SoftSlate,
    onSurface = CloudWhite
)

@Composable
fun PhotoCleanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
