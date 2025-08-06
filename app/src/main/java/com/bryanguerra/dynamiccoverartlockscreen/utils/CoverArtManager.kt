package com.bryanguerra.dynamiccoverartlockscreen.utils

import android.content.Context
import android.graphics.*

object CoverArtManager {
    fun createLinearGradientWallpaper(context: Context, coverArt: Bitmap): Bitmap {
        val displayMetrics = context.resources.displayMetrics
        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels

        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Gradiente lineal de fondo
        val palette = androidx.palette.graphics.Palette.from(coverArt).generate()
        val dominantColor = palette.getDominantColor(Color.BLACK)
        val secondaryColor = palette.getVibrantColor(dominantColor)
        val paint = Paint()
        paint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(dominantColor, secondaryColor, Color.BLACK),
            floatArrayOf(0.0f, 0.7f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Tamaño y posición del cover art
        val maxCoverWidth = (width * 0.6).toInt() // 0.7 estaba antes
        val maxCoverHeight = (height * 0.28).toInt() // 0.35 estaba antes
        val aspectRatio = coverArt.width.toFloat() / coverArt.height
        val coverWidth: Int
        val coverHeight: Int
        if (aspectRatio > 1) {
            coverWidth = maxCoverWidth
            coverHeight = (maxCoverWidth / aspectRatio).toInt()
        } else {
            coverHeight = maxCoverHeight
            coverWidth = (maxCoverHeight * aspectRatio).toInt()
        }
        val resized = Bitmap.createScaledBitmap(coverArt, coverWidth, coverHeight, true)
        val verticalMargin = (height * 0.30).toInt() // alineado al centro
        val left = (width - coverWidth) / 2
        val top = height - coverHeight - verticalMargin

        // Sombra difusa (profundidad)
        val shadowRadius = 48f
        val shadowDx = 0f
        val shadowDy = 24f
        val shadowPaint = Paint().apply {
            color = Color.TRANSPARENT
            setShadowLayer(shadowRadius, shadowDx, shadowDy, Color.argb(180, 0, 0, 0))
            isAntiAlias = true
        }
        canvas.save()
        canvas.drawRoundRect(
            left - 12f, top - 12f,
            (left + coverWidth + 12f), (top + coverHeight + 12f),
            48f, 48f, shadowPaint
        )
        canvas.restore()

        // 3. Dibuja el cover art con esquinas redondeadas
        val path = Path().apply {
            addRoundRect(
                left.toFloat(), top.toFloat(),
                (left + coverWidth).toFloat(), (top + coverHeight).toFloat(),
                20f, 20f, Path.Direction.CW
            )
        }
        canvas.save()
        canvas.clipPath(path)
        canvas.drawBitmap(resized, left.toFloat(), top.toFloat(), null)
        canvas.restore()

        return result
    }
}

