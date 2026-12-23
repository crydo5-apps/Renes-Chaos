package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withClip
import androidx.core.graphics.withTranslation
import com.example.R
import com.example.domain.SinCityMotif
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Renders high-resolution Frank Miller "Sin City" Noir graphic novel pages
 * using authentic dark comic book artwork assets (or custom Gemini AI illustrations)
 * combined with the iconic yellow Frank Miller narrative caption box (#FFD600).
 */
object SinCityNoirRenderer {

    private val COLOR_SIN_YELLOW = "#FFD600".toColorInt()
    private val COLOR_SIN_RED = "#E50914".toColorInt()
    private val COLOR_STARK_WHITE = "#F8F8F8".toColorInt()
    private val COLOR_SILVER_GREY = "#B0B5BC".toColorInt()

    /**
     * Renders a complete Sin City Noir book page into a Bitmap (for local storage or sharing).
     */
    fun renderPageBitmap(
        context: Context,
        width: Int = 900,
        height: Int = 1260,
        sentence: String,
        motif: SinCityMotif,
        oddPageNumber: Int,
        chapterTitle: String,
        aiBitmap: Bitmap? = null
    ): Bitmap {
        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cinzel = ResourcesCompat.getFont(context, R.font.cinzel) ?: Typeface.SERIF
        val artworkBitmap = aiBitmap ?: loadMotifArtworkBitmap(context, motif)

        drawSinCityPageOnCanvas(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            sentence = sentence,
            motif = motif,
            oddPageNumber = oddPageNumber,
            chapterTitle = chapterTitle,
            cinzel = cinzel,
            artworkBitmap = artworkBitmap
        )
        return bitmap
    }

    /**
     * Loads the high-resolution Sin City Noir illustration resource for the given motif.
     */
    fun loadMotifArtworkBitmap(context: Context, motif: SinCityMotif): Bitmap? {
        return try {
            BitmapFactory.decodeResource(context.resources, motif.drawableRes)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Saves an AI-generated Sin City Bitmap to internal storage (`sincity_ai_v2` directory).
     */
    fun saveAiBitmapToInternalStorage(
        context: Context,
        pageId: Long,
        bitmap: Bitmap
    ): String {
        val dir = File(context.filesDir, "sincity_ai_v2").apply { mkdirs() }
        val file = File(dir, "sincity_ai_page_${pageId}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return file.absolutePath
    }

    /**
     * Loads a previously saved custom AI Bitmap. Ignores legacy procedural paths.
     */
    fun loadBitmapFromPath(path: String): Bitmap? {
        if (path.isBlank() || !path.contains("sincity_ai_v2")) return null
        val file = File(path)
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Draws the full Sin City Noir graphic novel page onto a Canvas (for PDF export or Bitmap).
     */
    fun drawSinCityPageOnCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        sentence: String,
        motif: SinCityMotif,
        oddPageNumber: Int,
        chapterTitle: String,
        cinzel: Typeface = Typeface.SERIF,
        artworkBitmap: Bitmap? = null
    ) {
        val scale = width / 600f

        // 1. Pitch-black Noir page background
        val bgPaint = Paint().apply {
            color = "#050508".toColorInt()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        val margin = 20f * scale
        val panelRect = RectF(margin, margin, width - margin, height - margin)
        val artTop = margin + 52f * scale
        val artBottom = height - margin - 42f * scale
        val artRect = RectF(margin + 6f * scale, artTop, width - margin - 6f * scale, artBottom)

        // 2. Draw High-Resolution Sin City Artwork (Center-Cropped, never stretched)
        canvas.withClip(artRect) {
            if (artworkBitmap != null) {
                drawCenterCropBitmap(this, artworkBitmap, artRect)
            }

            // Deep Noir atmospheric top & bottom shadow vignette
            val topVignette = Paint().apply {
                shader = LinearGradient(
                    artRect.left, artRect.top, artRect.left, artRect.top + 90f * scale,
                    Color.argb(190, 0, 0, 0),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            drawRect(artRect.left, artRect.top, artRect.right, artRect.top + 90f * scale, topVignette)

            val bottomVignette = Paint().apply {
                shader = LinearGradient(
                    artRect.left, artRect.bottom - 160f * scale, artRect.left, artRect.bottom,
                    Color.TRANSPARENT,
                    Color.argb(230, 0, 0, 0),
                    Shader.TileMode.CLAMP
                )
            }
            drawRect(artRect.left, artRect.bottom - 160f * scale, artRect.right, artRect.bottom, bottomVignette)
        }

        // 3. Stark White Graphic Novel Panel Borders
        val outerFramePaint = Paint().apply {
            color = COLOR_STARK_WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2.2f * scale
            isAntiAlias = true
        }
        canvas.drawRect(panelRect, outerFramePaint)
        canvas.drawRect(artRect, outerFramePaint)

        // 4. Top Header Bar
        drawTopNoirHeader(canvas, width, margin, motif, chapterTitle, cinzel, scale)

        // 5. Yellow Frank Miller Comic Caption Box containing the Key Sentence
        drawFrankMillerCaptionBox(canvas, artRect, sentence, cinzel, scale)

        // 6. Bottom Odd Page Footer
        drawBottomNoirFooter(canvas, width, artBottom, oddPageNumber, motif, cinzel, scale)
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bitmap: Bitmap, targetRect: RectF) {
        val bmpWidth = bitmap.width.toFloat()
        val bmpHeight = bitmap.height.toFloat()
        val targetWidth = targetRect.width()
        val targetHeight = targetRect.height()

        val scale = max(targetWidth / bmpWidth, targetHeight / bmpHeight)
        val scaledWidth = bmpWidth * scale
        val scaledHeight = bmpHeight * scale

        val left = targetRect.left + (targetWidth - scaledWidth) / 2f
        val top = targetRect.top + (targetHeight - scaledHeight) / 2f
        val dstRect = RectF(left, top, left + scaledWidth, top + scaledHeight)

        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(bitmap, null, dstRect, paint)
    }

    private fun drawTopNoirHeader(
        canvas: Canvas,
        width: Float,
        margin: Float,
        motif: SinCityMotif,
        chapterTitle: String,
        cinzel: Typeface,
        s: Float
    ) {
        val titlePaint = Paint().apply {
            color = COLOR_SIN_YELLOW
            typeface = cinzel
            textSize = 11f * s
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
            isAntiAlias = true
        }
        canvas.drawText("SIN CITY NOIR · ${motif.title}", margin + 8f * s, margin + 21f * s, titlePaint)

        val subPaint = Paint().apply {
            color = COLOR_SILVER_GREY
            typeface = cinzel
            textSize = 9f * s
            textAlign = Paint.Align.LEFT
            isAntiAlias = true
        }
        canvas.drawText(
            "${motif.subtitle}  |  ${chapterTitle.take(36)}",
            margin + 8f * s,
            margin + 39f * s,
            subPaint
        )

        val badgeRect = RectF(width - margin - 106f * s, margin + 10f * s, width - margin - 8f * s, margin + 30f * s)
        canvas.drawRect(badgeRect, Paint().apply { color = COLOR_SIN_RED })
        val badgeTextPaint = Paint().apply {
            color = COLOR_STARK_WHITE
            typeface = cinzel
            textSize = 8f * s
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("SIN CITY NOIR", badgeRect.centerX(), badgeRect.centerY() + 3f * s, badgeTextPaint)
    }

    private fun drawFrankMillerCaptionBox(
        canvas: Canvas,
        artRect: RectF,
        sentence: String,
        cinzel: Typeface,
        s: Float
    ) {
        val displaySentence = "„${sentence.trim().removeSurrounding("\"").removeSurrounding("„", "“")}“"
        val boxMarginH = 18f * s
        val boxWidth = artRect.width() - boxMarginH * 2

        val textPaint = TextPaint().apply {
            color = Color.BLACK
            typeface = cinzel
            textSize = 13f * s
            isFakeBoldText = true
            isAntiAlias = true
        }

        val innerTextWidth = (boxWidth - 28f * s).toInt().coerceAtLeast(100)
        val staticLayout = StaticLayout.Builder.obtain(
            displaySentence, 0, displaySentence.length, textPaint, innerTextWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f * s, 1.15f)
            .setIncludePad(false)
            .build()

        val boxHeight = (staticLayout.height + 24f * s).coerceAtLeast(48f * s)
        val boxBottom = artRect.bottom - 16f * s
        val boxTop = boxBottom - boxHeight
        val boxRect = RectF(artRect.left + boxMarginH, boxTop, artRect.right - boxMarginH, boxBottom)

        val shadowRect = RectF(boxRect.left + 6f * s, boxRect.top + 6f * s, boxRect.right + 6f * s, boxRect.bottom + 6f * s)
        canvas.drawRect(shadowRect, Paint().apply { color = Color.BLACK })

        canvas.drawRect(boxRect, Paint().apply { color = COLOR_SIN_YELLOW })

        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 2.8f * s
            isAntiAlias = true
        }
        canvas.drawRect(boxRect, borderPaint)

        val innerBorderRect = RectF(
            boxRect.left + 4f * s,
            boxRect.top + 4f * s,
            boxRect.right - 4f * s,
            boxRect.bottom - 4f * s
        )
        canvas.drawRect(innerBorderRect, Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1f * s
        })

        canvas.withTranslation(boxRect.left + 14f * s, boxRect.top + 12f * s) {
            staticLayout.draw(this)
        }
    }

    private fun drawBottomNoirFooter(
        canvas: Canvas,
        width: Float,
        artBottom: Float,
        oddPageNumber: Int,
        motif: SinCityMotif,
        cinzel: Typeface,
        s: Float
    ) {
        val footerY = artBottom + 26f * s
        val footerPaint = Paint().apply {
            color = COLOR_STARK_WHITE
            typeface = cinzel
            textSize = 9.5f * s
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(
            "— UNGERADE BILDSEITE $oddPageNumber · ${motif.title} —",
            width / 2f,
            footerY,
            footerPaint
        )
    }
}
