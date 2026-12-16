// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.app.PendingIntent
import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Intent
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import java.io.File

/** Ersetzt im Test Androids Mediendatenbank und liefert Beispielbilder. */
class FakeMediaProvider : ContentProvider() {
    data class Row(val id: Long, val name: String, var path: String)

    val rows = mutableListOf<Row>()
    var allowed = true
    val broken = mutableSetOf<Long>()

    override fun onCreate() = true
    override fun getType(uri: Uri) = "image/png"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, args: Array<String>?) = 0

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?, args: Array<String>?, order: String?,
    ): Cursor = MatrixCursor(projection!!).apply {
        rows.sortedByDescending { it.id }.forEach { row ->
            addRow(projection.map {
                when (it) {
                    "_id" -> row.id
                    "_display_name" -> row.name
                    "relative_path" -> row.path
                    "date_added" -> row.id
                    else -> null
                }
            })
        }
    }

    /** Androids Rückfrage vor dem Verschieben, siehe MediaStore.createWriteRequest. */
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        check(method == "create_write_request") { method }
        val intent = PendingIntent.getActivity(context, 0, Intent("rueckfrage"), PendingIntent.FLAG_IMMUTABLE)
        return Bundle().apply { putParcelable("result", intent) }
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?): Int {
        if (!allowed) throw SecurityException("keine Freigabe")
        val id = ContentUris.parseId(uri)
        check(id !in broken) { "Datei fehlt" }
        val row = rows.find { it.id == id } ?: return 0
        row.path = values!!.getAsString("relative_path")
        return 1
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val id = ContentUris.parseId(uri)
        val file = File(context!!.cacheDir, "$id.png")
        synchronized(this) { if (!file.exists()) draw(id, file) }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun openTypedAssetFile(
        uri: Uri, mimeTypeFilter: String, opts: Bundle?, signal: CancellationSignal?,
    ) = AssetFileDescriptor(openFile(uri, "r"), 0, AssetFileDescriptor.UNKNOWN_LENGTH)

    private fun draw(id: Long, file: File) {
        val bitmap = MockScreens.draw(id, rows.first { it.id == id }.name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
