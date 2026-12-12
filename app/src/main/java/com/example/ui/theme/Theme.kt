package com.example.ui.theme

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

private val FenixDarkColorScheme =
    darkColorScheme(
        primary = FenixRedLight,
        onPrimary = Color.White,
        primaryContainer = FenixRed,
        onPrimaryContainer = Color.White,
        secondary = FenixGold,
        onSecondary = FenixDark,
        secondaryContainer = FenixGoldLight,
        onSecondaryContainer = FenixDark,
        background = FenixDark,
        onBackground = FenixTextPrimary,
        surface = FenixSurface,
        onSurface = FenixTextPrimary,
        surfaceVariant = FenixCard,
        onSurfaceVariant = FenixTextSecondary,
        outline = FenixCardBorder
    )

private val FenixLightColorScheme =
    lightColorScheme(
        primary = FenixRed,
        onPrimary = Color.White,
        primaryContainer = FenixRedLight,
        onPrimaryContainer = Color.White,
        secondary = FenixGold,
        onSecondary = FenixDark,
        background = Color(0xFFF5F5F5),
        onBackground = Color(0xFF121212),
        surface = Color.White,
        onSurface = Color(0xFF121212),
        surfaceVariant = Color(0xFFEEEEEE),
        onSurfaceVariant = Color(0xFF424242)
    )

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default dark theme as requested for sports app
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> FenixDarkColorScheme
            else -> FenixLightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
