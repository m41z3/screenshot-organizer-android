// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings as SystemSettings
import android.widget.Toast
import androidx.annotation.RawRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.PreviewSize
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.ThemeColor
import io.github.m41z3.screenshotorganizer.data.ThemeMode

private const val REPOSITORY_URL = "https://github.com/m41z3/screenshot-organizer-android"

/** Sprachen stehen in ihrer eigenen Schreibweise, damit man sie immer wiederfindet. */
private val Languages = mapOf(
    "en" to "English",
    "id" to "Bahasa Indonesia",
    "de" to "Deutsch",
    "es" to "Español",
    "fr" to "Français",
    "pt" to "Português (Brasil)",
    "ru" to "Русский",
    "ar" to "العربية",
    "ur" to "اردو",
    "hi" to "हिन्दी",
    "bn" to "বাংলা",
    "zh" to "简体中文",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    onChange: (Settings) -> Unit,
    onLicenses: () -> Unit,
    onBack: () -> Unit,
    textRecognitionSupported: Boolean,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = { Text(stringResource(R.string.settings), Modifier.semantics { heading() }) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            LanguageSetting()
            AppearanceSettings(settings, onChange)
            AccessibilitySettings(settings, onChange)
            SearchSettings(settings, onChange, textRecognitionSupported)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MoveSettings()
            About(onLicenses)
        }
    }
}

@Composable
private fun LanguageSetting() {
    // Nach einer Änderung startet Android die Ansicht neu, dann wird der Wert frisch gelesen.
    // Locale.language liefert für Indonesisch auf älteren Geräten noch „in“, das Sprachkürzel immer „id“.
    val current = AppCompatDelegate.getApplicationLocales()[0]?.toLanguageTag()?.substringBefore('-')
        .takeIf { it in Languages }
    ChoiceSetting(
        title = stringResource(R.string.language),
        options = listOf<String?>(null) + Languages.keys,
        selected = current,
        label = { tag -> Languages[tag] ?: stringResource(R.string.follow_system) },
        onSelect = { tag ->
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag.orEmpty()))
        },
    )
}

@Composable
private fun AppearanceSettings(settings: Settings, onChange: (Settings) -> Unit) {
    Section(R.string.section_appearance)
    ChoiceSetting(
        title = stringResource(R.string.theme),
        options = ThemeMode.entries,
        selected = settings.themeMode,
        label = {
            stringResource(
                when (it) {
                    ThemeMode.System -> R.string.follow_system
                    ThemeMode.Light -> R.string.theme_light
                    ThemeMode.Dark -> R.string.theme_dark
                }
            )
        },
        onSelect = { onChange(settings.copy(themeMode = it)) },
    )
    ChoiceSetting(
        title = stringResource(R.string.color),
        options = availableColors,
        selected = settings.themeColor.takeIf { it in availableColors } ?: ThemeColor.Green,
        label = {
            stringResource(
                when (it) {
                    ThemeColor.Wallpaper -> R.string.color_wallpaper
                    ThemeColor.Green -> R.string.color_green
                    ThemeColor.Blue -> R.string.color_blue
                    ThemeColor.Violet -> R.string.color_violet
                    ThemeColor.Orange -> R.string.color_orange
                }
            )
        },
        disabledText = if (settings.highContrast) stringResource(R.string.color_disabled) else null,
        onSelect = { onChange(settings.copy(themeColor = it)) },
    )
    ChoiceSetting(
        title = stringResource(R.string.preview_size),
        options = PreviewSize.entries,
        selected = settings.previewSize,
        label = {
            stringResource(
                when (it) {
                    PreviewSize.Small -> R.string.size_small
                    PreviewSize.Medium -> R.string.size_medium
                    PreviewSize.Large -> R.string.size_large
                }
            )
        },
        onSelect = { onChange(settings.copy(previewSize = it)) },
    )
}

@Composable
private fun AccessibilitySettings(settings: Settings, onChange: (Settings) -> Unit) {
    val context = LocalContext.current
    Section(R.string.section_accessibility)
    Row(
        Modifier.toggleable(settings.highContrast, role = Role.Switch) { onChange(settings.copy(highContrast = it)) }
            .padding(end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingText(
            stringResource(R.string.high_contrast), stringResource(R.string.high_contrast_text),
            Modifier.weight(1f),
        )
        Switch(checked = settings.highContrast, onCheckedChange = null)
    }
    SettingRow(stringResource(R.string.system_accessibility), stringResource(R.string.system_accessibility_text)) {
        context.open(Intent(SystemSettings.ACTION_ACCESSIBILITY_SETTINGS))
    }
}

/** Auf Handys, die keine Texterkennung können, ist der Schalter aus und gesperrt. */
@Composable
private fun SearchSettings(settings: Settings, onChange: (Settings) -> Unit, supported: Boolean) {
    Section(R.string.section_search)
    val on = supported && settings.textRecognition
    Row(
        Modifier.toggleable(on, enabled = supported, role = Role.Switch) { onChange(settings.copy(textRecognition = it)) }
            .padding(end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingText(
            stringResource(R.string.text_recognition),
            stringResource(if (supported) R.string.text_recognition_text else R.string.text_recognition_unsupported),
            Modifier.weight(1f),
        )
        Switch(checked = on, onCheckedChange = null, enabled = supported)
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun MoveSettings() {
    val context = LocalContext.current
    Section(R.string.move)
    SettingRow(
        stringResource(R.string.manage_title),
        stringResource(if (canManageMedia()) R.string.manage_allowed else R.string.manage_text),
    ) { context.open(Intent(SystemSettings.ACTION_REQUEST_MANAGE_MEDIA, packageUri(context))) }
}

@Composable
private fun About(onLicenses: () -> Unit) {
    val context = LocalContext.current
    Section(R.string.about)
    SettingText(
        stringResource(R.string.app_name), stringResource(R.string.version, versionName(context)),
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    )
    SettingRow(stringResource(R.string.privacy), stringResource(R.string.privacy_text)) {
        context.open(Intent(Intent.ACTION_VIEW, "$REPOSITORY_URL/blob/main/PRIVACY.md".toUri()))
    }
    SettingText(
        stringResource(R.string.origin), stringResource(R.string.origin_text),
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    )
    SettingRow(stringResource(R.string.source_code), REPOSITORY_URL.removePrefix("https://")) {
        context.open(Intent(Intent.ACTION_VIEW, REPOSITORY_URL.toUri()))
    }
    SettingRow(stringResource(R.string.report_problem), stringResource(R.string.report_problem_text)) {
        context.open(Intent(Intent.ACTION_VIEW, "$REPOSITORY_URL/issues".toUri()))
    }
    SettingRow(stringResource(R.string.licenses), stringResource(R.string.licenses_text), onClick = onLicenses)
}

/** Lizenztext dieser App und der mitgelieferten Bibliotheken. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = { Text(stringResource(R.string.licenses), Modifier.semantics { heading() }) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            License(stringResource(R.string.app_name), R.raw.notice)
            HorizontalDivider()
            License("Apache License 2.0", R.raw.libraries, R.raw.apache_2_0)
            HorizontalDivider()
            License("Leptonica, libpng, libjpeg", R.raw.native_licenses)
            HorizontalDivider()
            License("GNU General Public License 3.0", R.raw.gpl_3_0)
        }
    }
}

@Composable
private fun License(title: String, @RawRes vararg texts: Int) {
    val resources = LocalResources.current
    val paragraphs = remember(title) {
        texts.flatMap { text ->
            resources.openRawResource(text).bufferedReader().use { it.readText() }.trim().split(Regex("\\n\\s*\\n"))
        }
    }
    Text(
        title, Modifier.padding(horizontal = 24.dp, vertical = 16.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
    // Absätze einzeln, damit Screenreader nicht den ganzen Text am Stück vorlesen.
    for (paragraph in paragraphs) {
        Text(
            paragraph.trim().replace(Regex("\\s+"), " "),
            Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

// --- Bausteine ---

@Composable
private fun Section(title: Int) {
    Text(
        stringResource(title),
        Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun SettingText(title: String, text: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SettingRow(title: String, text: String, enabled: Boolean = true, onClick: () -> Unit) {
    SettingText(title, text, Modifier.fillMaxWidth().clickable(enabled, role = Role.Button, onClick = onClick))
}

/** Zeile mit dem aktuellen Wert, die eine Auswahl öffnet. */
@Composable
private fun <T> ChoiceSetting(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    disabledText: String? = null,
    onSelect: (T) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    SettingRow(title, disabledText ?: label(selected), enabled = disabledText == null) { open = true }
    if (!open) return
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(title, Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
                for (option in options) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .selectable(option == selected, role = Role.RadioButton) {
                                open = false
                                if (option != selected) onSelect(option)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Text(
                            label(option), Modifier.padding(start = 16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun versionName(context: Context): String =
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

/** Öffnet eine andere App und meldet sich, falls es keine passende gibt. */
internal fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
    }
}
