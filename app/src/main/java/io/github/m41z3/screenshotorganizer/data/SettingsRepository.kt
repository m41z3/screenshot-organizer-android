// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { System, Light, Dark }

/** [Wallpaper] übernimmt die Farben des Hintergrundbilds und braucht Android 12. */
enum class ThemeColor { Wallpaper, Green, Blue, Violet, Orange }

/** Höhe der Vorschau in der Liste und Mindestbreite im Raster, beides in dp. */
enum class PreviewSize(val listHeight: Int, val gridWidth: Int) {
    Small(112, 80),
    Medium(150, 104),
    Large(230, 160),
}

/** Wählbare Pausen zwischen zwei Sitzungen in Minuten. Kurze Pausen sind feiner abgestuft. */
val SESSION_GAPS = listOf(1, 2, 5, 10, 15, 20, 30, 45, 60, 120, 240, 480)

data class Settings(
    val themeMode: ThemeMode = ThemeMode.System,
    val themeColor: ThemeColor = ThemeColor.Wallpaper,
    val previewSize: PreviewSize = PreviewSize.Medium,
    val highContrast: Boolean = false,
    val sessionGapMinutes: Int = 30,
    /** Text in Screenshots erkennen, damit die Suche funktioniert. Nur wirksam, wo das Gerät es kann. */
    val textRecognition: Boolean = true,
)

/** Merkt sich Aussehen und Sitzungspause. Die Sprache verwaltet Android selbst. */
class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun save(settings: Settings) {
        preferences.edit {
            putString(KEY_MODE, settings.themeMode.name)
            putString(KEY_COLOR, settings.themeColor.name)
            putString(KEY_PREVIEW, settings.previewSize.name)
            putBoolean(KEY_CONTRAST, settings.highContrast)
            putInt(KEY_GAP, settings.sessionGapMinutes)
            putBoolean(KEY_TEXT, settings.textRecognition)
        }
        _settings.value = settings
    }

    /** Der Hinweis zum Wischen verschwindet nach der ersten Zeitreise für immer. */
    var travelHintSeen: Boolean
        get() = preferences.getBoolean(KEY_TRAVEL_HINT, false)
        set(value) = preferences.edit { putBoolean(KEY_TRAVEL_HINT, value) }

    /** Android fragt nur einmal, ob die App den Fortschritt der Texterkennung anzeigen darf. */
    var notificationsAsked: Boolean
        get() = preferences.getBoolean(KEY_NOTIFICATIONS_ASKED, false)
        set(value) = preferences.edit { putBoolean(KEY_NOTIFICATIONS_ASKED, value) }

    private fun read(): Settings {
        val default = Settings()
        return Settings(
            themeMode = readEnum(KEY_MODE, default.themeMode),
            themeColor = readEnum(KEY_COLOR, default.themeColor),
            previewSize = readEnum(KEY_PREVIEW, default.previewSize),
            highContrast = preferences.getBoolean(KEY_CONTRAST, default.highContrast),
            sessionGapMinutes = preferences.getInt(KEY_GAP, default.sessionGapMinutes)
                .takeIf { it in SESSION_GAPS } ?: default.sessionGapMinutes,
            textRecognition = preferences.getBoolean(KEY_TEXT, default.textRecognition),
        )
    }

    private inline fun <reified T : Enum<T>> readEnum(key: String, default: T): T {
        val name = preferences.getString(key, null)
        return enumValues<T>().find { it.name == name } ?: default
    }

    private companion object {
        const val KEY_MODE = "theme_mode"
        const val KEY_COLOR = "theme_color"
        const val KEY_PREVIEW = "preview_size"
        const val KEY_CONTRAST = "high_contrast"
        const val KEY_GAP = "session_gap_minutes"
        const val KEY_TEXT = "text_recognition"
        const val KEY_NOTIFICATIONS_ASKED = "notifications_asked"
        const val KEY_TRAVEL_HINT = "travel_hint_seen"
    }
}
