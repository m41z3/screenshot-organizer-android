// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import io.github.m41z3.screenshotorganizer.data.MediaRepository
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.SettingsRepository
import io.github.m41z3.screenshotorganizer.data.ThemeMode

class OrganizerApp : Application() {
    val repository by lazy { MediaRepository(this) }
    val settings by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        applyThemeMode(settings.settings.value.themeMode)
    }

    fun updateSettings(new: Settings) {
        settings.save(new)
        applyThemeMode(new.themeMode)
    }

    /** Gilt für die ganze App, auch für Systemleisten und Startbildschirm der Activity. */
    private fun applyThemeMode(mode: ThemeMode) = AppCompatDelegate.setDefaultNightMode(
        when (mode) {
            ThemeMode.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
        }
    )
}
