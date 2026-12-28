package com.rootlocalghost.speech.ui.components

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

private val LogoBgTop = Color(0xFF1F2918)
private val LogoBgBottom = Color(0xFF0D110A)
private val LogoLimeTop = Color(0xFFD2FF66)
private val LogoLimeBottom = Color(0xFFB8F229)

/** Draws the signature lime microphone mark with optional soundwave animation. */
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
                animation = tween(durationMillis = 2200, easing = LinearEasing),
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

        if (drawBackground) {
            val bgGradient = Brush.linearGradient(
                colors = listOf(LogoBgTop, LogoBgBottom),
                start = Offset(0f, 0f),
                end = Offset(512f * s, 512f * s)
            )
            drawRoundRect(
                brush = bgGradient,
                topLeft = Offset(24f * s, 24f * s),
                size = Size(464f * s, 464f * s),
                cornerRadius = CornerRadius(112f * s, 112f * s)
            )

            drawRoundRect(
                color = LogoLimeTop.copy(alpha = 0.28f),
                topLeft = Offset(28f * s, 28f * s),
                size = Size(456f * s, 456f * s),
                cornerRadius = CornerRadius(108f * s, 108f * s),
                style = Stroke(width = 4f * s)
            )
        }

        val limeGradient = Brush.linearGradient(
            colors = listOf(LogoLimeTop, LogoLimeBottom),
            start = Offset(0f, 0f),
            end = Offset(0f, 512f * s)
        )

        drawRoundRect(
            brush = limeGradient,
            topLeft = Offset(224f * s, 128f * s),
            size = Size(64f * s, 172f * s),
            cornerRadius = CornerRadius(32f * s, 32f * s)
        )

        val arcRect = Rect(192f * s, 192f * s, 320f * s, 320f * s)
        val uArcPath = Path().apply {
            arcTo(rect = arcRect, startAngleDegrees = 0f, sweepAngleDegrees = 180f, forceMoveTo = true)
        }
        drawPath(
            path = uArcPath,
            brush = limeGradient,
            style = Stroke(width = 24f * s, cap = StrokeCap.Round)
        )

        drawLine(
            brush = limeGradient,
            start = Offset(256f * s, 320f * s),
            end = Offset(256f * s, 376f * s),
            strokeWidth = 24f * s,
            cap = StrokeCap.Round
        )

        drawLine(
            brush = limeGradient,
            start = Offset(212f * s, 376f * s),
            end = Offset(300f * s, 376f * s),
            strokeWidth = 24f * s,
            cap = StrokeCap.Round
        )

        data class SoundwaveBar(val x: Float, val fullHeight: Float, val opacity: Float)
        val bars = listOf(
            SoundwaveBar(116f, 80f, 0.65f),
            SoundwaveBar(168f, 160f, 0.88f),
            SoundwaveBar(316f, 160f, 0.88f),
            SoundwaveBar(368f, 80f, 0.65f)
        )

        val progress = waveProgress.coerceIn(0f, 1f)

        bars.forEachIndexed { index, bar ->
            val pulse = if (animated) 1f + 0.16f * sin(phase - index * 0.9f) else 1f
            val currentHeight = bar.fullHeight * progress * pulse
            if (currentHeight > 0.1f) {
                val topY = 256f - (currentHeight / 2f)
                val rx = minOf(14f, currentHeight / 2f)
                drawRoundRect(
                    brush = limeGradient,
                    topLeft = Offset(bar.x * s, topY * s),
                    size = Size(28f * s, currentHeight * s),
                    cornerRadius = CornerRadius(rx * s, rx * s),
                    alpha = bar.opacity
                )
            }
        }
    }
}
