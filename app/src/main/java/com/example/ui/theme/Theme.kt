package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FrioCarnesColorScheme = darkColorScheme(
    primary = CryoCyan,
    secondary = ColdBlue,
    tertiary = EmeraldValid,
    background = ObsidianBg,
    surface = SurfacePanel,
    surfaceVariant = SurfaceElevated,
    error = CrimsonAlert,
    onPrimary = ObsidianBg,
    onSecondary = TextPrimary,
    onTertiary = ObsidianBg,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrioCarnesColorScheme,
        typography = Typography,
        content = content
    )
}
