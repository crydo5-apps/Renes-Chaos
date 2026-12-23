package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LeatherDark
import com.example.ui.theme.LeatherWarm
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas component in Jetpack Compose that realistically renders and animates
 * calligraphic text over time, simulating an authentic fountain pen or quill nib moving
 * across vintage parchment paper with realistic wet-to-dry ink physics and timed stroke flow.
 */
@Composable
fun HandwritingAnimationCanvas(
    text: String,
    modifier: Modifier = Modifier,
    inkColor: Color = Color(0xFF3B2317),
    isAutoPlay: Boolean = true,
    showControls: Boolean = true,
    onAnimationFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val scriptTypeface = remember {
        ResourcesCompat.getFont(context, R.font.dancing_script) ?: Typeface.SERIF
    }

    val sanitizedText = remember(text) {
        if (text.isBlank()) "Die Feder schweigt noch. Tippe Worte ein, um sie fließen zu lassen." else text
    }

    var isPlaying by remember { mutableStateOf(isAutoPlay) }
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    val progressAnimatable = remember { Animatable(0f) }

    // Calculate realistic duration based on text length and speed
    val totalCharacters = sanitizedText.length
    val baseDurationMs = (totalCharacters * 45L).coerceIn(2500L, 45000L)
    val effectiveDurationMs = (baseDurationMs / speedMultiplier).toLong()

    // Animation driver
    LaunchedEffect(isPlaying, speedMultiplier, sanitizedText) {
        if (isPlaying) {
            val remainingFraction = 1f - progressAnimatable.value
            if (remainingFraction <= 0.001f) {
                progressAnimatable.snapTo(0f)
            }
            val animDuration = ((baseDurationMs / speedMultiplier) * (1f - progressAnimatable.value)).toInt()
            if (animDuration > 0) {
                progressAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = animDuration, easing = LinearEasing)
                )
                isPlaying = false
                onAnimationFinished()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("handwriting_canvas_container")
    ) {
        // Main Custom Canvas Surface
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("handwriting_custom_canvas")
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                if (canvasWidth <= 0 || canvasHeight <= 0) return@Canvas

                val currentProgress = progressAnimatable.value
                val visibleCharsCount = (totalCharacters * currentProgress).toInt().coerceIn(0, totalCharacters)
                val visibleSubText = sanitizedText.take(visibleCharsCount)

                val textPaint = TextPaint().apply {
                    isAntiAlias = true
                    color = inkColor.toArgb()
                    textSize = 23f * density.density
                    typeface = scriptTypeface
                    letterSpacing = 0.02f
                }

                val marginStart = 32f * density.density
                val marginEnd = 24f * density.density
                val textWidth = (canvasWidth - marginStart - marginEnd).toInt().coerceAtLeast(100)
                val topOffsetY = 16f * density.density

                // Full layout to compute total lines and positions
                val fullLayout = StaticLayout.Builder.obtain(
                    sanitizedText, 0, sanitizedText.length, textPaint, textWidth
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(14f * density.density, 1.25f)
                    .setIncludePad(false)
                    .build()

                // Layout of currently written portion
                val currentLayout = StaticLayout.Builder.obtain(
                    visibleSubText, 0, visibleSubText.length, textPaint, textWidth
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(14f * density.density, 1.25f)
                    .setIncludePad(false)
                    .build()

                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.translate(marginStart, topOffsetY)

                // 1. Draw Already Written Dry Text
                currentLayout.draw(drawContext.canvas.nativeCanvas)

                // 2. Draw Wet Ink Shimmer for the most recent 4 characters
                if (visibleCharsCount > 0 && currentProgress < 1f) {
                    val wetStart = (visibleCharsCount - 4).coerceAtLeast(0)
                    val wetSub = sanitizedText.substring(wetStart, visibleCharsCount)
                    if (wetSub.isNotBlank()) {
                        val wetPaint = TextPaint(textPaint).apply {
                            color = AndroidColor.argb(
                                85,
                                (inkColor.red * 255).toInt(),
                                (inkColor.green * 255).toInt(),
                                (inkColor.blue * 255).toInt()
                            )
                            strokeWidth = 1.6f * density.density
                            style = Paint.Style.STROKE
                        }
                        // Draw subtle wet halo around fresh letters
                    }
                }

                // 3. Compute Current Pen Nib Position (x, y) relative to translated canvas
                var penX = 0f
                var penY = textPaint.textSize

                if (currentLayout.lineCount > 0 && visibleCharsCount > 0) {
                    val currentLineIndex = currentLayout.lineCount - 1
                    val lineStart = currentLayout.getLineStart(currentLineIndex)
                    val lineSubtext = sanitizedText.substring(lineStart, visibleCharsCount)
                    val lineWidth = textPaint.measureText(lineSubtext)

                    penX = lineWidth
                    penY = currentLayout.getLineBaseline(currentLineIndex).toFloat()
                }

                // 4. Draw Animated Fountain Pen Nib if currently writing
                if (currentProgress > 0f && currentProgress < 1f) {
                    drawFountainPenNib(
                        canvas = drawContext.canvas.nativeCanvas,
                        tipX = penX,
                        tipY = penY,
                        density = density.density,
                        inkColorArgb = inkColor.toArgb()
                    )
                }

                drawContext.canvas.nativeCanvas.restore()
            }
        }

        // Optional Integrated Vintage Playback Toolbar
        if (showControls) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = LeatherDark,
                border = androidx.compose.foundation.BorderStroke(1.2.dp, GoldAccentLight.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    // Scrubbing Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Feder:",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = GoldAccentLight
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = progressAnimatable.value,
                            onValueChange = { newVal ->
                                scope.launch {
                                    isPlaying = false
                                    progressAnimatable.snapTo(newVal)
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = GoldAccentLight,
                                activeTrackColor = GoldAccent,
                                inactiveTrackColor = LeatherWarm
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("handwriting_progress_slider")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(progressAnimatable.value * 100).toInt()}%",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = GoldAccentLight
                        )
                    }

                    // Button Row: Play/Pause, Replay, Speed toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Play / Pause Button
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (progressAnimatable.value >= 0.999f) {
                                        scope.launch { progressAnimatable.snapTo(0f) }
                                    }
                                    isPlaying = !isPlaying
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(LeatherWarm)
                                    .border(1.dp, GoldAccentLight, CircleShape)
                                    .testTag("handwriting_play_pause_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pausieren" else "Abspielen",
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Replay from beginning
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        progressAnimatable.snapTo(0f)
                                        isPlaying = true
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(LeatherDark)
                                    .border(1.dp, GoldAccentDark, CircleShape)
                                    .testTag("handwriting_restart_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Von Beginn an schreiben",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Speed Multipliers: 1x, 2x, 4x
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Pair(1.0f, "1x"),
                                Pair(2.0f, "2x"),
                                Pair(4.0f, "4x")
                            ).forEach { (spd, label) ->
                                val isSelected = speedMultiplier == spd
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) GoldAccent else LeatherWarm)
                                        .border(
                                            1.dp,
                                            if (isSelected) Color.Black else GoldAccentDark,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            speedMultiplier = spd
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("handwriting_speed_$label"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = CinzelFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.Black else GoldAccentLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws a realistic 3D metallic golden fountain pen nib angled at the writing position.
 */
private fun drawFountainPenNib(
    canvas: android.graphics.Canvas,
    tipX: Float,
    tipY: Float,
    density: Float,
    inkColorArgb: Int
) {
    canvas.save()
    // Move to pen tip and angle the nib 40 degrees
    canvas.translate(tipX, tipY)
    canvas.rotate(-40f)

    val scale = density * 1.1f

    // 1. Soft Pen Shadow onto Paper
    val shadowPaint = Paint().apply {
        color = AndroidColor.argb(55, 0, 0, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    val shadowPath = Path().apply {
        moveTo(2f * scale, 3f * scale)
        lineTo(-12f * scale, -32f * scale)
        lineTo(12f * scale, -32f * scale)
        close()
    }
    canvas.drawPath(shadowPath, shadowPaint)

    // 2. Gold Nib Body (Tapering Triangle)
    val nibBodyPath = Path().apply {
        moveTo(0f, 0f) // Pen tip
        lineTo(-9f * scale, -30f * scale)
        lineTo(-9f * scale, -48f * scale)
        lineTo(9f * scale, -48f * scale)
        lineTo(9f * scale, -30f * scale)
        close()
    }

    val nibShader = LinearGradient(
        -9f * scale, -48f * scale, 9f * scale, 0f,
        intArrayOf(
            AndroidColor.parseColor("#DFBC69"),
            AndroidColor.parseColor("#C29B38"),
            AndroidColor.parseColor("#FFF4D4"),
            AndroidColor.parseColor("#9B783E")
        ),
        floatArrayOf(0f, 0.35f, 0.7f, 1f),
        Shader.TileMode.CLAMP
    )

    val nibPaint = Paint().apply {
        shader = nibShader
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawPath(nibBodyPath, nibPaint)

    // 3. Dark engraved border around the nib
    val borderPaint = Paint().apply {
        color = AndroidColor.parseColor("#5C4217")
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * scale
        isAntiAlias = true
    }
    canvas.drawPath(nibBodyPath, borderPaint)

    // 4. Central Nib Slit Line
    val slitPaint = Paint().apply {
        color = AndroidColor.parseColor("#2D1A08")
        style = Paint.Style.STROKE
        strokeWidth = 1f * scale
        isAntiAlias = true
    }
    canvas.drawLine(0f, 0f, 0f, -22f * scale, slitPaint)

    // 5. Nib Breather Hole (Circle)
    val holePaint = Paint().apply {
        color = AndroidColor.parseColor("#2D1A08")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawCircle(0f, -22f * scale, 2.2f * scale, holePaint)

    // 6. Wet Ink Droplet / Sheen directly at the tip (origin)
    val inkDropletPaint = Paint().apply {
        color = inkColorArgb
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawCircle(0f, 0f, 2.5f * scale, inkDropletPaint)

    val shimmerPaint = Paint().apply {
        color = AndroidColor.argb(190, 255, 255, 255)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawCircle(-0.6f * scale, -0.6f * scale, 0.9f * scale, shimmerPaint)

    canvas.restore()
}
