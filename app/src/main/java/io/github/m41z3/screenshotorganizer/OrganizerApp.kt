// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.Configuration
import io.github.m41z3.screenshotorganizer.data.MediaRepository
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.SettingsRepository
import io.github.m41z3.screenshotorganizer.data.ThemeMode
import io.github.m41z3.screenshotorganizer.ocr.TextRecognition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class OrganizerApp : Application(), Configuration.Provider {
    val repository by lazy { MediaRepository(this) }
    val settings by lazy { SettingsRepository(this) }
    val textRecognition by lazy { TextRecognition(this, repository, settings) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** WorkManager startet erst, wenn die Texterkennung ihn braucht. */
    override val workManagerConfiguration: Configuration get() = Configuration.Builder().build()

    override fun onCreate() {
        super.onCreate()
        applyThemeMode(settings.settings.value.themeMode)
    }

    fun updateSettings(new: Settings) {
        val old = settings.settings.value
        settings.save(new)
        applyThemeMode(new.themeMode)
        if (old.textRecognition && !new.textRecognition) scope.launch { textRecognition.disable() }
        if (!old.textRecognition && new.textRecognition) textRecognition.schedule()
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
