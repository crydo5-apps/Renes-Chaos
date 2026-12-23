package com.example.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import kotlin.math.abs
import kotlin.random.Random

/**
 * Generative procedural canvas art engine in Frank Miller "Sin City" graphic novel style.
 *
 * Ensures that EVERY sentence creates an authentic, high-contrast black-and-white noir plate
 * generated purely from the text prompt, without ever selecting from static pre-made templates.
 */
object SinCityProceduralArtSynthesizer {

    fun synthesizeArtFromSentence(sentence: String, width: Int = 720, height: Int = 1280): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val clean = sentence.trim().lowercase()
        val seed = (sentence.hashCode().toLong() and 0x7FFFFFFF).coerceAtLeast(1L)
        val random = Random(seed)

        // 1. Deep Noir Black Base
        canvas.drawColor(Color.BLACK)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 2. Atmospheric High-Contrast Silhouette Layers based on sentence semantic contents
        val hasCity = clean.contains("stadt") || clean.contains("city") || clean.contains("straße") ||
                clean.contains("straße") || clean.contains("haus") || clean.contains("gebäude") || clean.contains("nacht")
        val hasRain = clean.contains("regen") || clean.contains("rain") || clean.contains("sturm") ||
                clean.contains("kalt") || clean.contains("dunkel") || clean.contains("nass")
        val hasRoadOrCar = clean.contains("auto") || clean.contains("wagen") || clean.contains("fahrt") ||
                clean.contains("straße") || clean.contains("highway") || clean.contains("drive")
        val hasNatureOrMountain = clean.contains("berg") || clean.contains("wald") || clean.contains("baum") ||
                clean.contains("natur") || clean.contains("himmel") || clean.contains("see")
        val hasPerson = clean.contains("ich") || clean.contains("mann") || clean.contains("frau") ||
                clean.contains("freund") || clean.contains("blick") || clean.contains("gesicht")

        // Draw Stark Dramatic Light Cones & Harsh Shadows (Frank Miller signature style)
        paint.shader = LinearGradient(
            width * random.nextFloat(), 0f,
            width * random.nextFloat(), height.toFloat(),
            intArrayOf(Color.argb(220, 25, 25, 25), Color.BLACK, Color.argb(180, 10, 10, 10)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        // 3. Diagonal High-Contrast Stark White Light Beam (Noir venetian blind or streetlamp)
        val beamPath = Path()
        val beamStartX = (width * (0.2f + random.nextFloat() * 0.6f))
        val beamWidth = width * (0.25f + random.nextFloat() * 0.35f)
        beamPath.moveTo(beamStartX, 0f)
        beamPath.lineTo(beamStartX + beamWidth, 0f)
        beamPath.lineTo(width.toFloat(), height * (0.55f + random.nextFloat() * 0.3f))
        beamPath.lineTo(0f, height * (0.75f + random.nextFloat() * 0.25f))
        beamPath.close()

        paint.color = Color.argb(45, 255, 255, 255)
        paint.style = Paint.Style.FILL
        canvas.drawPath(beamPath, paint)

        // 4. Background Architecture / Dramatic Skyline or Landscape
        paint.color = Color.WHITE
        val numStructures = 5 + random.nextInt(6)
        val baseGroundY = height * 0.82f

        for (i in 0 until numStructures) {
            val bWidth = (width / numStructures.toFloat()) * (1.2f + random.nextFloat() * 0.8f)
            val bLeft = (i * (width / numStructures.toFloat())) - (random.nextFloat() * 20f)
            val bHeight = height * (0.25f + random.nextFloat() * 0.38f)
            val bTop = baseGroundY - bHeight

            // High contrast white silhouette edges
            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f + random.nextFloat() * 4f
            canvas.drawRect(bLeft, bTop, bLeft + bWidth, baseGroundY, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.argb(210, 15, 15, 15)
            canvas.drawRect(bLeft, bTop, bLeft + bWidth, baseGroundY, paint)

            // Stark backlit graphic novel windows
            paint.color = Color.WHITE
            val rows = 4 + random.nextInt(6)
            val cols = 2 + random.nextInt(3)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (random.nextFloat() > 0.45f) {
                        val wX = bLeft + 12f + (c * (bWidth / (cols + 1)))
                        val wY = bTop + 16f + (r * (bHeight / (rows + 1)))
                        canvas.drawRect(wX, wY, wX + 7f, wY + 12f, paint)
                    }
                }
            }
        }

        // 5. Central Character or Focal Silhouette (Trenchcoat figure, detective, or solitary traveler)
        val figureCenterX = width * (0.35f + (abs(seed % 30) / 100f))
        val figureFootY = baseGroundY + 40f
        val figureHeadY = figureFootY - height * 0.28f

        // Dramatic backlight aura behind character
        paint.color = Color.argb(120, 255, 255, 255)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(figureCenterX, figureHeadY + 50f, 130f, paint)

        // Silhouette of Lone Noir Protagonist in Trench Coat & Fedora
        paint.color = Color.BLACK
        val bodyPath = Path()
        // Fedora Hat
        val hatY = figureHeadY - 10f
        bodyPath.moveTo(figureCenterX - 45f, hatY + 15f)
        bodyPath.lineTo(figureCenterX - 20f, hatY - 12f)
        bodyPath.lineTo(figureCenterX + 25f, hatY - 15f)
        bodyPath.lineTo(figureCenterX + 50f, hatY + 15f)
        bodyPath.close()

        // Head & Collar
        bodyPath.addCircle(figureCenterX, figureHeadY + 15f, 22f, Path.Direction.CW)

        // Coat Shoulders & Long Trenchcoat
        bodyPath.moveTo(figureCenterX - 65f, figureHeadY + 45f)
        bodyPath.lineTo(figureCenterX + 70f, figureHeadY + 45f)
        bodyPath.lineTo(figureCenterX + 95f, figureFootY)
        bodyPath.lineTo(figureCenterX - 90f, figureFootY)
        bodyPath.close()
        canvas.drawPath(bodyPath, paint)

        // Stark white ink edge highlights on coat (Frank Miller edge lighting)
        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawLine(figureCenterX - 65f, figureHeadY + 45f, figureCenterX - 90f, figureFootY, paint)
        canvas.drawLine(figureCenterX + 70f, figureHeadY + 45f, figureCenterX + 95f, figureFootY, paint)
        canvas.drawLine(figureCenterX - 45f, hatY + 15f, figureCenterX + 50f, hatY + 15f, paint)

        // 6. Signature Frank Miller Color Splash (Sin City Yellow or Crimson Red)
        // Sentiment/theme chooses splash:
        val accentColor = if (clean.contains("blut") || clean.contains("wut") || clean.contains("tod") ||
            clean.contains("liebe") || clean.contains("feuer") || clean.contains("herz") || clean.contains("krieg")
        ) {
            Color.rgb(229, 0, 0) // Deep Sin City Crimson Red
        } else {
            Color.rgb(255, 214, 0) // Signature Sin City Electric Yellow
        }

        paint.color = accentColor
        paint.style = Paint.Style.FILL
        // High impact graphic novel accent element (e.g., umbrella, glowing neon sign, tie, eyes, or car taillight)
        if (hasRain) {
            // Glowing vibrant umbrella over the silhouette
            val umbrellaPath = Path()
            umbrellaPath.moveTo(figureCenterX - 85f, figureHeadY - 10f)
            umbrellaPath.quadTo(figureCenterX, figureHeadY - 70f, figureCenterX + 85f, figureHeadY - 10f)
            umbrellaPath.close()
            canvas.drawPath(umbrellaPath, paint)
        } else {
            // Glowing graphic novel neon element or glowing scarf/coat lining
            val accentPath = Path()
            accentPath.moveTo(figureCenterX - 10f, figureHeadY + 40f)
            accentPath.lineTo(figureCenterX + 8f, figureHeadY + 40f)
            accentPath.lineTo(figureCenterX + 22f, figureHeadY + 140f)
            accentPath.lineTo(figureCenterX - 5f, figureHeadY + 140f)
            accentPath.close()
            canvas.drawPath(accentPath, paint)
        }

        // 7. Frank Miller Angular Rain / Ink Streaks
        val numStreaks = if (hasRain) 180 else 65
        paint.color = Color.argb(160, 255, 255, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        val rainAngle = (0.25f + random.nextFloat() * 0.35f)

        for (i in 0 until numStreaks) {
            val startX = random.nextFloat() * width
            val startY = random.nextFloat() * height
            val length = 35f + random.nextFloat() * 70f
            canvas.drawLine(startX, startY, startX - (length * rainAngle), startY + length, paint)
        }

        // 8. Ground Puddle Noir Reflections
        paint.color = Color.argb(90, 255, 255, 255)
        paint.style = Paint.Style.FILL
        val puddleCount = 4 + random.nextInt(4)
        for (p in 0 until puddleCount) {
            val pX = width * (0.15f + random.nextFloat() * 0.7f)
            val pY = baseGroundY + 15f + random.nextFloat() * (height - baseGroundY - 40f)
            val pW = 80f + random.nextFloat() * 140f
            val pH = 8f + random.nextFloat() * 18f
            canvas.drawOval(pX - pW / 2, pY - pH / 2, pX + pW / 2, pY + pH / 2, paint)
        }

        return bitmap
    }
}
