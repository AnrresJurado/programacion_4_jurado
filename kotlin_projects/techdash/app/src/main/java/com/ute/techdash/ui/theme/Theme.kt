package com.ute.techdash.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TechBlue40,
    onPrimary = Color.White,
    primaryContainer = TechBlueContainer40,
    onPrimaryContainer = Color(0xFF001A41),
    secondary = CyanTeal40,
    onSecondary = Color.White,
    secondaryContainer = CyanTealContainer40,
    onSecondaryContainer = Color(0xFF001F24),
    error = SlateCoral40,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TechBlue80,
    onPrimary = Color(0xFF002E69),
    primaryContainer = TechBlueContainer80,
    onPrimaryContainer = TechBlueContainer40,
    secondary = CyanTeal80,
    onSecondary = Color(0xFF00363D),
    secondaryContainer = CyanTealContainer80,
    onSecondaryContainer = CyanTealContainer40,
    error = SlateCoral80,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark
)

@Composable
fun TechDashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}