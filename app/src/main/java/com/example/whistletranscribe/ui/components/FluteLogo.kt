package com.example.whistletranscribe.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dynamic Material You + Material 3 Expressive Harmonic Flute Mark.
 *
 * Always derives its palette from [MaterialTheme.colorScheme] (which reflects
 * Android 12+ system dynamic colors when enabled), never static hardcoded colors.
 */
@Composable
fun FluteLogo(
    modifier: Modifier = Modifier,
    drawBackground: Boolean = true,
    animated: Boolean = false,
    stemProgress: Float = 1f,
    topArmProgress: Float = 1f,
    midArmProgress: Float = 1f,
    dotProgress: Float = 1f
) {
    val colorScheme = MaterialTheme.colorScheme

    val containerColor = colorScheme.primaryContainer
    val stemColor = colorScheme.primary
    val topArmColor = colorScheme.tertiary
    val midArmColor = colorScheme.secondary
    val holeColor = if (drawBackground) colorScheme.primaryContainer else colorScheme.surface
    val ringColor = colorScheme.primary.copy(alpha = 0.22f)

    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "flute_logo_resonance")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "resonance_phase"
        )
        value
    } else {
        0f
    }

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val s = size.minDimension / 108f

        if (drawBackground) {
            drawRoundRect(
                color = containerColor,
                topLeft = Offset(4f * s, 4f * s),
                size = Size(100f * s, 100f * s),
                cornerRadius = CornerRadius(28f * s, 28f * s)
            )

            if (animated) {
                val ringRadius = (42f + sin(phase) * 2.5f) * s
                drawCircle(
                    color = ringColor,
                    radius = ringRadius,
                    center = Offset(54f * s, 54f * s),
                    style = Stroke(width = 1.5f * s)
                )
            }
        }

        // 1. Main resonant flute body (vertical capsule with 3 tone holes)
        if (stemProgress > 0.01f) {
            val fullHeight = 68f * s
            val currentHeight = fullHeight * stemProgress.coerceIn(0f, 1.15f)
            val topY = 54f * s - currentHeight / 2f
            drawRoundRect(
                color = stemColor,
                topLeft = Offset(34f * s, topY),
                size = Size(12f * s, currentHeight),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )

            // Tone holes appear once stem has grown
            val holeScale = ((stemProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
            if (holeScale > 0f) {
                val holeYs = listOf(36f, 54f, 72f)
                holeYs.forEachIndexed { idx, cy ->
                    val waveBoost = if (animated) {
                        1f + sin(phase - idx * 0.9f) * 0.14f
                    } else {
                        1f
                    }
                    drawCircle(
                        color = holeColor,
                        radius = 2.6f * s * holeScale * waveBoost,
                        center = Offset(40f * s, cy * s)
                    )
                }
            }
        }

        // 2. Upper harmonic pipe
        if (topArmProgress > 0.01f) {
            val width = 24f * s * topArmProgress.coerceIn(0f, 1.15f)
            drawRoundRect(
                color = topArmColor,
                topLeft = Offset(52f * s, 20f * s),
                size = Size(width, 12f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
        }

        // 3. Middle harmonic pipe
        if (midArmProgress > 0.01f) {
            val width = 18f * s * midArmProgress.coerceIn(0f, 1.15f)
            drawRoundRect(
                color = midArmColor,
                topLeft = Offset(52f * s, 42f * s),
                size = Size(width, 12f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
        }

        // 4. Resonant acoustic node dot
        if (dotProgress > 0.01f) {
            val pulse = if (animated) 1f + sin(phase + 1.2f) * 0.16f else 1f
            drawCircle(
                color = stemColor,
                radius = 6f * s * dotProgress.coerceIn(0f, 1.25f) * pulse,
                center = Offset(58f * s, 69f * s)
            )
        }
    }
}
