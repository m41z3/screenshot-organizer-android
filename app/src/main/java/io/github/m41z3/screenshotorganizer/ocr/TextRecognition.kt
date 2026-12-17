// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ocr

import android.app.ActivityManager
import android.content.Context
import android.content.res.Resources
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.m41z3.screenshotorganizer.OrganizerApp
import io.github.m41z3.screenshotorganizer.data.IndexKey
import io.github.m41z3.screenshotorganizer.data.KeystoreKey
import io.github.m41z3.screenshotorganizer.data.MediaRepository
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.SettingsRepository
import io.github.m41z3.screenshotorganizer.data.TextIndex
import io.github.m41z3.screenshotorganizer.data.normalizeForSearch
import io.github.m41z3.screenshotorganizer.data.searchScore
import io.github.m41z3.screenshotorganizer.data.searchTerms
import io.github.m41z3.screenshotorganizer.data.MediaRepository.Companion.imageUri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Texterkennung für die Suche. Sie läuft im Hintergrund über WorkManager, nur solange sie in den
 * Einstellungen eingeschaltet ist, und merkt sich die Texte in einem [TextIndex]. Beim Ausschalten
 * wird alles Erkannte gelöscht.
 */
class TextRecognition(
    private val context: Context,
    private val repository: MediaRepository,
    private val settings: SettingsRepository,
) {
    /** Austauschbar für Tests, in denen es die C++-Bibliothek nicht gibt. */
    var engine: TextEngine = TesseractEngine(context)

    /** Austauschbar für Tests, in denen es den Android-Keystore nicht gibt. */
    var key: IndexKey = KeystoreKey("text-index")

    val index = TextIndex(File(context.noBackupFilesDir, "text-index.bin"), object : IndexKey {
        override fun get() = key.get()
        override fun delete() = key.delete()
    })

    val supported: Boolean get() = engine.available

    private val enabled: Boolean get() = supported && settings.settings.value.textRecognition

    /** Startet die Erkennung für neue Screenshots, falls sie nicht schon läuft. */
    fun schedule() {
        if (!enabled) return
        val request = OneTimeWorkRequestBuilder<Worker>()
            .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    /** Hält die Erkennung an und löscht alles, was sie gelesen hat. */
    suspend fun disable() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        index.clear()
    }

    /** Liest den Text aller Screenshots, die neuesten zuerst. Endet, wenn alle gelesen sind. */
    suspend fun run(onProgress: suspend (read: Int, total: Int) -> Unit = { _, _ -> }) = coroutineScope {
        if (!enabled) return@coroutineScope
        val languages = models()
        index.open(languages.joinToString("+"))
        val readers = List(parallelism()) { engine.open(languages) }.filterNotNull()
        if (readers.isEmpty()) return@coroutineScope
        try {
            while (true) {
                val library = repository.load()
                val all = (library.screenshots + library.sorted)
                index.retain(all.map { it.id }.toSet())
                val pending = all.filter { it.id !in index.texts.value }.sortedByDescending { it.takenAt }
                if (pending.isEmpty()) break
                val total = all.size
                var read = total - pending.size
                onProgress(read, total)
                for (batch in pending.chunked(readers.size * BATCH)) {
                    ensureActive()
                    val texts = batch.chunked(BATCH).zip(readers).map { (shots, reader) ->
                        async(Dispatchers.Default) { shots.associate { it.id to read(reader, it) } }
                    }.awaitAll().fold(emptyMap<Long, String>()) { all, part -> all + part }
                    index.add(texts) { enabled }
                    if (!enabled) return@coroutineScope
                    read += batch.size
                    onProgress(read, total)
                }
            }
        } finally {
            withContext(Dispatchers.Default) { readers.forEach { it.close() } }
        }
    }

    private fun read(reader: TextReader, shot: Screenshot): String =
        reader.read(imageUri(shot.id))?.let(::normalizeForSearch).orEmpty()

    /** Treffer, die besten und dann die neuesten zuerst. */
    fun search(query: String, all: List<Screenshot>): List<Screenshot> {
        val terms = searchTerms(query)
        if (terms.isEmpty()) return emptyList()
        val texts = index.texts.value
        return all.mapNotNull { shot -> texts[shot.id]?.let { searchScore(it, terms) }?.let { shot to it } }
            .sortedWith(compareByDescending<Pair<Screenshot, Int>> { it.second }.thenByDescending { it.first.takenAt })
            .map { it.first }
    }

    /**
     * Sprache der App oder des Handys. Bei anderen Schriften kommt Englisch dazu, das in Screenshots fast
     * überall vorkommt. Modelle für lateinische Schrift lesen englische Wörter auch allein, ein zweites
     * Modell würde nur bremsen.
     */
    private fun models(): List<String> {
        val locale = AppCompatDelegate.getApplicationLocales()[0]
            ?: Resources.getSystem().configuration.locales[0]
            ?: Locale.ENGLISH
        val primary = MODELS[locale.language] ?: ENGLISH
        return if (primary in LATIN) listOf(primary) else listOf(primary, ENGLISH)
    }

    /** Ein Leser je zwei Prozessorkerne, höchstens vier. Jeder braucht etwa 100 MB Speicher. */
    private fun parallelism(): Int {
        val memory = context.getSystemService(ActivityManager::class.java)
        if (memory == null || memory.isLowRamDevice || memory.memoryClass < 192) return 1
        return (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 4)
    }

    /**
     * Läuft als Vordergrunddienst mit Fortschritt in der Benachrichtigung. So darf Android die Erkennung
     * nicht ständig unterbrechen, und man sieht jederzeit, dass sie läuft.
     */
    class Worker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
        private val progress = ProgressNotification(context, id)

        override suspend fun doWork(): Result {
            val recognition = (applicationContext as OrganizerApp).textRecognition
            return try {
                var shown = false
                recognition.run { read, total ->
                    if (!shown) {
                        shown = true
                        showForeground(read, total)
                    } else {
                        progress.update(read, total)
                    }
                }
                Result.success()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Texterkennung abgebrochen", e)
                Result.retry()
            }
        }

        override suspend fun getForegroundInfo(): ForegroundInfo = progress.foregroundInfo(0, 0)

        private suspend fun showForeground(read: Int, total: Int) {
            try {
                setForeground(progress.foregroundInfo(read, total))
            } catch (e: IllegalStateException) {
                // Android erlaubt den Start aus dem Hintergrund manchmal nicht. Dann läuft es ohne Benachrichtigung.
                Log.w(TAG, "Kein Vordergrunddienst", e)
            }
        }
    }

    private companion object {
        const val TAG = "TextRecognition"
        const val WORK_NAME = "text-recognition"
        const val ENGLISH = "eng"
        val LATIN = setOf("eng", "deu", "fra", "spa", "por", "ind")

        /** So viele Bilder liest ein Leser, bevor das Ergebnis gespeichert wird. */
        const val BATCH = 4

        /** Sprachkürzel der App zu Tesseract-Modellen. Indonesisch heißt in Java manchmal noch „in“. */
        val MODELS = mapOf(
            "en" to "eng", "de" to "deu", "fr" to "fra", "ru" to "rus", "zh" to "chi_sim", "es" to "spa",
            "pt" to "por", "id" to "ind", "in" to "ind", "hi" to "hin", "bn" to "ben", "ar" to "ara", "ur" to "urd",
        )
    }
}
