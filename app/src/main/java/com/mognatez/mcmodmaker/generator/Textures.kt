package com.mognatez.mcmodmaker.generator

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.mognatez.mcmodmaker.model.ModSpec
import java.io.ByteArrayOutputStream

object Textures {

    fun png(bitmap: Bitmap): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        return out.toByteArray()
    }

    fun itemTexture(spec: ModSpec): ByteArray {
        val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply { isAntiAlias = false }
        when (spec.type) {
            com.mognatez.mcmodmaker.model.ModType.WEAPON -> drawSword(canvas, paint, spec.colorRgb)
            com.mognatez.mcmodmaker.model.ModType.BLOCK -> drawBlock(canvas, paint, spec.colorRgb)
            else -> drawFood(canvas, paint, spec.colorRgb)
        }
        return png(bmp)
    }

    fun blockTexture(spec: ModSpec): ByteArray {
        val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply { isAntiAlias = false }
        drawBlock(canvas, paint, spec.colorRgb)
        return png(bmp)
    }

    fun packIcon(spec: ModSpec): ByteArray {
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply { isAntiAlias = false }
        paint.color = Color.rgb(38, 50, 42)
        canvas.drawRect(0f, 0f, 64f, 64f, paint)
        val sword = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        drawSword(Canvas(sword), Paint().apply { isAntiAlias = false }, spec.colorRgb)
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        canvas.drawBitmap(sword, null, android.graphics.RectF(8f, 8f, 56f, 56f), paint)
        return png(bmp)
    }

    private fun shade(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun px(canvas: Canvas, paint: Paint, x: Int, y: Int, color: Int) {
        paint.color = color
        canvas.drawRect(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat(), paint)
    }

    private fun drawSword(canvas: Canvas, paint: Paint, color: Int) {
        for (i in 0..8) {
            px(canvas, paint, 5 + i, 10 - i, shade(color, 1.0f))
            px(canvas, paint, 6 + i, 10 - i, shade(color, 1.25f))
        }
        for (i in 0..2) {
            px(canvas, paint, 4 + i, 11 + i, Color.rgb(255, 213, 79))
        }
        px(canvas, paint, 3, 11, Color.rgb(255, 213, 79))
        px(canvas, paint, 6, 14, Color.rgb(255, 213, 79))
        for (i in 0..2) {
            px(canvas, paint, 2 + i, 12 + i, Color.rgb(110, 76, 45))
        }
        px(canvas, paint, 1, 13, Color.rgb(82, 56, 33))
    }

    private fun drawBlock(canvas: Canvas, paint: Paint, color: Int) {
        paint.color = color
        canvas.drawRect(1f, 1f, 15f, 15f, paint)
        for (i in 1..14) {
            px(canvas, paint, i, 1, shade(color, 1.2f))
            px(canvas, paint, 1, i, shade(color, 1.2f))
            px(canvas, paint, i, 15, shade(color, 0.7f))
            px(canvas, paint, 15, i, shade(color, 0.7f))
        }
        px(canvas, paint, 3, 3, shade(color, 1.35f))
        px(canvas, paint, 4, 3, shade(color, 1.35f))
        px(canvas, paint, 3, 4, shade(color, 1.35f))
        px(canvas, paint, 12, 11, shade(color, 0.85f))
        px(canvas, paint, 11, 12, shade(color, 0.85f))
    }

    private fun drawFood(canvas: Canvas, paint: Paint, color: Int) {
        paint.isAntiAlias = false
        paint.color = color
        canvas.drawRect(4f, 5f, 12f, 13f, paint)
        px(canvas, paint, 3, 6, color)
        px(canvas, paint, 3, 7, color)
        px(canvas, paint, 12, 6, color)
        px(canvas, paint, 12, 7, color)
        px(canvas, paint, 5, 4, shade(color, 1.2f))
        px(canvas, paint, 10, 4, shade(color, 1.2f))
        px(canvas, paint, 6, 7, shade(color, 1.4f))
        px(canvas, paint, 6, 8, shade(color, 1.4f))
        px(canvas, paint, 7, 2, Color.rgb(110, 76, 45))
        px(canvas, paint, 7, 3, Color.rgb(110, 76, 45))
        px(canvas, paint, 9, 3, Color.rgb(76, 175, 80))
        px(canvas, paint, 10, 2, Color.rgb(76, 175, 80))
    }
}
