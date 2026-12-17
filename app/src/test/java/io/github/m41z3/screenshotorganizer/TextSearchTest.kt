// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import io.github.m41z3.screenshotorganizer.data.TextIndex
import io.github.m41z3.screenshotorganizer.data.normalizeForSearch
import io.github.m41z3.screenshotorganizer.data.searchScore
import io.github.m41z3.screenshotorganizer.data.searchTerms
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextSearchTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun score(text: String, query: String) = searchScore(normalizeForSearch(text), searchTerms(query))

    @Test
    fun `ignoriert Gross- und Kleinschreibung, Akzente und Leerzeichen`() {
        assertNotNull(score("Größe der Vorschaubilder", "grosse"))
        assertNotNull(score("Café au lait", "CAFE"))
        assertNotNull(score("预 览 图 大 小", "预览图"))
        assertNotNull(score("Bestellung Nr. 4711", "4711 bestellung"))
        assertNull(score("Bestellung Nr. 4711", "4712 rechnung"))
    }

    @Test
    fun `entfernt Steuerzeichen aus rechts-nach-links-Text`() {
        assertNotNull(score("إعدادات \u200eAndroid\u200f", "android"))
        assertNotNull(score("السّمة", "السمة"))
    }

    @Test
    fun `behaelt indische Vokalzeichen`() {
        assertNull(score("काला", "कल"))
        assertNotNull(score("पूर्वावलोकन का आकार", "आकार"))
    }

    @Test
    fun `verzeiht einzelne Lesefehler in langen Woertern`() {
        assertNotNull(score("Einstellunqen", "Einstellungen"))
        assertNotNull(score("Bedienungshi1fen", "bedienungshilfen"))
        assertNull(score("Haus", "Maus"))
        assertTrue(score("Einstellungen", "einstellungen")!! > score("Einstellunqen", "einstellungen")!!)
    }

    @Test
    fun `Index ueberlebt einen Neustart und vergisst beim Abschalten alles`() = runTest {
        val file = folder.root.resolve("index.bin")
        TextIndex(file).apply {
            open("deu+eng")
            add(mapOf(1L to "hallo", 2L to "welt")) { true }
            add(mapOf(3L to "nicht gewollt")) { false }
        }
        val reopened = TextIndex(file).apply { open("deu+eng") }
        assertEquals(mapOf(1L to "hallo", 2L to "welt"), reopened.texts.value)
        reopened.retain(setOf(2L))
        assertEquals(mapOf(2L to "welt"), TextIndex(file).apply { open("deu+eng") }.texts.value)
        // Nur Englisch weggefallen: Der Text bleibt.
        assertEquals(mapOf(2L to "welt"), TextIndex(file).apply { open("deu") }.texts.value)
        // Andere Sprache: alles wird neu erkannt.
        assertEquals(emptyMap<Long, String>(), TextIndex(file).apply { open("rus+eng") }.texts.value)
        reopened.clear()
        assertTrue(!file.exists())
    }

    @Test
    fun `halb geschriebener Eintrag faellt weg`() = runTest {
        val file = folder.root.resolve("index.bin")
        TextIndex(file).apply {
            open("eng")
            add(mapOf(1L to "eins", 2L to "zwei")) { true }
        }
        file.writeBytes(file.readBytes().copyOf(file.length().toInt() - 2))
        assertEquals(mapOf(1L to "eins"), TextIndex(file).apply { open("eng") }.texts.value)
        assertEquals(mapOf(1L to "eins"), TextIndex(file).apply { open("eng") }.texts.value)
    }
}
