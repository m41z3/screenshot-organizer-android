// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import io.github.m41z3.screenshotorganizer.data.IndexKey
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
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextSearchTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val key = TestKey()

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
        TextIndex(file, key).apply {
            open("deu+eng")
            add(mapOf(1L to "hallo", 2L to "welt")) { true }
            add(mapOf(3L to "nicht gewollt")) { false }
        }
        val reopened = TextIndex(file, key).apply { open("deu+eng") }
        assertEquals(mapOf(1L to "hallo", 2L to "welt"), reopened.texts.value)
        reopened.retain(setOf(2L))
        assertEquals(mapOf(2L to "welt"), TextIndex(file, key).apply { open("deu+eng") }.texts.value)
        // Nur Englisch weggefallen: Der Text bleibt.
        assertEquals(mapOf(2L to "welt"), TextIndex(file, key).apply { open("deu") }.texts.value)
        // Andere Sprache: alles wird neu erkannt.
        assertEquals(emptyMap<Long, String>(), TextIndex(file, key).apply { open("rus+eng") }.texts.value)
        reopened.clear()
        assertTrue(!file.exists())
        assertTrue(key.deleted)
    }

    @Test
    fun `halb geschriebener Block faellt weg`() = runTest {
        val file = folder.root.resolve("index.bin")
        TextIndex(file, key).apply {
            open("eng")
            add(mapOf(1L to "eins")) { true }
            add(mapOf(2L to "zwei")) { true }
        }
        file.writeBytes(file.readBytes().copyOf(file.length().toInt() - 2))
        assertEquals(mapOf(1L to "eins"), TextIndex(file, key).apply { open("eng") }.texts.value)
        assertEquals(mapOf(1L to "eins"), TextIndex(file, key).apply { open("eng") }.texts.value)
    }

    @Test
    fun `Text liegt nur verschluesselt in der Datei`() = runTest {
        val file = folder.root.resolve("index.bin")
        TextIndex(file, key).apply {
            open("deu")
            add(mapOf(1L to "geheimespasswort")) { true }
        }
        assertTrue(!file.readBytes().decodeToString(throwOnInvalidSequence = false).contains("geheim"))
        // Mit einem anderen Schlüssel ist nichts lesbar.
        assertEquals(emptyMap<Long, String>(), TextIndex(file, TestKey()).apply { open("deu") }.texts.value)
    }

    @Test
    fun `uebernimmt den unverschluesselten Index der ersten Testversion`() = runTest {
        val file = folder.root.resolve("index.bin")
        java.io.DataOutputStream(file.outputStream()).use {
            it.writeInt(0x534f5458)
            it.writeInt(1)
            it.writeUTF("deu+eng")
            it.writeLong(7L)
            val bytes = "fahrkarte".encodeToByteArray()
            it.writeInt(bytes.size)
            it.write(bytes)
        }
        assertEquals(mapOf(7L to "fahrkarte"), TextIndex(file, key).apply { open("deu") }.texts.value)
        assertTrue(!file.readBytes().decodeToString(throwOnInvalidSequence = false).contains("fahrkarte"))
        assertEquals(mapOf(7L to "fahrkarte"), TextIndex(file, key).apply { open("deu") }.texts.value)
    }
}

/** Gewöhnlicher AES-Schlüssel, weil Robolectric keinen Android-Keystore hat. */
class TestKey : IndexKey {
    private var key: SecretKey? = null
    var deleted = false

    override fun get(): SecretKey = key ?: KeyGenerator.getInstance("AES").apply { init(256) }.generateKey().also { key = it }

    override fun delete() {
        key = null
        deleted = true
    }
}
