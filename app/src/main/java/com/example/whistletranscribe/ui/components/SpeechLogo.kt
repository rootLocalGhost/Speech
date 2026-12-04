package com.example.whistletranscribe.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/**
 * High-fidelity Speech Logo composable.
 *
 * Renders the exact Speech SVG vector (red gradient background squircle, white border highlight,
 * white microphone capsule & stand, and 4 soundwave bars).
 *
 * Soundwave bars can be animated smoothly from center (scaleY) via [waveProgress] as well as
 * continuous resonance pulsing via [animated].
 */
@Composable
fun SpeechLogo(
    modifier: Modifier = Modifier,
    drawBackground: Boolean = true,
    animated: Boolean = false,
    waveProgress: Float = 1f
) {
    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "speech_logo_resonance")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "resonance_phase"
        )
        value
    } else {
        0f
    }

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val s = size.minDimension / 512f

        // 1. Red Gradient Background Squircle
        if (drawBackground) {
            val bgGradient = Brush.linearGradient(
                colors = listOf(Color(0xFFFF3B30), Color(0xFFD90429)),
                start = Offset(0f, 0f),
                end = Offset(512f * s, 512f * s)
            )
            drawRoundRect(
                brush = bgGradient,
                topLeft = Offset(24f * s, 24f * s),
                size = Size(464f * s, 464f * s),
                cornerRadius = CornerRadius(112f * s, 112f * s)
            )

            // Inner Border Highlight
            drawRoundRect(
                color = Color.White.copy(alpha = 0.2f),
                topLeft = Offset(28f * s, 28f * s),
                size = Size(456f * s, 456f * s),
                cornerRadius = CornerRadius(108f * s, 108f * s),
                style = Stroke(width = 4f * s)
            )
        }

        // 2. Foreground Microphone Gradient
        val fgGradient = Brush.linearGradient(
            colors = listOf(Color.White, Color(0xFFFFE5E5)),
            start = Offset(0f, 0f),
            end = Offset(0f, 512f * s)
        )

        // 3. Center Microphone Capsule
        drawRoundRect(
            brush = fgGradient,
            topLeft = Offset(224f * s, 128f * s),
            size = Size(64f * s, 172f * s),
            cornerRadius = CornerRadius(32f * s, 32f * s)
        )

        // 4. Microphone Stand (Cradle U-Arc, Stem, Base)
        val arcRect = Rect(192f * s, 192f * s, 320f * s, 320f * s)
        val uArcPath = Path().apply {
            arcTo(rect = arcRect, startAngleDegrees = 0f, sweepAngleDegrees = 180f, forceMoveTo = true)
        }
        drawPath(
            path = uArcPath,
            brush = fgGradient,
            style = Stroke(width = 24f * s, cap = StrokeCap.Round)
        )

        // Stem
        drawLine(
            brush = fgGradient,
            start = Offset(256f * s, 320f * s),
            end = Offset(256f * s, 376f * s),
            strokeWidth = 24f * s,
            cap = StrokeCap.Round
        )

        // Base
        drawLine(
            brush = fgGradient,
            start = Offset(212f * s, 376f * s),
            end = Offset(300f * s, 376f * s),
            strokeWidth = 24f * s,
            cap = StrokeCap.Round
        )

        // 5. Four Outer Soundwave Bars (scaling from center Y = 256)
        data class SoundwaveBar(val x: Float, val fullHeight: Float, val opacity: Float)
        val bars = listOf(
            SoundwaveBar(116f, 80f, 0.7f),  // Outer-left
            SoundwaveBar(168f, 160f, 0.9f), // Inner-left
            SoundwaveBar(316f, 160f, 0.9f), // Inner-right
            SoundwaveBar(368f, 80f, 0.7f)   // Outer-right
        )

        val progress = waveProgress.coerceIn(0f, 1f)

        bars.forEachIndexed { index, bar ->
            val pulse = if (animated) 1f + 0.16f * sin(phase - index * 0.9f) else 1f
            val currentHeight = bar.fullHeight * progress * pulse
            if (currentHeight > 0.1f) {
                val topY = 256f - (currentHeight / 2f)
                val rx = minOf(14f, currentHeight / 2f)
                drawRoundRect(
                    brush = fgGradient,
                    topLeft = Offset(bar.x * s, topY * s),
                    size = Size(28f * s, currentHeight * s),
                    cornerRadius = CornerRadius(rx * s, rx * s),
                    alpha = bar.opacity
                )
            }
        }
    }
}
