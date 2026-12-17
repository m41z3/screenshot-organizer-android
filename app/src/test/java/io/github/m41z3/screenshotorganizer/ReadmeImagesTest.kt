// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.Manifest
import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import io.github.m41z3.screenshotorganizer.data.SESSION_GAPS
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.ThemeColor
import io.github.m41z3.screenshotorganizer.data.normalizeForSearch
import io.github.m41z3.screenshotorganizer.ocr.TextEngine
import io.github.m41z3.screenshotorganizer.ocr.TextReader
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Erzeugt die App-Ansichten für die README nach build/readme, ein Ordner je Sprache. Ohne Angabe entsteht
 * nur Englisch, README_LANGUAGES=en,de,… weitere.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "en-rUS-w411dp-h860dp-420dpi")
class ReadmeImagesTest(private val language: String) {
    @get:Rule
    val compose = createEmptyComposeRule()
    private val app = ApplicationProvider.getApplicationContext<OrganizerApp>()

    // Eigener Nummernkreis, weil sich alle Tests den Zwischenspeicher der Vorschaubilder teilen.
    private var id = 1000L

    companion object {
        private const val FRAMES = 9

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun languages() = System.getenv("README_LANGUAGES").orEmpty().ifBlank { "en" }.split(",")

        /** Wohnung, Rezepte, Reise, Arbeit, Anleitungen. */
        private val FOLDERS = mapOf(
            "en" to listOf("Apartment", "Recipes", "Trip to Norway", "Work", "Tutorials"),
            "de" to listOf("Wohnung", "Rezepte", "Norwegenreise", "Arbeit", "Anleitungen"),
            "fr" to listOf("Appartement", "Recettes", "Voyage en Norvège", "Travail", "Tutoriels"),
            "ru" to listOf("Квартира", "Рецепты", "Поездка в Норвегию", "Работа", "Инструкции"),
            "zh" to listOf("租房", "菜谱", "挪威之旅", "工作", "教程"),
            "es" to listOf("Piso", "Recetas", "Viaje a Noruega", "Trabajo", "Tutoriales"),
            "pt" to listOf("Apartamento", "Receitas", "Viagem à Noruega", "Trabalho", "Tutoriais"),
            "id" to listOf("Apartemen", "Resep", "Perjalanan ke Norwegia", "Pekerjaan", "Tutorial"),
            "hi" to listOf("घर", "रेसिपी", "नॉर्वे यात्रा", "काम", "ट्यूटोरियल"),
            "bn" to listOf("বাসা", "রেসিপি", "নরওয়ে ভ্রমণ", "কাজ", "টিউটোরিয়াল"),
            "ar" to listOf("الشقة", "وصفات", "رحلة إلى النرويج", "العمل", "دروس"),
            "ur" to listOf("اپارٹمنٹ", "ترکیبیں", "ناروے کا سفر", "کام", "ٹیوٹوریلز"),
        )

        /** Das gesuchte Wort und das Sprachmodell, mit dem die Texterkennung es gelesen hätte. */
        private val SEARCH = mapOf(
            "en" to ("Oslo" to "eng"), "de" to ("Oslo" to "deu"), "fr" to ("Oslo" to "fra"), "es" to ("Oslo" to "spa"),
            "pt" to ("Oslo" to "por"), "id" to ("Oslo" to "ind"), "ru" to ("Осло" to "rus+eng"),
            "zh" to ("奥斯陆" to "chi_sim+eng"), "hi" to ("ओस्लो" to "hin+eng"), "bn" to ("অসলো" to "ben+eng"),
            "ar" to ("أوسلو" to "ara+eng"), "ur" to ("اوسلو" to "urd+eng"),
        )
    }

    private val folders = FOLDERS.getValue(language)

    @Before
    fun setLanguage() {
        val qualifiers = when (language) {
            "en" -> "en-rUS"
            "zh" -> "zh-rCN"
            "pt" -> "pt-rBR"
            "id" -> "in-rID"
            "hi" -> "hi-rIN"
            "bn" -> "bn-rBD"
            "ar" -> "ar-rEG-ldrtl"
            "ur" -> "ur-rPK-ldrtl"
            else -> "$language-r${language.uppercase()}"
        }
        RuntimeEnvironment.setQualifiers("+$qualifiers")
    }

    private fun text(id: Int, vararg values: Any) = app.getString(id, *values)

    private fun waitForList() = compose.waitUntil(10_000) {
        compose.onAllNodesWithText(text(R.string.move)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun FakeMediaProvider.shots(daysAgo: Long, first: String, vararg shots: Pair<Int, String>) {
        var time = LocalDateTime.of(LocalDate.now().minusDays(daysAgo), LocalTime.parse(first))
        for ((minutes, name) in shots) {
            time = time.plusMinutes(minutes.toLong())
            val stamp = time.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
            rows += FakeMediaProvider.Row(id++, "Screenshot_${stamp}_$name.jpg", "DCIM/Screenshots/")
        }
    }

    private fun save(name: String, node: SemanticsNodeInteraction = compose.onRoot()) {
        settle()
        capture(name, node)
    }

    /** Wartet, bis Vorschaubilder geladen und Animationen zu Ende sind. */
    private fun settle() = repeat(3) {
        Thread.sleep(250)
        compose.waitForIdle()
    }

    private fun capture(name: String, node: SemanticsNodeInteraction = compose.onRoot()) {
        val bitmap = node.captureToImage().asAndroidBitmap()
        val dir = File("build/readme/$language").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `Ansichten erzeugen`() {
        val media = Robolectric.buildContentProvider(FakeMediaProvider::class.java).create("media").get()
        with(media) {
            shots(6, "15:20", 0 to "Chat", 3 to "Chat", 2 to "Notes")
            shots(3, "21:05", 0 to "Video", 4 to "Video", 3 to "Chrome", 5 to "Notes", 2 to "Video")
            shots(1, "18:12", 0 to "Shop", 2 to "Shop", 3 to "Chrome", 4 to "Shop", 13 to "Shop", 3 to "Chrome")
            shots(0, "09:02", 0 to "Maps", 3 to "Chrome", 4 to "Maps", 2 to "Chrome", 18 to "Chrome", 3 to "Maps", 4 to "Notes")
            val (flat, food, trip, work, howTo) = folders
            for ((path, name, count) in listOf(
                Triple("DCIM/$flat/", "Shop", 21), Triple("DCIM/$food/", "Chrome", 19), Triple("DCIM/$trip/", "Maps", 26),
                Triple("Pictures/$work/", "Notes", 20), Triple("Pictures/$howTo/", "Video", 25),
            )) repeat(count) { rows += FakeMediaProvider.Row(id++, "$name$id.jpg", path) }
        }
        shadowOf(app as Application).grantPermissions(
            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.ACCESS_MEDIA_LOCATION,
        )
        app.repository.rememberFolder("DCIM/${folders[0]}/")
        app.repository.rememberFolder("DCIM/${folders[2]}/")
        app.updateSettings(Settings(themeColor = ThemeColor.Green))
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForList()
            save("sessions")
            for (gap in listOf(2, 5, 10, 15, 20, 30)) {
                compose.onNodeWithContentDescription(text(R.string.session_gap))
                    .performSemanticsAction(SemanticsActions.SetProgress) { set -> set(SESSION_GAPS.indexOf(gap).toFloat()) }
                save("slider_" + "$gap".padStart(2, '0'))
            }
            compose.onNodeWithText(text(R.string.today), substring = true).performClick()
            compose.onNodeWithContentDescription(text(R.string.select_image, 7)).performClick()
            save("selection")
            compose.onNodeWithText(app.resources.getQuantityString(R.plurals.move_count, 6, 6)).performClick()
            compose.onNodeWithText(text(R.string.folder_title)).assertExists()
            save("folders", compose.onNode(isDialog()))
        }
    }

    /** Anderthalb Jahre Screenshots aus zwei Apps, einige davon schon einsortiert. */
    private fun prepareJourney() {
        id = 3000
        val media = Robolectric.buildContentProvider(FakeMediaProvider::class.java).create("media").get()
        with(media) {
            for (ago in listOf<Long>(410, 395, 310, 305, 301, 240, 190, 183, 150, 96, 92, 90, 61, 33, 12)) {
                shots(ago, "17:20", 0 to "Shop", 4 to "Shop")
            }
            for (ago in listOf<Long>(350, 200, 120, 119, 40, 39)) shots(ago, "20:15", 0 to "Chrome")
            rows.filter { it.id in 3012L..3017L }.forEach { it.path = "DCIM/${folders[0]}/" }
            shots(1, "18:12", 0 to "Shop", 2 to "Shop", 3 to "Chrome", 4 to "Shop")
        }
        shadowOf(app as Application).grantPermissions(
            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.ACCESS_MEDIA_LOCATION,
        )
        app.settings.travelHintSeen = true
        app.updateSettings(Settings(themeColor = ThemeColor.Green))
    }

    /** Bild für die Animation: wie lange es steht und wo danach ein Finger tippt. */
    private fun step(hold: Int, tap: Offset? = null, node: SemanticsNodeInteraction = compose.onRoot(), name: String = "trail") {
        val number = "$steps".padStart(2, '0')
        capture("${name}_$number", node)
        File("build/readme/$language/$name.txt").apply { if (steps == 0) delete() }
            .appendText("$hold ${tap?.x?.toInt() ?: -1} ${tap?.y?.toInt() ?: -1}\n")
        steps++
    }

    private var steps = 0

    private val SemanticsNodeInteraction.center get() = fetchSemanticsNode().boundsInRoot.center

    /** Eine Reise kreuz und quer durch die Zeit, danach Auswahl und Verschieben im Reiseverlauf. */
    @Test
    fun `Reiseverlauf erzeugen`() {
        prepareJourney()
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForList()
            fun image(i: Int, of: Int) = hasContentDescription(text(R.string.image_description, i, of, "X").substringBefore("X"), substring = true)
            compose.onNodeWithText(text(R.string.yesterday), substring = true).performClick()
            compose.onNode(image(3, 4)).performClick()
            val stage = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            fun chart(count: Int) = compose.onNodeWithContentDescription(
                app.resources.getQuantityString(R.plurals.image_count, count, count), substring = true,
            )
            fun jump(count: Int, share: Float) {
                val bounds = chart(count).fetchSemanticsNode().boundsInRoot
                settle()
                step(550, Offset(bounds.left + bounds.width * share, bounds.center.y))
                chart(count).performTouchInput { click(Offset(width * share, height / 2f)) }
                compose.waitForIdle()
            }
            jump(7, 0.2f)
            jump(7, 0.65f)
            settle()
            val home = compose.onNodeWithText(text(R.string.travel_home))
            step(550, home.center)
            home.performClick()
            compose.waitForIdle()
            settle()
            step(400)
            // Ein Bild zurück in der Sitzung liegt ein Screenshot aus der anderen App.
            val previous = if (language in setOf("ar", "ur")) -0.6f else 0.6f
            stage.performTouchInput { swipe(center, center + Offset(previous * width, 0f), 150) }
            jump(33, 0.75f)
            jump(33, 0.28f)
            jump(33, 0.9f)
            settle()
            val open = compose.onNodeWithText(text(R.string.trail), substring = true)
            step(500, open.center)
            open.performClick()
            val list = compose.onNode(hasScrollToIndexAction())
            // Einmal durchblättern, damit alle Vorschaubilder geladen sind.
            repeat(7) { list.performScrollToIndex(it + 1); settle() }
            list.performScrollToIndex(0)
            settle()
            step(1300)
            list.performTouchInput { down(bottomCenter - Offset(0f, 150f)) }
            repeat(8) {
                list.performTouchInput { moveBy(Offset(0f, -height * 0.045f)) }
                step(70)
            }
            list.performTouchInput { cancel() }
            settle()
            step(900)
            list.performScrollToIndex(0)
            settle()
            val second = compose.onNodeWithContentDescription(text(R.string.select_image, 2))
            step(450, second.center)
            second.performClick()
            settle()
            val shop = compose.onNode(hasText("Shop") and isSelectable())
            step(800, shop.center)
            shop.performClick()
            settle()
            val add = compose.onNodeWithText(text(R.string.trail_add, "Shop", 29))
            step(800, add.center)
            add.performClick()
            repeat(4) { settle() }
            val thumb = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)).onFirst()
            step(900, thumb.center)
            for (bar in 2..8 step 2) {
                thumb.performSemanticsAction(SemanticsActions.SetProgress) { set -> set(bar.toFloat()) }
                settle()
                step(if (bar == 8) 800 else 160)
            }
            step(300, compose.onRoot().fetchSemanticsNode().boundsInRoot.let { Offset(it.center.x, it.bottom - 110f) })
            compose.onRoot().performTouchInput { click(Offset(width / 2f, height - 110f)) }
            compose.onNodeWithText(text(R.string.folder_title)).assertExists()
            settle()
            capture("trail_sheet", compose.onNode(isDialog()))
        }
    }

    /** Einzelbilder einer Reise in die Vergangenheit. */
    @Test
    fun `Zeitreise erzeugen`() {
        // Die Animation ist groß und fast textfrei, deshalb teilen sich alle Sprachen die englische.
        if (language != "en") return
        prepareJourney()
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForList()
            compose.onNodeWithText(text(R.string.yesterday), substring = true).performClick()
            compose.onNodeWithContentDescription(text(R.string.image_description, 1, 4, "Shop").substringBefore("Shop"), substring = true).performClick()
            val stage = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            save("travel")
            var frame = 0
            repeat(4) {
                save("travel_" + "${frame++}".padStart(2, '0'))
                stage.performTouchInput { down(bottomCenter - Offset(0f, 80f)) }
                repeat(FRAMES) { i ->
                    val steps = 0.6f / FRAMES * (if (i in 2..FRAMES - 3) 1.15f else 0.75f)
                    stage.performTouchInput { moveBy(Offset(0f, -height * steps)) }
                    capture("travel_" + "${frame++}".padStart(2, '0'))
                }
                stage.performTouchInput { up() }
                compose.waitForIdle()
            }
            save("travel_" + "$frame".padStart(2, '0'))
        }
    }

    @Test
    @Config(qualifiers = "+night")
    fun `dunkle Einstellungen erzeugen`() {
        Robolectric.buildContentProvider(FakeMediaProvider::class.java).create("media").get()
            .shots(0, "09:02", 0 to "Maps")
        shadowOf(app as Application).grantPermissions(Manifest.permission.READ_MEDIA_IMAGES)
        app.updateSettings(Settings(themeColor = ThemeColor.Green))
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForList()
            compose.onNodeWithContentDescription(text(R.string.settings)).performClick()
            save("settings")
        }
    }

    /** Ungeordnete Screenshots mehrerer Wochen, in denen die Suche ein Wort findet, auch in schon einsortierten. */
    @Test
    fun `Suche erzeugen`() {
        // Je Sprache eigene Nummern, weil die Vorschaubilder ein anderes Wort zeigen.
        val base = 5000L + 100 * SEARCH.keys.indexOf(language)
        id = base
        val (word, models) = SEARCH.getValue(language)
        val media = Robolectric.buildContentProvider(FakeMediaProvider::class.java).create("media").get()
        with(media) {
            shots(0, "09:02", 0 to "Maps", 3 to "Chrome", 4 to "Maps", 2 to "Notes")
            shots(1, "18:12", 0 to "Shop", 2 to "Shop", 3 to "Chrome", 4 to "Shop")
            shots(2, "12:40", 0 to "Chat", 2 to "Chat", 5 to "Video")
            shots(4, "21:05", 0 to "Video", 4 to "Chrome", 3 to "Chrome", 5 to "Notes")
            shots(6, "15:20", 0 to "Chat", 3 to "Shop", 2 to "Notes")
            shots(9, "08:30", 0 to "Chrome", 6 to "Maps", 4 to "Chrome")
            shots(13, "19:45", 0 to "Shop", 2 to "Video", 3 to "Chat")
            shots(23, "10:10", 0 to "Chrome", 3 to "Maps")
            shots(38, "17:00", 0 to "Notes", 4 to "Chrome")
            shots(52, "11:20", 0 to "Maps", 2 to "Chrome", 3 to "Maps", 4 to "Chrome")
            rows.filter { it.id - base in 28L..31L }.forEach { it.path = "DCIM/${folders[2]}/" }
        }
        // Heute Karte, gestern Hotel, dann Chat, Video, Notizen und ältere, schon einsortierte Bilder.
        val found = listOf(0, 6, 8, 14, 15, 19, 24, 29, 31).map { base + it }
        found.forEach { MockScreens.words[it] = word }
        app.textRecognition.key = TestKey()
        app.textRecognition.engine = object : TextEngine {
            override val available = true
            override fun open(languages: List<String>): TextReader? = null
        }
        runBlocking {
            app.textRecognition.index.open(models)
            app.textRecognition.index.add(media.rows.associate { it.id to normalizeForSearch(if (it.id in found) word else "") }) { true }
        }
        shadowOf(app as Application).grantPermissions(
            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.ACCESS_MEDIA_LOCATION,
        )
        app.settings.travelHintSeen = true
        app.updateSettings(Settings(themeColor = ThemeColor.Green))
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForList()
            settle()
            val search = compose.onNodeWithContentDescription(text(R.string.search))
            step(1400, search.center, name = "search")
            search.performClick()
            settle()
            step(500, name = "search")
            val field = compose.onNode(hasSetTextAction())
            val typed = StringBuilder()
            for (char in word) {
                typed.append(char)
                field.performTextInput("$char")
                val count = app.resources.getQuantityString(R.plurals.search_results, found.size, found.size)
                compose.waitUntil(5_000) { compose.onAllNodesWithText(count).fetchSemanticsNodes().isNotEmpty() }
                settle()
                step(if (typed.length == word.length) 2400 else 220, name = "search")
            }
            val shown = compose.onAllNodes(SemanticsMatcher("öffnet ein Bild") {
                it.config.getOrElseNullable(SemanticsActions.OnClick) { null }?.label == text(R.string.open_image)
            }).onFirst()
            step(400, shown.center, name = "search")
            shown.performClick()
            repeat(3) { settle() }
            step(2200, name = "search")
        }
        MockScreens.words.clear()
    }
}
