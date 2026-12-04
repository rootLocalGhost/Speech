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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dynamic Material You + Material 3 Expressive speech mark.
 *
 * Always derives its palette from [MaterialTheme.colorScheme] (which reflects
 * Android 12+ system dynamic colors when enabled), never static hardcoded colors.
 */
@Composable
fun SpeechLogo(
    modifier: Modifier = Modifier,
    drawBackground: Boolean = true,
    animated: Boolean = false,
    bubbleProgress: Float = 1f,
    waveProgress: Float = 1f
) {
    val colorScheme = MaterialTheme.colorScheme

    val containerColor = colorScheme.primaryContainer
    val markColor = colorScheme.primary
    val waveColor = if (drawBackground) colorScheme.primaryContainer else colorScheme.surface
    val ringColor = colorScheme.primary.copy(alpha = 0.22f)

    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "speech_logo_resonance")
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

        if (bubbleProgress > 0.01f) {
            val progress = bubbleProgress.coerceIn(0f, 1.15f)
            drawRoundRect(
                color = markColor,
                topLeft = Offset(22f * s, 20f * s),
                size = Size(64f * s * progress, 52f * s * progress),
                cornerRadius = CornerRadius(18f * s * progress, 18f * s * progress)
            )
            val tail = Path().apply {
                moveTo(36f * s, 68f * s)
                lineTo(34f * s, 84f * s)
                lineTo(54f * s, 68f * s)
                close()
            }
            drawPath(tail, markColor)

            val waveAmount = waveProgress.coerceIn(0f, 1f)
            val bars = listOf(38f to 16f, 54f to 28f, 70f to 16f)
            bars.forEachIndexed { index, (x, height) ->
                val pulse = if (animated) 1f + sin(phase - index * 0.8f) * 0.14f else 1f
                val barHeight = height * waveAmount * pulse
                drawRoundRect(
                    color = waveColor,
                    topLeft = Offset((x - 3f) * s, (46f - barHeight / 2f) * s),
                    size = Size(6f * s, barHeight * s),
                    cornerRadius = CornerRadius(3f * s, 3f * s)
                )
            }
        }
    }
}
