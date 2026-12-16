// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

/** Ein Ordner mit Bildern. [path] ist relativ zum Speicher und endet auf „/“, z. B. „DCIM/GenAI/“. */
data class Folder(val path: String, val imageCount: Int, val coverId: Long) {
    val name: String get() = folderName(path)
    val parent: String get() = path.trimEnd('/').substringBeforeLast('/')
}

fun folderName(path: String): String = path.trimEnd('/').substringAfterLast('/')

fun isScreenshotFolder(path: String): Boolean =
    folderName(path).equals(SCREENSHOTS, ignoreCase = true)

private const val SCREENSHOTS = "Screenshots"
private const val MAX_NAME_LENGTH = 100
private val FORBIDDEN = Regex("""[\\/:*?"<>|\p{Cntrl}]""")

/** Pfad für einen neuen Ordner in DCIM oder null, wenn der Name nicht erlaubt ist. */
fun newFolderPath(input: String): String? {
    val name = input.trim()
    val valid = name.isNotEmpty() &&
        name.length <= MAX_NAME_LENGTH &&
        !name.startsWith('.') &&
        !name.endsWith('.') &&
        !FORBIDDEN.containsMatchIn(name) &&
        !name.equals(SCREENSHOTS, ignoreCase = true)
    return if (valid) "DCIM/$name/" else null
}
