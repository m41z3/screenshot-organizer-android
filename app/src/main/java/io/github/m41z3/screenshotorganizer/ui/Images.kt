// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import io.github.m41z3.screenshotorganizer.OrganizerApp
import io.github.m41z3.screenshotorganizer.data.MediaRepository

private val ThumbnailSize = Size(640, 640)
private const val CACHE_KILOBYTES = 64 * 1024

/** Hält zuletzt gezeigte Vorschaubilder bereit, damit beim Scrollen nichts flackert. */
private val cache = object : LruCache<Long, ImageBitmap>(CACHE_KILOBYTES) {
    override fun sizeOf(key: Long, value: ImageBitmap) = value.width * value.height * 4 / 1024
}

@Composable
internal fun repository(): MediaRepository =
    (LocalContext.current.applicationContext as OrganizerApp).repository

@Composable
internal fun rememberThumbnail(id: Long): State<ImageBitmap?> {
    val repository = repository()
    return produceState(cache[id], id) {
        value = cache[id] ?: repository.thumbnail(id, ThumbnailSize)?.asImageBitmap()?.also { cache.put(id, it) }
    }
}

/** Vorschaubild, das erst geladen wird, wenn es auf dem Bildschirm erscheint. */
@Composable
fun Thumbnail(id: Long, description: String?, modifier: Modifier = Modifier) {
    val bitmap by rememberThumbnail(id)
    // Die Beschreibung gilt schon, während das Bild noch lädt.
    val semantics = if (description == null) Modifier else Modifier.semantics {
        contentDescription = description
        role = Role.Image
    }
    Box(modifier.then(semantics).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
        bitmap?.let {
            Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}
