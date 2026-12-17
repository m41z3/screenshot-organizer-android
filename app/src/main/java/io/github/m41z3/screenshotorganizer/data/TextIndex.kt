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
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Der erkannte Text jedes Screenshots, für die Suche schon vereinfacht (siehe [normalizeForSearch]).
 * Liegt nur in einer Datei im privaten Speicher der App. Neue Einträge werden angehängt, damit
 * nicht bei jedem Bild die ganze Datei neu entsteht.
 */
class TextIndex(private val file: File) {
    private val mutex = Mutex()
    private val _texts = MutableStateFlow<Map<Long, String>>(emptyMap())
    val texts: StateFlow<Map<Long, String>> = _texts.asStateFlow()
    private var languages: String? = null

    /** Lädt die Datei. Wurde sie für eine andere Sprache erstellt, beginnt die Erkennung von vorn. */
    suspend fun open(languages: String) = mutex.withLock {
        if (this.languages == languages) return@withLock
        withContext(Dispatchers.IO) {
            val (stored, texts, complete) = read()
            // Entscheidend ist die Hauptsprache. Kommt nur Englisch dazu oder fällt weg, bleibt der Text gültig.
            val same = stored?.substringBefore('+') == languages.substringBefore('+')
            _texts.value = if (same) texts else emptyMap()
            if (stored != languages || !complete) rewrite(languages, _texts.value)
            this@TextIndex.languages = languages
        }
    }

    /** Hängt neue Texte an. [stillWanted] verhindert, dass nach dem Abschalten noch etwas gespeichert wird. */
    suspend fun add(texts: Map<Long, String>, stillWanted: () -> Boolean) = mutex.withLock {
        if (texts.isEmpty() || languages == null || !stillWanted()) return@withLock
        withContext(Dispatchers.IO) {
            try {
                DataOutputStream(BufferedOutputStream(FileOutputStream(file, true))).use { out ->
                    for ((id, text) in texts) writeEntry(out, id, text)
                }
            } catch (e: IOException) {
                Log.w(TAG, "Index nicht gespeichert", e)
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

    /** Löscht alle erkannten Texte, auch die Datei. */
    suspend fun clear() = mutex.withLock {
        _texts.value = emptyMap()
        languages = null
        withContext(Dispatchers.IO) { file.delete() }
    }

    private data class Content(val languages: String?, val texts: Map<Long, String>, val complete: Boolean)

    private fun read(): Content {
        if (!file.exists()) return Content(null, emptyMap(), true)
        val texts = HashMap<Long, String>()
        return try {
            DataInputStream(BufferedInputStream(file.inputStream())).use { input ->
                if (input.readInt() != MAGIC || input.readInt() != VERSION) return Content(null, emptyMap(), false)
                val languages = input.readUTF()
                while (true) {
                    // Am Dateiende endet die Schleife hier. Bricht sie mitten in einem Eintrag ab,
                    // war er nur halb geschrieben: Er fehlt dann und wird neu erkannt.
                    val id = try {
                        input.readLong()
                    } catch (_: EOFException) {
                        return Content(languages, texts, true)
                    }
                    try {
                        val bytes = ByteArray(input.readInt())
                        input.readFully(bytes)
                        texts[id] = bytes.decodeToString()
                    } catch (_: EOFException) {
                        return Content(languages, texts, false)
                    }
                }
                Content(languages, texts, false)
            }
        } catch (e: IOException) {
            Log.w(TAG, "Index nicht lesbar", e)
            Content(null, emptyMap(), false)
        }
    }

    private fun rewrite(languages: String, texts: Map<Long, String>) {
        val temporary = File(file.path + ".new")
        try {
            DataOutputStream(BufferedOutputStream(FileOutputStream(temporary))).use { out ->
                out.writeInt(MAGIC)
                out.writeInt(VERSION)
                out.writeUTF(languages)
                for ((id, text) in texts) writeEntry(out, id, text)
            }
            if (!temporary.renameTo(file)) throw IOException("Umbenennen fehlgeschlagen")
        } catch (e: IOException) {
            Log.w(TAG, "Index nicht gespeichert", e)
            temporary.delete()
        }
    }

    private fun writeEntry(out: DataOutputStream, id: Long, text: String) {
        val bytes = text.encodeToByteArray()
        out.writeLong(id)
        out.writeInt(bytes.size)
        out.write(bytes)
    }

    private companion object {
        const val TAG = "TextIndex"
        const val MAGIC = 0x534f5458 // „SOTX“

        /** Erhöhen, wenn sich Format oder [normalizeForSearch] ändern. Dann wird alles neu erkannt. */
        const val VERSION = 1
    }
}
