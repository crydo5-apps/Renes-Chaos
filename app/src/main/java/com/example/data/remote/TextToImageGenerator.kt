package com.example.data.remote

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Generates unique Frank Miller "Sin City" Noir comic illustrations directly from user-selected
 * diary sentences using AI Text-to-Image synthesis.
 */
class TextToImageGenerator(private val geminiClient: GeminiClient) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Generates a completely new image where the user's sentence serves as the primary prompt.
     */
    suspend fun generateImageFromSentence(
        sentence: String,
        motifTitle: String = ""
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        val cleanSentence = sentence.trim().removeSurrounding("\"").removeSurrounding("„", "“")
        if (cleanSentence.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Der Satz darf nicht leer sein."))
        }

        // 1. Try Gemini Text-to-Image first if a paid/valid Gemini API key is configured
        if (geminiClient.hasValidApiKey()) {
            val geminiPrompt = buildDetailedPrompt(cleanSentence, motifTitle)
            val geminiResult = geminiClient.generateSinCityImage(geminiPrompt)
            geminiResult.onSuccess { bytes ->
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if (bmp != null) {
                    return@withContext Result.success(bmp)
                }
            }
        }

        // 2. Direct On-Demand AI Text-to-Image Generation using the exact sentence as prompt
        val imagePrompt = buildDetailedPrompt(cleanSentence, motifTitle)
        val encodedPrompt = try {
            URLEncoder.encode(imagePrompt, "UTF-8")
        } catch (_: Exception) {
            cleanSentence
        }

        // Unique deterministic seed per sentence content so every sentence gets a unique composition
        val seed = (cleanSentence.hashCode().toLong() and 0x7FFFFFFF).coerceAtLeast(1L)
        val url = "https://image.pollinations.ai/prompt/$encodedPrompt?width=640&height=1136&nologo=true&seed=$seed"

        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Android; Mobile; rv:109.0) Gecko/119.0 Firefox/119.0")
                .build()

            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val bytes = response.body?.bytes()
                if (bytes != null) {
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bitmap != null) {
                        return@withContext Result.success(bitmap)
                    }
                }
            }
        } catch (_: Exception) {
            // Proceed to procedural dynamic synthesizer
        }

        // 3. Generative Canvas Synthesizer: Synthesizes a completely new Frank Miller comic plate
        // directly from the sentence semantics, keywords, and seed (never picking static templates)
        try {
            val proceduralBmp = com.example.domain.SinCityProceduralArtSynthesizer.synthesizeArtFromSentence(cleanSentence)
            Result.success(proceduralBmp)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildDetailedPrompt(sentence: String, motifTitle: String): String {
        val motifHint = if (motifTitle.isNotBlank()) " Thematic atmosphere: $motifTitle." else ""
        return "Frank Miller Sin City comic style high contrast black and white graphic novel art. Extreme high-contrast stark black and white ink drawing, deep ink shadows, razor sharp white highlights, dramatic splashes of Sin City yellow (#FFD600) and crimson red (#E50000). Visualizing scene: $sentence.$motifHint Pure visual storytelling, comic illustration, no written words, no speech bubbles."
    }
}
