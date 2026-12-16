// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.ThemeColor

/** Farben, die auf diesem Gerät verfügbar sind. */
val availableColors: List<ThemeColor> =
    ThemeColor.entries.filter { it != ThemeColor.Wallpaper || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }

@Composable
fun OrganizerTheme(settings: Settings, dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme(settings, dark), content = content)
}

@Composable
private fun colorScheme(settings: Settings, dark: Boolean): ColorScheme = when {
    settings.highContrast -> if (dark) ContrastDark else ContrastLight
    else -> when (settings.themeColor) {
        ThemeColor.Wallpaper -> {
            val context = LocalContext.current
            when {
                Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> if (dark) GreenDark else GreenLight
                dark -> dynamicDarkColorScheme(context)
                else -> dynamicLightColorScheme(context)
            }
        }
        ThemeColor.Green -> if (dark) GreenDark else GreenLight
        ThemeColor.Blue -> if (dark) BlueDark else BlueLight
        ThemeColor.Violet -> if (dark) VioletDark else VioletLight
        ThemeColor.Orange -> if (dark) OrangeDark else OrangeLight
    }
}

/** Schwarz auf Weiß. Die Flächen unterscheiden sich nur leicht, der Text bleibt überall bei mindestens 15:1. */
private val ContrastLight = run {
    val surface = Color.White
    val raised = Color(0xFFEBEBEB)
    lightColorScheme(
        primary = Color.Black, onPrimary = Color.White,
        primaryContainer = Color.Black, onPrimaryContainer = Color.White,
        secondary = Color.Black, onSecondary = Color.White,
        secondaryContainer = Color.Black, onSecondaryContainer = Color.White,
        background = surface, onBackground = Color.Black,
        surface = surface, onSurface = Color.Black,
        surfaceVariant = raised, onSurfaceVariant = Color.Black,
        inverseSurface = Color.Black, inverseOnSurface = Color.White, inversePrimary = Color.White,
        error = Color(0xFF8C0009), onError = Color.White,
        outline = Color.Black, outlineVariant = Color.Black,
        surfaceContainerLowest = surface, surfaceContainerLow = surface, surfaceContainer = raised,
        surfaceContainerHigh = raised, surfaceContainerHighest = raised,
    )
}

/** Weiß auf Schwarz. */
private val ContrastDark = run {
    val surface = Color.Black
    val raised = Color(0xFF1C1C1C)
    darkColorScheme(
        primary = Color.White, onPrimary = Color.Black,
        primaryContainer = Color.White, onPrimaryContainer = Color.Black,
        secondary = Color.White, onSecondary = Color.Black,
        secondaryContainer = Color.White, onSecondaryContainer = Color.Black,
        background = surface, onBackground = Color.White,
        surface = surface, onSurface = Color.White,
        surfaceVariant = raised, onSurfaceVariant = Color.White,
        inverseSurface = Color.White, inverseOnSurface = Color.Black, inversePrimary = Color.Black,
        error = Color(0xFFFFB4AB), onError = Color.Black,
        outline = Color.White, outlineVariant = Color.White,
        surfaceContainerLowest = surface, surfaceContainerLow = surface, surfaceContainer = raised,
        surfaceContainerHigh = raised, surfaceContainerHighest = raised,
    )
}
