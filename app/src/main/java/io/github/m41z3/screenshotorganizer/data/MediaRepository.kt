// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.CancellationSignal
import android.provider.MediaStore
import android.provider.MediaStore.Images.Media
import android.util.Log
import android.util.Size
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.resume

/** Ergebnis eines Verschiebens: welche Bilder angekommen sind und ob Android eine Freigabe verlangt. */
data class MoveResult(val movedIds: Set<Long>, val needsConsent: Boolean)

/** [sorted] sind Screenshots, die schon in einem der [folders] liegen. */
data class Library(val screenshots: List<Screenshot>, val sorted: List<Screenshot>, val folders: List<Folder>)

/** Einziger Zugang zu Androids Mediendatenbank. Es gibt bewusst keine eigene Datenhaltung. */
class MediaRepository(
    context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val resolver: ContentResolver = context.contentResolver
    private val preferences = context.getSharedPreferences("folders", Context.MODE_PRIVATE)
    private val thumbnails = io.limitedParallelism(4)

    /** Große Bilder brauchen viel Speicher, deshalb entstehen höchstens zwei zugleich. */
    private val images = io.limitedParallelism(2)

    suspend fun load(): Library = withContext(io) {
        val screenshots = mutableListOf<Screenshot>()
        val sorted = mutableListOf<Screenshot>()
        val folders = LinkedHashMap<String, Folder>()
        val columns = arrayOf(
            Media._ID, Media.DISPLAY_NAME, Media.RELATIVE_PATH, Media.DATE_TAKEN, Media.DATE_ADDED,
        )
        val cursor = resolver.query(COLLECTION, columns, null, null, "${Media.DATE_ADDED} DESC")
            ?: throw IOException("Mediendatenbank nicht erreichbar")
        cursor.use {
            val idColumn = it.getColumnIndexOrThrow(Media._ID)
            val nameColumn = it.getColumnIndexOrThrow(Media.DISPLAY_NAME)
            val pathColumn = it.getColumnIndexOrThrow(Media.RELATIVE_PATH)
            val takenColumn = it.getColumnIndexOrThrow(Media.DATE_TAKEN)
            val addedColumn = it.getColumnIndexOrThrow(Media.DATE_ADDED)
            while (it.moveToNext()) {
                val path = it.getString(pathColumn) ?: continue
                val id = it.getLong(idColumn)
                val name = it.getString(nameColumn).orEmpty()
                val taken = it.getLong(takenColumn).takeIf { millis -> millis > 0 } ?: (it.getLong(addedColumn) * 1000)
                if (isScreenshotFolder(path)) {
                    screenshots += parseScreenshot(id, name, path, taken)
                } else if (isTargetFolder(path)) {
                    if (isScreenshotName(name)) sorted += parseScreenshot(id, name, path, taken)
                    val known = folders[path]
                    folders[path] = known?.copy(imageCount = known.imageCount + 1) ?: Folder(path, 1, id)
                }
            }
        }
        Library(
            screenshots = screenshots.sortedBy { it.takenAt },
            sorted = sorted.sortedBy { it.takenAt },
            folders = folders.values.sortedBy { it.path.lowercase() }.sortedBy { it.name.lowercase() },
        )
    }

    /** Androids eigene Rückfrage. Mit der Freigabe „Medien verwalten“ erscheint sie nicht. */
    suspend fun consentRequest(ids: Collection<Long>): IntentSender = withContext(io) {
        MediaStore.createWriteRequest(resolver, ids.map(::imageUri)).intentSender
    }

    /** Verschiebt jedes Bild in den zugehörigen Ordner. */
    suspend fun move(targets: Map<Long, String>): MoveResult = withContext(io) {
        val moved = mutableSetOf<Long>()
        var needsConsent = false
        for ((id, path) in targets) {
            try {
                val values = ContentValues().apply { put(Media.RELATIVE_PATH, path) }
                if (resolver.update(imageUri(id), values, null, null) > 0) moved += id
            } catch (e: SecurityException) {
                needsConsent = true
            } catch (e: RuntimeException) {
                // Einzelne Bilder können scheitern, z. B. weil sie inzwischen gelöscht wurden.
                Log.w(TAG, "Bild $id nicht verschoben", e)
            }
        }
        MoveResult(moved, needsConsent)
    }

    suspend fun thumbnail(id: Long, size: Size): Bitmap? = withContext(thumbnails) {
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            val bitmap = try {
                resolver.loadThumbnail(imageUri(id), size, signal)
            } catch (_: IOException) {
                null
            } catch (_: RuntimeException) {
                null
            }
            continuation.resume(bitmap)
        }
    }

    /** Lädt das Bild so klein, dass es die angegebene Kantenlänge gerade noch ausfüllt. */
    suspend fun image(id: Long, maxSide: Int): Bitmap? = withContext(images) {
        try {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, imageUri(id))) { decoder, info, _ ->
                val longest = maxOf(info.size.width, info.size.height)
                decoder.setTargetSampleSize(maxOf(1, longest / maxSide))
            }
        } catch (_: IOException) {
            null
        } catch (_: RuntimeException) {
            null
        }
    }

    fun recentFolders(): List<String> =
        preferences.getString(KEY_RECENT, null)?.split(SEPARATOR).orEmpty()

    fun rememberFolder(path: String) {
        val recent = (listOf(path) + recentFolders().filterNot { it == path }).take(MAX_RECENT)
        preferences.edit { putString(KEY_RECENT, recent.joinToString(SEPARATOR)) }
    }

    var manageMediaHintDismissed: Boolean
        get() = preferences.getBoolean(KEY_HINT, false)
        set(value) = preferences.edit { putBoolean(KEY_HINT, value) }

    companion object {
        private const val TAG = "MediaRepository"
        private const val KEY_RECENT = "recent"
        private const val KEY_HINT = "manage_media_hint_dismissed"
        private const val SEPARATOR = "\n"
        private const val MAX_RECENT = 4
        private val COLLECTION: Uri = Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        fun imageUri(id: Long): Uri = ContentUris.withAppendedId(COLLECTION, id)

        private fun isTargetFolder(path: String): Boolean {
            val parts = path.trimEnd('/').split('/')
            return parts.size >= 2 && parts[0] in setOf("DCIM", "Pictures") && parts.none { it.startsWith('.') }
        }
    }
}
