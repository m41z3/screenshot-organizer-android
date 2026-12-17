// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Schlüssel für den [TextIndex]. Ihn zu löschen macht alte Daten unlesbar, auch Reste im Speicher. */
interface IndexKey {
    fun get(): SecretKey
    fun delete()
}

/**
 * Der erkannte Text jedes Screenshots, für die Suche schon vereinfacht (siehe [normalizeForSearch]).
 *
 * Er liegt in einer Datei im privaten Speicher der App, ist von Sicherungen ausgenommen und mit
 * AES-256-GCM verschlüsselt. Der Schlüssel steckt im Android-Keystore und verlässt ihn nie. Neue
 * Einträge werden blockweise angehängt, damit nicht bei jedem Bild die ganze Datei neu entsteht.
 */
class TextIndex(private val file: File, private val key: IndexKey) {
    private val mutex = Mutex()
    private val _texts = MutableStateFlow<Map<Long, String>>(emptyMap())
    val texts: StateFlow<Map<Long, String>> = _texts.asStateFlow()
    private var languages: String? = null

    /** Lädt die Datei. Wurde sie für eine andere Sprache erstellt, beginnt die Erkennung von vorn. */
    suspend fun open(languages: String) = mutex.withLock {
        if (this.languages == languages) return@withLock
        withContext(Dispatchers.IO) {
            val (stored, texts, clean) = read()
            // Entscheidend ist die Hauptsprache. Kommt nur Englisch dazu oder fällt weg, bleibt der Text gültig.
            val same = stored?.substringBefore('+') == languages.substringBefore('+')
            _texts.value = if (same) texts else emptyMap()
            if (stored != languages || !clean) rewrite(languages, _texts.value)
            this@TextIndex.languages = languages
        }
    }

    /** Hängt neue Texte an. [stillWanted] verhindert, dass nach dem Abschalten noch etwas gespeichert wird. */
    suspend fun add(texts: Map<Long, String>, stillWanted: () -> Boolean) = mutex.withLock {
        if (texts.isEmpty() || languages == null || !stillWanted()) return@withLock
        withContext(Dispatchers.IO) {
            try {
                DataOutputStream(BufferedOutputStream(FileOutputStream(file, true))).use { writeBlock(it, texts) }
            } catch (e: IOException) {
                Log.w(TAG, "Index nicht gespeichert", e)
            } catch (e: GeneralSecurityException) {
                Log.w(TAG, "Index nicht verschlüsselt", e)
            }
        }
        _texts.value += texts
    }

    /** Vergisst Bilder, die es nicht mehr gibt. */
    suspend fun retain(ids: Set<Long>) = mutex.withLock {
        val kept = _texts.value.filterKeys { it in ids }
        if (kept.size == _texts.value.size) return@withLock
        _texts.value = kept
        languages?.let { withContext(Dispatchers.IO) { rewrite(it, kept) } }
    }

    /** Löscht alle erkannten Texte, die Datei und den Schlüssel. */
    suspend fun clear() = mutex.withLock {
        _texts.value = emptyMap()
        languages = null
        withContext(Dispatchers.IO) {
            file.delete()
            try {
                key.delete()
            } catch (e: GeneralSecurityException) {
                Log.w(TAG, "Schlüssel nicht gelöscht", e)
            }
        }
    }

    /** [clean] ist falsch, wenn etwas fehlte, unlesbar oder unverschlüsselt war. Dann entsteht die Datei neu. */
    private data class Content(val languages: String?, val texts: Map<Long, String>, val clean: Boolean)

    private fun read(): Content {
        if (!file.exists()) return Content(null, emptyMap(), true)
        return try {
            DataInputStream(BufferedInputStream(file.inputStream())).use { input ->
                if (input.readInt() != MAGIC) return Content(null, emptyMap(), false)
                when (input.readInt()) {
                    VERSION -> readEncrypted(input, input.readUTF())
                    PLAIN_VERSION -> readPlain(input, input.readUTF())
                    else -> Content(null, emptyMap(), false)
                }
            }
        } catch (e: IOException) {
            Log.w(TAG, "Index nicht lesbar", e)
            Content(null, emptyMap(), false)
        }
    }

    private fun readEncrypted(input: DataInputStream, languages: String): Content {
        val texts = HashMap<Long, String>()
        while (true) {
            // Am Dateiende endet die Schleife hier. Bricht sie mitten in einem Block ab, war er nur halb
            // geschrieben: Seine Bilder fehlen dann und werden neu erkannt.
            val size = try {
                input.readInt()
            } catch (_: EOFException) {
                return Content(languages, texts, true)
            }
            try {
                if (size !in IV_SIZE..MAX_BLOCK) throw GeneralSecurityException("Ungültige Blockgröße")
                val block = ByteArray(size)
                input.readFully(block)
                texts += decrypt(block)
            } catch (_: EOFException) {
                return Content(languages, texts, false)
            } catch (e: GeneralSecurityException) {
                Log.w(TAG, "Block nicht entschlüsselbar", e)
                return Content(languages, texts, false)
            }
        }
    }

    /** Unverschlüsseltes Format der ersten Testversion. Wird übernommen und gleich verschlüsselt neu geschrieben. */
    private fun readPlain(input: DataInputStream, languages: String): Content {
        val texts = HashMap<Long, String>()
        try {
            while (true) {
                val id = input.readLong()
                val bytes = ByteArray(input.readInt())
                input.readFully(bytes)
                texts[id] = bytes.decodeToString()
            }
        } catch (_: EOFException) {
            // Ende der Datei oder halber Eintrag, der dann neu erkannt wird.
        }
        return Content(languages, texts, false)
    }

    private fun rewrite(languages: String, texts: Map<Long, String>) {
        val temporary = File(file.path + ".new")
        try {
            DataOutputStream(BufferedOutputStream(FileOutputStream(temporary))).use { out ->
                out.writeInt(MAGIC)
                out.writeInt(VERSION)
                out.writeUTF(languages)
                for (chunk in texts.entries.chunked(REWRITE_BLOCK)) writeBlock(out, chunk.associate { it.toPair() })
            }
            if (!temporary.renameTo(file)) throw IOException("Umbenennen fehlgeschlagen")
        } catch (e: IOException) {
            Log.w(TAG, "Index nicht gespeichert", e)
            temporary.delete()
        } catch (e: GeneralSecurityException) {
            Log.w(TAG, "Index nicht verschlüsselt", e)
            temporary.delete()
        }
    }

    private fun writeBlock(out: DataOutputStream, texts: Map<Long, String>) {
        val plain = ByteArrayOutputStream()
        DataOutputStream(plain).use { data ->
            for ((id, text) in texts) {
                val bytes = text.encodeToByteArray()
                data.writeLong(id)
                data.writeInt(bytes.size)
                data.write(bytes)
            }
        }
        // Der Keystore wählt für jeden Block einen neuen Zufallswert (IV), der vorn im Block steht.
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key.get())
        val encrypted = cipher.iv + cipher.doFinal(plain.toByteArray())
        out.writeInt(encrypted.size)
        out.write(encrypted)
    }

    private fun decrypt(block: ByteArray): Map<Long, String> {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key.get(), GCMParameterSpec(TAG_BITS, block, 0, IV_SIZE))
        val plain = cipher.doFinal(block, IV_SIZE, block.size - IV_SIZE)
        val texts = HashMap<Long, String>()
        DataInputStream(ByteArrayInputStream(plain)).use { data ->
            while (data.available() > 0) {
                val id = data.readLong()
                val bytes = ByteArray(data.readInt())
                data.readFully(bytes)
                texts[id] = bytes.decodeToString()
            }
        }
        return texts
    }

    private companion object {
        const val TAG = "TextIndex"
        const val MAGIC = 0x534f5458 // „SOTX“

        /** Erhöhen, wenn sich Format oder [normalizeForSearch] ändern. Dann wird alles neu erkannt. */
        const val VERSION = 2
        const val PLAIN_VERSION = 1

        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_BITS = 128
        const val REWRITE_BLOCK = 256
        const val MAX_BLOCK = 64 * 1024 * 1024
    }
}
