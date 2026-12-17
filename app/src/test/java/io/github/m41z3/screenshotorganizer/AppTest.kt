// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.Manifest
import android.app.Application
import android.app.LocaleManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.provider.Settings.Global
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import io.github.m41z3.screenshotorganizer.data.PreviewSize
import io.github.m41z3.screenshotorganizer.data.SESSION_GAPS
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.SettingsRepository
import io.github.m41z3.screenshotorganizer.data.ThemeColor
import io.github.m41z3.screenshotorganizer.data.ThemeMode
import io.github.m41z3.screenshotorganizer.data.normalizeForSearch
import io.github.m41z3.screenshotorganizer.data.sorted
import io.github.m41z3.screenshotorganizer.ocr.TextEngine
import io.github.m41z3.screenshotorganizer.ocr.TextReader
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w411dp-h891dp-420dpi")
class AppTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var media: FakeMediaProvider
    private var scenario: ActivityScenario<MainActivity>? = null
    private val app = ApplicationProvider.getApplicationContext<OrganizerApp>()

    @Before
    fun setUp() {
        media = Robolectric.buildContentProvider(FakeMediaProvider::class.java).create("media").get()
        fun day(ago: Long) = LocalDate.now().minusDays(ago).format(DateTimeFormatter.BASIC_ISO_DATE)
        var id = 1L
        fun shots(ago: Long, hour: Int, apps: List<String>) = apps.forEachIndexed { i, app ->
            media.rows += FakeMediaProvider.Row(
                id++, "Screenshot_${day(ago)}_%02d%02d00_$app.jpg".format(Locale.ROOT, hour, i * 4), "DCIM/Screenshots/",
            )
        }
        shots(400, 9, listOf("Maps", "Maps"))
        shots(3, 16, List(8) { "Reddit" })
        shots(1, 20, List(7) { if (it % 3 == 0) "YouTube" else "Chrome" })
        shots(0, 11, listOf("MacroDroid", "Einstellungen", "Chrome"))
        for (path in listOf("DCIM/GenAI/", "DCIM/Camera/", "Pictures/Urlaub/", "Pictures/WhatsApp/Status/", "Download/X/")) {
            media.rows += FakeMediaProvider.Row(id++, "bild$id.jpg", path)
        }
    }

    @After
    fun tearDown() {
        scenario?.close()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    private fun start(move: String = "Verschieben") {
        shadowOf(app as Application).grantPermissions(
            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.ACCESS_MEDIA_LOCATION,
        )
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitUntil(10_000) { compose.onAllNodesWithText(move).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun save(name: String, node: SemanticsNodeInteraction = compose.onRoot()) {
        Thread.sleep(600)
        compose.waitForIdle()
        Thread.sleep(300)
        compose.waitForIdle()
        val dir = File("build/ansichten").apply { mkdirs() }
        val bitmap = node.captureToImage().asAndroidBitmap()
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `fragt zuerst nach der Berechtigung`() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.onNodeWithText("Zugriff erlauben").assertIsDisplayed()
        save("1_berechtigung")
    }

    @Test
    fun `zeigt Sitzungen, Auswahl und Grossansicht`() {
        start()
        compose.onNodeWithText("20 Bilder in 4 Sitzungen").assertIsDisplayed()
        save("2_sitzungen")
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithText("7 von 7 ausgewählt").assertIsDisplayed()
        compose.onNodeWithContentDescription("Bild 1 auswählen").performClick()
        compose.onNodeWithText("6 Bilder verschieben").assertIsDisplayed()
        save("3_auswahl")
        compose.onNodeWithContentDescription("Bild 1 von 7, 20:00, YouTube").performClick()
        compose.onNodeWithText("1 von 7").assertIsDisplayed()
        compose.onNodeWithText("Wische hoch", substring = true).assertIsDisplayed()
        save("4_gross")
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("6 von 7 ausgewählt").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "+night")
    fun `dunkle Ansicht`() {
        start()
        save("5_dunkel")
    }

    private fun language(name: String, move: String, summary: String, selected: String) {
        start(move)
        compose.onNodeWithText(summary).assertIsDisplayed()
        save("sprache_${name}_liste")
        compose.onAllNodesWithText("YouTube", substring = true).onFirst().performClick()
        compose.onNodeWithText(selected).assertIsDisplayed()
        save("sprache_${name}_auswahl")
    }

    @Test
    @Config(qualifiers = "+en-rUS")
    fun `Englisch`() = language("en", "Move", "20 images in 4 sessions", "7 of 7 selected")

    @Test
    @Config(qualifiers = "+fr-rFR")
    fun `Franzoesisch`() = language("fr", "Déplacer", "20 images · 4 sessions", "Sélection\u00a0: 7 sur 7")

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun `Russisch`() = language("ru", "Переместить", "20 изображений · 4 сеанса", "Выбрано: 7 из 7")

    @Test
    @Config(qualifiers = "+zh-rCN")
    fun `Chinesisch`() = language("zh", "移动", "20 张图片 · 4 个时段", "已选择 7/7")

    @Test
    @Config(qualifiers = "+it-rIT")
    fun `andere Sprachen zeigen Englisch`() = language("it", "Move", "20 images in 4 sessions", "7 of 7 selected")

    @Test
    fun `Ordnerauswahl sucht und legt neu an`() {
        app.repository.rememberFolder("DCIM/GenAI/")
        start()
        compose.onAllNodesWithText("Verschieben").onFirst().performClick()
        compose.onNodeWithText("Wohin verschieben?").assertIsDisplayed()
        compose.onNodeWithText("Urlaub").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("X").fetchSemanticsNodes().size)
        save("6_ordner", compose.onNode(isDialog()))
        compose.onNode(hasSetTextAction()).performTextInput("Küche")
        compose.onNode(hasText("„Küche“ neu anlegen") and hasClickAction()).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("/")
        compose.onNodeWithText("Dieser Name ist nicht möglich.").assertIsDisplayed()
    }

    private fun openSettings() {
        start()
        compose.onNodeWithContentDescription("Einstellungen").performClick()
    }

    private fun choose(setting: String, option: String) {
        compose.onNodeWithText(setting).performScrollTo().performClick()
        compose.onNode(hasText(option) and isSelectable()).performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun `Einstellungen bleiben gespeichert`() {
        openSettings()
        save("7_einstellungen")
        choose("Farbe", "Orange")
        choose("Größe der Vorschaubilder", "Groß")
        choose("Design", "Dunkel")
        compose.onNodeWithText("Hoher Kontrast").performScrollTo().performClick()
        compose.onNodeWithText("Bei hohem Kontrast nicht verfügbar").assertExists()
        val expected = Settings(ThemeMode.Dark, ThemeColor.Orange, PreviewSize.Large, highContrast = true)
        assertEquals(expected, SettingsRepository(app).settings.value)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())
        save("8_einstellungen_kontrast")
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("20 Bilder in 4 Sitzungen").assertIsDisplayed()
        save("9_kontrast_dunkel")
    }

    /** Tut so, als könne das Gerät Text erkennen, und legt schon erkannten Text an. */
    private fun fakeRecognition(available: Boolean, texts: Map<Long, String> = emptyMap()) {
        app.textRecognition.key = TestKey()
        app.textRecognition.engine = object : TextEngine {
            override val available = available
            override fun open(languages: List<String>): TextReader? = null
        }
        runBlocking {
            app.textRecognition.index.open("deu+eng")
            app.textRecognition.index.add(texts.mapValues { normalizeForSearch(it.value) }) { true }
        }
    }

    @Test
    fun `Lupe sucht Text in Screenshots`() {
        fakeRecognition(true, mapOf(19L to "Bahnticket München", 4L to "Ticket kaufen", 5L to "Rezept"))
        start()
        save("15_lupe")
        compose.onNodeWithContentDescription("Suchen").performClick()
        compose.onNodeWithText("Text aus 3 von 20 Screenshots gelesen", substring = true).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("tiket")
        compose.waitUntil(5_000) { compose.onAllNodesWithText("2 Screenshots gefunden").fetchSemanticsNodes().isNotEmpty() }
        save("16_suche")
        compose.onNode(hasSetTextAction()).performTextInput(" münchen")
        compose.waitUntil(5_000) { compose.onAllNodesWithText("1 Screenshot gefunden").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Heute", substring = true).performClick()
        compose.onNodeWithText("2 von 3").assertIsDisplayed()
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("1 Screenshot gefunden").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("20 Bilder in 4 Sitzungen").assertIsDisplayed()
    }

    @Test
    fun `Abschalten versteckt die Lupe und loescht den Text`() {
        fakeRecognition(true, mapOf(19L to "Bahnticket"))
        openSettings()
        compose.onNodeWithText("Text in Screenshots erkennen").performScrollTo().assertIsOn().performClick()
        compose.waitUntil(5_000) { app.textRecognition.index.texts.value.isEmpty() }
        assertEquals(false, SettingsRepository(app).settings.value.textRecognition)
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("20 Bilder in 4 Sitzungen").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Suchen").assertCountEquals(0)
    }

    @Test
    fun `ohne Texterkennung keine Lupe und gesperrter Schalter`() {
        fakeRecognition(false)
        openSettings()
        compose.onAllNodesWithContentDescription("Suchen").assertCountEquals(0)
        compose.onNodeWithText("Auf diesem Handy nicht verfügbar.").performScrollTo().assertIsDisplayed()
        compose.onNode(hasText("Text in Screenshots erkennen", substring = true)).assertIsNotEnabled().assertIsOff()
        save("17_ohne_texterkennung")
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onAllNodesWithContentDescription("Suchen").assertCountEquals(0)
    }

    @Test
    fun `Lizenzen nennen Tesseract`() {
        openSettings()
        compose.onNodeWithText("Lizenzen", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Tesseract OCR:", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Leptonica, libpng, libjpeg").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `Regler gruppiert sofort neu und merkt sich den Wert`() {
        start()
        val slider = compose.onNodeWithContentDescription("Pause zwischen Sitzungen")
        slider.assert(hasStateDescription("30 Minuten"))
        fun set(position: Int) = slider.performSemanticsAction(SemanticsActions.SetProgress) { it(position.toFloat()) }
        set(0)
        slider.assert(hasStateDescription("1 Minute"))
        compose.onNodeWithText("20 Bilder in 20 Sitzungen").assertIsDisplayed()
        save("14_regler_minute")
        set(SESSION_GAPS.lastIndex)
        slider.assert(hasStateDescription("8 Stunden"))
        compose.onNodeWithText("20 Bilder in 4 Sitzungen").assertIsDisplayed()
        // Der gemeldete Bereich ragt seitlich über die Bedienfläche hinaus, daher nicht ganz am Rand ansetzen.
        slider.performTouchInput { swipe(centerRight - Offset(60f, 0f), center, 400) }
        slider.assert(hasStateDescription("30 Minuten"))
        assertEquals(30, SettingsRepository(app).settings.value.sessionGapMinutes)
    }

    @Test
    fun `Sprache wird an Android uebergeben`() {
        openSettings()
        choose("Sprache", "Français")
        val locales = app.getSystemService(LocaleManager::class.java).applicationLocales
        assertEquals("fr", locales.toLanguageTags())
    }

    @Test
    fun `Info zeigt Version und Lizenzen`() {
        openSettings()
        val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName
        compose.onNodeWithText("Version $version").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("mit Hilfe von KI (Claude Opus 5.5)", substring = true).performScrollTo().assertIsDisplayed()
        save("10_info")
        compose.onNodeWithText("Datenschutz").performScrollTo().performClick()
        val opened = shadowOf(app as Application).nextStartedActivity
        assertEquals("https://github.com/m41z3/screenshot-organizer-android/blob/main/PRIVACY.md", opened.dataString)
        compose.onNodeWithText("Lizenzen").performScrollTo().performClick()
        compose.onNodeWithText("Copyright (C) 2026 m41z3").assertExists()
        compose.onAllNodesWithText("Apache License", substring = true).onFirst().assertExists()
        compose.onNodeWithText("Copyright JetBrains", substring = true).assertExists()
        compose.onNodeWithText("Material Icons", substring = true).assertExists()
        compose.onNodeWithText("GNU General Public License 3.0").assertExists()
        compose.onAllNodesWithText("MIT License", substring = true).assertCountEquals(0)
        compose.onNodeWithText("[name of copyright owner]", substring = true).assertDoesNotExist()
        save("11_lizenzen")
    }

    @Test
    fun `alles bleibt bei doppelter Schrift bedienbar`() {
        RuntimeEnvironment.setFontScale(2f)
        start()
        save("12_schrift_liste")
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithText("7 von 7 ausgewählt").assertIsDisplayed()
        compose.onNodeWithText("Auswahl aufheben").assertIsDisplayed()
        compose.onNodeWithText("7 Bilder verschieben").assertIsDisplayed()
        save("13_schrift_auswahl")
    }

    @Test
    fun `Screenreader bekommt eindeutige Beschreibungen`() {
        start()
        // Vorschaubilder der Liste werden übersprungen, jede Schaltfläche nennt ihre Sitzung.
        assertEquals(1, compose.onAllNodesWithContentDescription("Sitzung verschieben: Gestern, 20:00 – 20:24")
            .fetchSemanticsNodes().size)
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithContentDescription("Bild 2 von 7, 20:04, Chrome").assertIsDisplayed()
        compose.onNodeWithContentDescription("Bild 2 auswählen").assertIsOn().performClick().assertIsOff()
    }

    @Test
    fun `jede Sprache fuellt dieselben Platzhalter`() {
        val placeholder = Regex("""%(\d\$)?[ds]""")
        fun resources(tag: String) = app.createConfigurationContext(
            Configuration(app.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        ).resources
        val english = resources("en")
        for (tag in listOf("de", "fr", "ru", "zh", "es", "pt", "id", "hi", "bn", "ar", "ur")) {
            val translated = resources(tag)
            assertNotEquals(tag, english.getString(R.string.settings), translated.getString(R.string.settings))
            for (field in R.string::class.java.fields.filter { !it.name.contains("_m3c_") }) {
                val id = field.getInt(null)
                fun parts(text: CharSequence) = placeholder.findAll(text).map { it.value }.sorted().toList()
                if (english.getResourcePackageName(id) == app.packageName) {
                    assertEquals("$tag ${field.name}", parts(english.getText(id)), parts(translated.getText(id)))
                }
            }
            for (count in listOf(0, 1, 2, 3, 11, 21, 100, 1_000_000)) {
                val text = translated.getQuantityString(R.plurals.moved, count, count, "X")
                assertTrue("$tag $text", "X" in text && "%" !in text)
            }
        }
    }

    @Test
    @Config(qualifiers = "+ar-rEG-ldrtl")
    fun `Arabisch blaettert von rechts nach links`() {
        addHistory()
        start(app.getString(R.string.move))
        save("sprache_ar_liste")
        compose.onNodeWithText(app.getString(R.string.yesterday), substring = true).performClick()
        save("sprache_ar_auswahl")
        fun position(i: Int) = app.getString(R.string.image_position, i, 7)
        fun similar(i: Int) = app.getString(R.string.travel_similar, "Chrome", i, 22)
        compose.onNodeWithContentDescription(app.getString(R.string.image_description, 2, 7, "Chrome").substringBefore("Chrome"), substring = true)
            .performClick()
        compose.onNodeWithText(position(2)).assertIsDisplayed()
        val stage = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        // Das nächste Bild liegt links, also zieht der Finger nach rechts.
        stage.performTouchInput { swipe(center, center + Offset(0.6f * width, 0f), 150) }
        compose.onNodeWithText(position(3)).assertIsDisplayed()
        stage.performTouchInput { swipe(center, center + Offset(0f, -0.4f * height), 150) }
        compose.onNodeWithText(similar(18)).assertIsDisplayed()
        save("sprache_ar_reise")
        compose.onNodeWithText(app.getString(R.string.trail), substring = true).performClick()
        save("sprache_ar_verlauf")
    }

    /** Verschiebt über die App, wie nach Androids Rückfrage. */
    private fun moveInApp(ids: List<Long>) {
        lateinit var vm: MainViewModel
        scenario!!.onActivity { vm = ViewModelProvider(it, MainViewModel.Factory)[MainViewModel::class.java] }
        vm.move(vm.state.value.sessions.flatMap { it.screenshots }.filter { it.id in ids }, "DCIM/Neu/")
        compose.waitForIdle()
        vm.onConsentResult(granted = true)
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Rückgängig").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun `Rueckgaengig bleibt in der Sitzung`() {
        start()
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        // Auch ohne ihr erstes Bild bleibt die Sitzung offen.
        moveInApp(listOf(11))
        compose.onNodeWithText("6 von 6 ausgewählt").assertIsDisplayed()
        compose.onNodeWithText("Rückgängig").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("7 von 7 ausgewählt").fetchSemanticsNodes().isNotEmpty() }
        // Ist die ganze Sitzung weg, kommt sie mit Rückgängig wieder.
        moveInApp((11L..17L).toList())
        compose.onNodeWithText("13 Bilder in 3 Sitzungen").assertIsDisplayed()
        compose.onNodeWithText("Rückgängig").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("7 von 7 ausgewählt").fetchSemanticsNodes().isNotEmpty() }
    }

    // --- Zeitreise ---

    /** Chrome-Screenshots über anderthalb Jahre, einige liegen schon in „Rezepte“. */
    private fun addHistory() {
        val days = listOf<Long>(5, 12, 40, 41, 44, 75, 120, 121, 160, 210, 250, 251, 252, 300, 380, 470, 520)
        days.forEachIndexed { i, ago ->
            val day = LocalDate.now().minusDays(ago).format(DateTimeFormatter.BASIC_ISO_DATE)
            val sorted = i in 6..7
            media.rows += FakeMediaProvider.Row(
                100L + i, "Screenshot_${day}_180500_Chrome.jpg", if (sorted) "DCIM/Rezepte/" else "DCIM/Screenshots/",
            )
        }
    }

    /** Öffnet „Gestern“, Bild 2: ein Chrome-Screenshot mitten in der Sitzung. */
    private fun openChrome() {
        start()
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithContentDescription("Bild 2 von 7, 20:04, Chrome").performClick()
        compose.onNodeWithText("2 von 7").assertIsDisplayed()
    }

    private fun stage() = compose.onNode(hasContentDescription("Bild ", substring = true) and hasLiveRegion())

    private fun hasLiveRegion() = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)

    private fun swipeStage(dx: Float, dy: Float) {
        stage().performTouchInput { swipe(center, center + Offset(dx * width, dy * height), 150) }
        compose.waitForIdle()
    }

    @Test
    fun `Wischen reist durch Zeit und Sitzung`() {
        addHistory()
        openChrome()
        compose.onNodeWithText("Chrome: 18 von 22").assertIsDisplayed()
        save("20_reise_start")
        swipeStage(0f, -0.4f)
        compose.onNodeWithText("Chrome: 17 von 22").assertIsDisplayed()
        compose.onNodeWithText("vor 5 Tagen", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Wische hoch", substring = true).assertDoesNotExist()
        // In der anderen Zeit gehört das Bild zu einer anderen Sitzung.
        compose.onNodeWithText("1 von 1").assertIsDisplayed()
        swipeStage(0f, 0.4f)
        compose.onNodeWithText("2 von 7").assertIsDisplayed()
        swipeStage(-0.6f, 0f)
        compose.onNodeWithText("3 von 7").assertIsDisplayed()
        swipeStage(0.6f, 0f)
        swipeStage(0.6f, 0f)
        compose.onNodeWithText("1 von 7").assertIsDisplayed()
        compose.onNodeWithText("YouTube: 1 von 3").assertIsDisplayed()
        // Davor ist die Sitzung zu Ende, das Bild federt zurück.
        swipeStage(0.6f, 0f)
        compose.onNodeWithText("1 von 7").assertIsDisplayed()
    }

    @Test
    fun `Bewegung in Bildern`() {
        addHistory()
        openChrome()
        for ((name, dy) in listOf("21_reise_vergangenheit" to -0.27f, "22_reise_zurueck" to 0.27f)) {
            stage().performTouchInput { down(center); repeat(10) { moveBy(Offset(0f, dy * height / 10)) } }
            save(name)
            stage().performTouchInput { moveBy(Offset(0f, -dy * height)); up() }
            compose.waitForIdle()
        }
        stage().performTouchInput { down(center); repeat(10) { moveBy(Offset(-width * 0.04f, 0f)) } }
        save("23_reise_seitlich")
        stage().performTouchInput { cancel() }
    }

    @Test
    fun `Barplot springt, faehrt und findet zurueck`() {
        addHistory()
        openChrome()
        val chart = compose.onNodeWithContentDescription("22 Bilder", substring = true)
        chart.performTouchInput { click(centerLeft + Offset(4f, 0f)) }
        compose.onNodeWithText("Chrome: 1 von 22").assertIsDisplayed()
        save("24_reise_ziel")
        compose.onNodeWithText("Zum Ausgangsbild").performClick()
        compose.onNodeWithText("Chrome: 18 von 22").assertIsDisplayed()
        compose.onNodeWithText("Reiseverlauf (2)").assertIsDisplayed()
        // Beim Ziehen zählt nur das Bild, bei dem der Finger loslässt.
        chart.performTouchInput { swipe(centerRight, centerLeft + Offset(4f, 0f), 400) }
        compose.onNodeWithText("Chrome: 1 von 22").assertIsDisplayed()
        compose.onNodeWithText("Reiseverlauf (2)").assertIsDisplayed()
        compose.onNodeWithContentDescription("Richtung heute reisen").performClick()
        compose.onNodeWithText("Chrome: 2 von 22").assertIsDisplayed()
        compose.onNodeWithText("Reiseverlauf (3)").assertIsDisplayed()
    }

    @Test
    fun `Reiseverlauf waehlt, filtert und verschiebt`() {
        addHistory()
        openChrome()
        repeat(4) { compose.onNodeWithContentDescription("In die Vergangenheit reisen").performClick(); compose.waitForIdle() }
        repeat(2) { compose.onNodeWithContentDescription("Richtung heute reisen").performClick(); compose.waitForIdle() }
        swipeStage(0.6f, 0f)
        compose.onNodeWithText("Reiseverlauf (5)").performClick()
        compose.onNodeWithText("5 von 5 ausgewählt").assertIsDisplayed()
        compose.onNodeWithContentDescription("Bild 2 auswählen").performClick()
        compose.onNodeWithText("4 Bilder verschieben").assertIsDisplayed()
        save("25_verlauf")
        // Einsortierte Bilder kommen dazu, sind aber nicht ausgewählt.
        compose.onNodeWithText("Alle aus Chrome hinzufügen (17)").performClick()
        compose.onNodeWithText("19 von 22 ausgewählt").assertIsDisplayed()
        save("26_verlauf_alle")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(12)
        compose.onAllNodesWithText("In „Rezepte“").onFirst().assertIsDisplayed()
        save("27_verlauf_ordner")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)).onFirst()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(10f) }
        compose.onNodeWithText("19 von 22 ausgewählt").assertDoesNotExist()
        save("28_verlauf_zeitraum")
        compose.onNodeWithText("verschieben", substring = true).performClick()
        compose.onNodeWithText("Ähnliche liegen hier").assertIsDisplayed()
        save("29_ordner_aehnlich", compose.onNode(isDialog()))
    }

    @Test
    fun `Zurueck fuehrt aus einem Bild wieder in den Reiseverlauf`() {
        addHistory()
        openChrome()
        compose.onNodeWithContentDescription("In die Vergangenheit reisen").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Reiseverlauf (2)").performClick()
        compose.onNodeWithText("2 von 2 ausgewählt").assertIsDisplayed()
        compose.onAllNodes(SemanticsMatcher("Dorthin reisen") {
            it.config.getOrElseNullable(SemanticsActions.OnClick) { null }?.label == "Dorthin reisen"
        }).onFirst().performClick()
        compose.onNodeWithText("2 von 2 ausgewählt").assertDoesNotExist()
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("2 von 2 ausgewählt").assertIsDisplayed()
        // Aus dem Verlauf zurück geht es zum Bild und von dort wie gewohnt hinaus.
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("Reiseverlauf (2)").assertIsDisplayed()
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("7 von 7 ausgewählt").assertIsDisplayed()
    }

    @Test
    fun `Reise uebersteht das Drehen des Handys`() {
        addHistory()
        openChrome()
        compose.onNodeWithContentDescription("In die Vergangenheit reisen").performClick()
        compose.waitForIdle()
        scenario!!.recreate()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Chrome: 17 von 22").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Reiseverlauf (2)").assertIsDisplayed()
        compose.onNodeWithContentDescription("Zurück").performClick()
        compose.onNodeWithText("7 von 7 ausgewählt").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "+w891dp-h411dp-land")
    fun `Reise im Querformat`() {
        addHistory()
        start()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Gestern, 20:00 – 20:24"))
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithContentDescription("Bild 2 von 7, 20:04, Chrome").performClick()
        compose.onNodeWithText("Chrome: 18 von 22").assertIsDisplayed()
        save("30_reise_quer")
    }

    @Test
    fun `Reise mit doppelter Schrift`() {
        RuntimeEnvironment.setFontScale(2f)
        addHistory()
        start()
        compose.onNodeWithText("Gestern, 20:00 – 20:24").performClick()
        compose.onNodeWithContentDescription("Bild 2 von 7, 20:04, Chrome").performClick()
        compose.onNodeWithContentDescription("In die Vergangenheit reisen").performClick()
        compose.waitForIdle()
        save("31_reise_schrift")
        compose.onNodeWithText("Reiseverlauf (2)").performClick()
        save("32_verlauf_schrift")
    }

    @Test
    fun `ohne Animationen bleibt der Tunnel aus`() {
        Global.putFloat(app.contentResolver, Global.ANIMATOR_DURATION_SCALE, 0f)
        app.updateSettings(Settings(highContrast = true))
        addHistory()
        openChrome()
        stage().performTouchInput { down(center); repeat(10) { moveBy(Offset(0f, -0.03f * height)) } }
        save("33_reise_ruhig")
        stage().performTouchInput { up() }
        compose.onNodeWithText("Chrome: 17 von 22").assertIsDisplayed()
    }

    @Test
    fun `Bild ohne App hat keine aehnlichen`() {
        val day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
        media.rows += FakeMediaProvider.Row(200, "Screenshot_$day-230000.png", "DCIM/Screenshots/")
        start()
        compose.onNodeWithText("Heute, 23:00").performClick()
        compose.onNodeWithContentDescription("Bild 1 von 1, 23:00").performClick()
        compose.onNodeWithText("Der Dateiname nennt keine App", substring = true).assertIsDisplayed()
        compose.onNodeWithContentDescription("In die Vergangenheit reisen").assertIsNotEnabled()
        save("34_reise_ohne_app")
    }

    // --- Ablauf ohne Oberfläche ---

    private val saved = SavedStateHandle()

    private fun viewModel() = MainViewModel(app.repository, app.settings, saved, app.textRecognition).also {
        it.refresh()
        settle { !it.state.value.loading }
    }

    private fun settle(done: () -> Boolean) {
        repeat(200) {
            shadowOf(android.os.Looper.getMainLooper()).idle()
            if (done()) return
            Thread.sleep(10)
        }
        error("Zeit abgelaufen")
    }

    private fun park(vm: MainViewModel, folder: String, ids: List<Long>) {
        // So legt die App den Auftrag ab, während Androids Rückfrage offen ist.
        val shots = vm.state.value.sessions.flatMap { it.screenshots }.filter { it.id in ids }
        saved["pending_ids"] = shots.map { it.id }.toLongArray()
        saved["pending_targets"] = shots.map { folder }.toTypedArray()
        saved["pending_origins"] = shots.map { it.folder }.toTypedArray()
        saved["pending_undo"] = false
    }

    @Test
    fun `verschiebt nur die gewaehlten Bilder und macht es rueckgaengig`() {
        val vm = viewModel()
        park(vm, "DCIM/Neu/", listOf(11, 12))
        vm.onConsentResult(granted = true)
        settle { vm.state.value.message != null }
        assertEquals(Message.Moved(2, 0, "Neu", canUndo = true), vm.state.value.message)
        assertEquals(setOf(11L, 12L), media.rows.filter { it.path == "DCIM/Neu/" }.map { it.id }.toSet())
        assertEquals("DCIM/Neu/", vm.state.value.recentFolders.first().path)
        // Aus den Sitzungen verschwinden sie, für Zeitreisen bleiben sie erreichbar.
        assertEquals(18, vm.state.value.sessions.sumOf { it.screenshots.size })
        assertEquals(setOf(11L, 12L), vm.state.value.all.filter { it.sorted }.map { it.id }.toSet())
        assertEquals(20, vm.state.value.all.size)
        vm.onMessageShown()
        vm.undo()
        settle { vm.state.value.message != null }
        assertEquals(Message.Undone, vm.state.value.message)
        assertTrue(media.rows.none { it.path == "DCIM/Neu/" })
        assertEquals(20, vm.state.value.sessions.sumOf { it.screenshots.size })
    }

    @Test
    fun `fragt Android vor dem Verschieben und wartet die Antwort ab`() {
        val vm = viewModel()
        vm.move(vm.state.value.sessions.first().screenshots, "Pictures/Urlaub/")
        settle { vm.state.value.consent != null }
        assertTrue(vm.state.value.moving)
        assertEquals(1, media.rows.count { it.path == "Pictures/Urlaub/" })
        vm.onConsentShown()
        vm.onConsentResult(granted = true)
        settle { vm.state.value.message != null }
        assertEquals(4, media.rows.count { it.path == "Pictures/Urlaub/" })
    }

    @Test
    fun `Rueckgaengig fragt nach, wenn die Freigabe abgelaufen ist`() {
        val vm = viewModel()
        park(vm, "DCIM/Neu/", listOf(11))
        vm.onConsentResult(granted = true)
        settle { vm.state.value.message != null }
        media.allowed = false
        vm.undo()
        settle { vm.state.value.consent != null }
        media.allowed = true
        vm.onMessageShown()
        vm.onConsentResult(granted = true)
        settle { vm.state.value.message != null }
        assertEquals(Message.Undone, vm.state.value.message)
        assertTrue(media.rows.none { it.path == "DCIM/Neu/" })
    }

    @Test
    fun `Ablehnen verschiebt nichts`() {
        val vm = viewModel()
        park(vm, "DCIM/Neu/", listOf(11))
        vm.onConsentResult(granted = false)
        assertEquals(Message.Cancelled, vm.state.value.message)
        assertTrue(media.rows.none { it.path == "DCIM/Neu/" })
    }

    @Test
    fun `ein kaputtes Bild haelt die anderen nicht auf`() {
        media.broken += 12
        val vm = viewModel()
        park(vm, "DCIM/Neu/", listOf(11, 12, 13))
        vm.onConsentResult(granted = true)
        settle { vm.state.value.message != null }
        assertEquals(Message.Moved(2, 1, "Neu", canUndo = true), vm.state.value.message)
    }
}
