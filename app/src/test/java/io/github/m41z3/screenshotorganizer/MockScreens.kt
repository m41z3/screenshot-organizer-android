// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.random.Random

/** Malt erfundene App-Bildschirme, damit Tests und README ohne echte Screenshots auskommen. */
object MockScreens {
    private const val W = 360f
    private const val H = 780f

    /** Wörter, die groß auf einzelnen Bildern stehen, damit die Suche etwas zu finden hat. */
    val words = mutableMapOf<Long, String>()

    fun draw(id: Long, name: String): Bitmap {
        val bitmap = Bitmap.createBitmap(W.toInt(), H.toInt(), Bitmap.Config.ARGB_8888)
        val screen = Screen(Canvas(bitmap), Random(id * 7919))
        when {
            "Maps" in name -> screen.map()
            "Shop" in name -> screen.shop()
            "YouTube" in name || "Video" in name -> screen.video()
            "Chat" in name -> screen.chat()
            "Notes" in name -> screen.notes()
            else -> screen.article()
        }
        words[id]?.let(screen::word)
        return bitmap
    }

    private class Screen(val canvas: Canvas, val random: Random) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val hue = random.nextInt(360).toFloat()

        fun color(saturation: Float, value: Float, shift: Float = 0f) =
            Color.HSVToColor(floatArrayOf((hue + shift) % 360, saturation, value))

        fun box(l: Float, t: Float, r: Float, b: Float, c: Int, radius: Float = 0f) {
            paint.color = c
            canvas.drawRoundRect(l, t, r, b, radius, radius, paint)
        }

        fun lines(l: Float, t: Float, r: Float, count: Int, c: Int, height: Float = 10f, gap: Float = 24f) {
            repeat(count) {
                val end = if (it == count - 1) l + (r - l) * 0.55f else r - random.nextInt(30)
                box(l, t + it * gap, end, t + it * gap + height, c, height / 2)
            }
        }

        fun background(c: Int) = box(0f, 0f, W, H, c)

        /** Ein Wort auf einer Karte, groß genug, um es auch im Vorschaubild zu lesen. */
        fun word(text: String) {
            box(30f, 296f, W - 30f, 404f, 0x33000000, 24f)
            box(28f, 290f, W - 28f, 398f, Color.WHITE, 24f)
            paint.color = 0xFF1B1D22.toInt()
            paint.textSize = 64f
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(text, W / 2, 367f, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        /** Landschaft als Platzhalter für ein Foto. */
        fun photo(l: Float, t: Float, r: Float, b: Float, radius: Float = 0f, shift: Float = 0f) {
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(l, t, r, b, radius, radius, Path.Direction.CW) })
            paint.shader = LinearGradient(0f, t, 0f, b, color(.45f, .95f, shift), color(.15f, 1f, shift + 40), Shader.TileMode.CLAMP)
            canvas.drawRect(l, t, r, b, paint)
            paint.shader = null
            val h = b - t
            val w = r - l
            paint.color = Color.argb(230, 255, 250, 225)
            canvas.drawCircle(l + w * (.2f + random.nextFloat() * .6f), t + h * .3f, h * .1f, paint)
            for (layer in 0..1) {
                paint.color = color(.5f, .62f - layer * .2f, shift + layer * 12)
                val base = t + h * (.62f + layer * .18f)
                canvas.drawPath(Path().apply {
                    moveTo(l, b); lineTo(l, base)
                    cubicTo(l + w * .25f, base - h * .35f, l + w * .4f, base + h * .12f, l + w * .62f, base - h * .12f)
                    cubicTo(l + w * .8f, base - h * .3f, l + w * .9f, base, r, base - h * .06f)
                    lineTo(r, b); close()
                }, paint)
            }
            canvas.restore()
        }

        fun article() {
            background(Color.WHITE)
            box(0f, 0f, W, 84f, color(.06f, .96f))
            box(20f, 32f, 300f, 66f, Color.WHITE, 17f)
            lines(40f, 44f, 220f, 1, 0xFFB8BCC4.toInt())
            photo(0f, 84f, W, 300f)
            lines(24f, 330f, 330f, 2, 0xFF30343B.toInt(), 18f, 32f)
            lines(24f, 412f, 340f, 6, 0xFFC9CDD4.toInt())
            photo(24f, 580f, 336f, 720f, 12f, 30f)
            lines(24f, 742f, 340f, 2, 0xFFC9CDD4.toInt())
        }

        fun map() {
            background(0xFFE9EEE3.toInt())
            box(-40f, 60f, 150f, 260f, 0xFFCBE3B8.toInt(), 40f)
            box(220f, 400f, 420f, 600f, 0xFFCBE3B8.toInt(), 50f)
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            fun road(width: Float, c: Int, y: Float, bend: Float) {
                paint.strokeWidth = width
                paint.color = c
                canvas.drawPath(Path().apply { moveTo(-20f, y); cubicTo(120f, y + bend, 220f, y - bend, 390f, y + bend / 2) }, paint)
            }
            road(46f, 0xFFA9D3EE.toInt(), 340f, 150f)
            for (i in 0..5) road(12f, Color.WHITE, 60f + i * 110, 40f - random.nextInt(80))
            paint.strokeWidth = 12f
            paint.color = Color.WHITE
            for (i in 0..3) canvas.drawLine(40f + i * 95, -10f, 10f + i * 110, H, paint)
            paint.strokeWidth = 11f
            paint.color = 0xFF2F6FE4.toInt()
            canvas.drawPath(Path().apply { moveTo(70f, 520f); cubicTo(110f, 420f, 220f, 420f, 250f, 230f) }, paint)
            paint.style = Paint.Style.FILL
            box(24f, 36f, 336f, 86f, Color.WHITE, 25f)
            lines(48f, 56f, 240f, 1, 0xFFB8BCC4.toInt())
            paint.color = 0xFFE0483E.toInt()
            canvas.drawCircle(250f, 212f, 22f, paint)
            canvas.drawPath(Path().apply { moveTo(230f, 222f); lineTo(250f, 256f); lineTo(270f, 222f); close() }, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(250f, 212f, 8f, paint)
            box(0f, 620f, W, H + 30, Color.WHITE, 28f)
            lines(24f, 650f, 260f, 1, 0xFF30343B.toInt(), 16f)
            lines(24f, 684f, 220f, 2, 0xFFC9CDD4.toInt())
            photo(250f, 646f, 336f, 732f, 12f)
        }

        fun shop() {
            background(0xFFF6F6F8.toInt())
            box(0f, 0f, W, 84f, color(.7f, .55f))
            box(20f, 32f, 340f, 66f, Color.WHITE, 17f)
            for (row in 0..2) for (column in 0..1) {
                val l = 16f + column * 168
                val t = 102f + row * 226
                box(l, t, l + 160, t + 214, Color.WHITE, 14f)
                box(l + 10, t + 10, l + 150, t + 126, color(.1f, .97f, row * 50f + column * 25), 10f)
                val c = color(.45f, .75f, row * 50f + column * 25)
                // Sessel, Lampe oder Tisch
                when ((row + column + hue.toInt()) % 3) {
                    0 -> { box(l + 45, t + 46, l + 115, t + 92, c, 14f); box(l + 35, t + 70, l + 125, t + 104, c, 12f) }
                    1 -> { box(l + 76, t + 60, l + 84, t + 110, c); box(l + 50, t + 32, l + 110, t + 66, c, 18f); box(l + 60, t + 106, l + 100, t + 112, c, 3f) }
                    else -> { box(l + 35, t + 60, l + 125, t + 72, c, 5f); box(l + 44, t + 70, l + 52, t + 110, c); box(l + 108, t + 70, l + 116, t + 110, c) }
                }
                lines(l + 12, t + 142, l + 140, 2, 0xFFC9CDD4.toInt(), 9f, 18f)
                box(l + 12, t + 184, l + 64, t + 200, 0xFF30343B.toInt(), 6f)
            }
        }

        fun video() {
            background(0xFF15161A.toInt())
            photo(0f, 40f, W, 242f)
            paint.color = Color.argb(190, 0, 0, 0)
            canvas.drawCircle(180f, 141f, 32f, paint)
            paint.color = Color.WHITE
            canvas.drawPath(Path().apply { moveTo(170f, 123f); lineTo(170f, 159f); lineTo(200f, 141f); close() }, paint)
            box(0f, 236f, W * (.2f + random.nextFloat() * .6f), 242f, 0xFFE0483E.toInt())
            lines(20f, 264f, 330f, 2, 0xFFE4E6EA.toInt(), 15f, 28f)
            for (i in 0..3) {
                val t = 350f + i * 108
                photo(20f, t, 170f, t + 88, 10f, 60f * i)
                lines(186f, t + 10, 340f, 3, 0xFF5B5F68.toInt())
            }
        }

        fun chat() {
            background(0xFFF3F1EC.toInt())
            box(0f, 0f, W, 84f, color(.45f, .5f))
            paint.color = Color.WHITE
            canvas.drawCircle(44f, 52f, 18f, paint)
            lines(76f, 46f, 220f, 1, Color.WHITE, 13f)
            var t = 104f
            while (t < H - 60) {
                val rows = 1 + random.nextInt(3)
                val mine = random.nextBoolean()
                val l = if (mine) 110f else 20f
                box(l, t, l + 230, t + 26 + rows * 22, if (mine) color(.2f, .95f) else Color.WHITE, 16f)
                lines(l + 18, t + 18, l + 212, rows, 0xFFAEB3BB.toInt(), 9f, 22f)
                t += 42 + rows * 22
            }
        }

        fun notes() {
            background(0xFFFFFBEF.toInt())
            lines(28f, 56f, 260f, 1, 0xFF30343B.toInt(), 22f)
            for (i in 0..10) {
                val t = 120f + i * 56
                val done = random.nextInt(3) > 0
                box(28f, t, 54f, t + 26, if (done) color(.6f, .65f) else 0xFFD9D4C4.toInt(), 7f)
                lines(74f, t + 8, 320f - random.nextInt(110), 1, if (done) 0xFFD3CFC2.toInt() else 0xFF6A6D75.toInt(), 11f)
            }
        }
    }
}
