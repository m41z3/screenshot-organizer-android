// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ocr

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.util.Log
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Liest Text aus Bildern. Getrennt von Tesseract, damit Tests ohne die C++-Bibliothek auskommen. */
interface TextEngine {
    /** Ob die Erkennung auf diesem Gerät läuft. Ändert sich nicht, solange die App läuft. */
    val available: Boolean

    /** Ein Leser für die angegebenen Sprachen, oder null, wenn das nicht klappt. Nicht threadsicher. */
    fun open(languages: List<String>): TextReader?
}

interface TextReader : AutoCloseable {
    fun read(image: Uri): String?
}

/**
 * Texterkennung mit Tesseract und den schnellen Sprachmodellen aus tessdata_fast. Beides läuft
 * vollständig auf dem Gerät. Die Modelle liegen in der APK und werden bei Bedarf in den privaten
 * Speicher kopiert, weil Tesseract sie als Datei braucht.
 */
class TesseractEngine(context: Context) : TextEngine {
    private val app = context.applicationContext
    private val resolver: ContentResolver = app.contentResolver
    /**
     * Verkleinerung vor der Erkennung. Gemessen an Screenshots in sieben Schriften: Bei einer Schrift wie auf
     * einem Bildschirm mit doppelter Pixeldichte (xhdpi) liest Tesseract genauso viel, aber 20 bis 40 % schneller.
     */
    private val scale = (TARGET_DENSITY / app.resources.displayMetrics.density).coerceIn(0.25f, 1f)

    /** Ändern sich die Modelle in der APK, bekommt der Ordner einen neuen Namen. */
    private val root = File(app.noBackupFilesDir, "tesseract/$MODELS")

    override val available: Boolean by lazy {
        try {
            TessBaseAPI().recycle()
            true
        } catch (e: LinkageError) {
            // Keine passende Bibliothek für diesen Prozessor oder Android verweigert das Laden.
            Log.w(TAG, "Tesseract nicht verfügbar", e)
            false
        }
    }

    override fun open(languages: List<String>): TextReader? {
        if (!available || !copyModels(languages)) return null
        val api = TessBaseAPI()
        if (!api.init(root.path, languages.joinToString("+"), TessBaseAPI.OEM_LSTM_ONLY)) {
            api.recycle()
            return null
        }
        api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
        return Reader(api)
    }

    @Synchronized
    private fun copyModels(languages: List<String>): Boolean {
        root.parentFile?.listFiles()?.filter { it.name != MODELS }?.forEach { it.deleteRecursively() }
        val folder = File(root, "tessdata")
        folder.mkdirs()
        return languages.all { language ->
            val target = File(folder, "$language.traineddata")
            try {
                if (!target.exists()) {
                    val temporary = File(folder, "$language.tmp")
                    app.assets.open("tessdata/$language.traineddata").use { input -> temporary.outputStream().use { input.copyTo(it) } }
                    if (!temporary.renameTo(target)) throw IOException("Umbenennen fehlgeschlagen")
                }
                true
            } catch (e: IOException) {
                Log.w(TAG, "Sprachmodell $language fehlt", e)
                false
            }
        }
    }

    private inner class Reader(private val api: TessBaseAPI) : TextReader {
        override fun read(image: Uri): String? = try {
            val decoder = resolver.openInputStream(image)?.use(::regionDecoder) ?: return null
            try {
                readSlices(decoder)
            } finally {
                decoder.recycle()
            }
        } catch (e: IOException) {
            Log.w(TAG, "Bild nicht lesbar: $image", e)
            null
        } catch (e: RuntimeException) {
            Log.w(TAG, "Erkennung fehlgeschlagen: $image", e)
            null
        } catch (e: OutOfMemoryError) {
            Log.w(TAG, "Bild zu groß: $image", e)
            null
        }

        /**
         * Lange Screenshots werden in Streifen gelesen, die sich überlappen. So bleibt der Speicherbedarf
         * klein und keine Zeile wird zerschnitten.
         */
        private fun readSlices(decoder: BitmapRegionDecoder): String {
            val width = decoder.width
            val height = decoder.height
            val options = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                // Bei sehr dichten Bildschirmen spart das schon beim Lesen der Datei Zeit und Speicher.
                inSampleSize = if (scale <= 0.5f) 2 else 1
            }
            val texts = mutableListOf<String>()
            var top = 0
            while (top < height) {
                val bottom = minOf(height, top + SLICE)
                val slice = decoder.decodeRegion(Rect(0, top, width, bottom), options) ?: break
                texts += recognize(slice)
                if (bottom == height) break
                top = bottom - OVERLAP
            }
            return texts.joinToString("\n")
        }

        private fun recognize(bitmap: Bitmap): String {
            // Kleine Schrift erkennt Tesseract schlechter, deshalb werden schmale Bilder vergrößert. Große Schrift
            // erkennt es nicht besser, braucht aber länger. Deshalb wird auf eine einheitliche Schriftgröße
            // verkleinert, die sich nach der Pixeldichte des Bildschirms richtet, nicht nach einem Gerät.
            val factor = when {
                bitmap.width < MIN_WIDTH -> 2f
                scale <= 0.5f -> scale * 2
                else -> scale
            }
            val scaled = if (factor in 0.95f..1.05f) {
                bitmap
            } else {
                val width = (bitmap.width * factor).toInt().coerceAtLeast(1)
                val height = (bitmap.height * factor).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, width, height, true).also { bitmap.recycle() }
            }
            // Tesseract erwartet dunkle Schrift auf hellem Grund. Helle Schrift probiert es zwar Zeile für
            // Zeile auch invertiert, das kostet aber ein Drittel mehr Zeit. Dunkle Bilder werden deshalb vorher umgekehrt.
            val input = if (isDark(scaled)) invert(scaled).also { scaled.recycle() } else scaled
            return try {
                api.setImage(input)
                api.getUTF8Text().orEmpty()
            } finally {
                api.clear()
                input.recycle()
            }
        }

        override fun close() = api.recycle()
    }

    /** Ob ein Bild überwiegend dunkel ist, etwa im dunklen Design. Geschätzt an einer kleinen Kopie. */
    private fun isDark(bitmap: Bitmap): Boolean {
        val height = (SAMPLE * bitmap.height / bitmap.width).coerceIn(1, SAMPLE * 4)
        val small = Bitmap.createScaledBitmap(bitmap, SAMPLE, height, true)
        val pixels = IntArray(small.width * small.height)
        small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
        if (small !== bitmap) small.recycle()
        val luminance = pixels.sumOf { (Color.red(it) * 299 + Color.green(it) * 587 + Color.blue(it) * 114) / 1000 }
        return luminance < pixels.size * 110
    }

    private fun invert(bitmap: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
            )
        }
        Canvas(result).drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private companion object {
        const val TAG = "TesseractEngine"
        const val MODELS = "fast-4.1.0"
        const val SLICE = 3000
        const val OVERLAP = 200
        const val MIN_WIDTH = 540
        const val TARGET_DENSITY = 2f
        const val SAMPLE = 32

        @Suppress("DEPRECATION")
        fun regionDecoder(stream: InputStream): BitmapRegionDecoder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                BitmapRegionDecoder.newInstance(stream)
            } else {
                BitmapRegionDecoder.newInstance(stream, false)
            } ?: throw IOException("Format nicht unterstützt")
    }
}
