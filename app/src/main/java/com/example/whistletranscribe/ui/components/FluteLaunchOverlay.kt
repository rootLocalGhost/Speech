package com.example.whistletranscribe.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen Material 3 Expressive app launch animation.
 *
 * Uses [MaterialTheme.colorScheme] (system dynamic colors on Android 12+)
 * and [MaterialTheme.motionScheme] expressive springs for a modern, unhurried
 * acoustic resonance reveal.
 */
@Composable
fun FluteLaunchOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    var visible by remember { mutableStateOf(true) }

    val containerScale = remember { Animatable(0.72f) }
    val containerRadius = remember { Animatable(68f) }
    val stemProgress = remember { Animatable(0f) }
    val topArmProgress = remember { Animatable(0f) }
    val midArmProgress = remember { Animatable(0f) }
    val dotProgress = remember { Animatable(0f) }

    val ripple1 = remember { Animatable(0f) }
    val ripple2 = remember { Animatable(0f) }
    val ripple3 = remember { Animatable(0f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(24f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val spatialSpring = motionScheme.defaultSpatialSpec<Float>()
        val fastSpatialSpring = motionScheme.fastSpatialSpec<Float>()
        val effectsSpec = motionScheme.defaultEffectsSpec<Float>()

        // Phase 1: Container & concentric acoustic ripples
        launch { containerScale.animateTo(1f, spatialSpring) }
        launch { containerRadius.animateTo(36f, spatialSpring) }

        launch {
            ripple1.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            ripple2.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        }
        launch {
            delay(360)
            ripple3.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        }

        // Phase 2: Staggered Harmonic Flute assembly
        launch {
            delay(120)
            stemProgress.animateTo(1f, spatialSpring)
        }
        launch {
            delay(280)
            topArmProgress.animateTo(1f, spatialSpring)
        }
        launch {
            delay(400)
            midArmProgress.animateTo(1f, spatialSpring)
        }
        launch {
            delay(520)
            dotProgress.animateTo(1f, fastSpatialSpring)
        }

        // Phase 3: Wordmark & NPU badge reveal
        launch {
            delay(760)
            launch { titleAlpha.animateTo(1f, effectsSpec) }
            launch { titleOffsetY.animateTo(0f, spatialSpring) }
        }
        launch {
            delay(1050)
            badgeAlpha.animateTo(1f, effectsSpec)
        }

        // Hold for a clean breath, then exit smoothly
        delay(2350)
        visible = false
        delay(420)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = motionScheme.defaultEffectsSpec()) +
            scaleOut(targetScale = 1.04f, animationSpec = motionScheme.defaultSpatialSpec()),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            // Dynamic concentric acoustic ripples matching system palette
            Canvas(modifier = Modifier.size(340.dp)) {
                val maxR = size.minDimension / 2f
                listOf(
                    ripple1.value to colorScheme.primary,
                    ripple2.value to colorScheme.tertiary,
                    ripple3.value to colorScheme.secondary
                ).forEach { (progress, ringColor) ->
                    if (progress > 0f && progress < 1f) {
                        val radius = (54.dp.toPx()) + (maxR - 54.dp.toPx()) * progress
                        val alpha = (1f - progress) * 0.28f
                        drawCircle(
                            color = ringColor.copy(alpha = alpha),
                            radius = radius,
                            style = Stroke(width = (2.dp.toPx()) * (1f - progress * 0.5f))
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(containerRadius.value.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            scaleX = containerScale.value
                            scaleY = containerScale.value
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FluteLogo(
                            modifier = Modifier.size(128.dp),
                            drawBackground = false,
                            animated = false,
                            stemProgress = stemProgress.value,
                            topArmProgress = topArmProgress.value,
                            midArmProgress = midArmProgress.value,
                            dotProgress = dotProgress.value
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleOffsetY.value
                    }
                ) {
                    Text(
                        text = "Flute",
                        style = MaterialTheme.typography.displaySmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "On-Device Voice Intelligence",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.tertiaryContainer,
                    contentColor = colorScheme.onTertiaryContainer,
                    modifier = Modifier.alpha(badgeAlpha.value)
                ) {
                    Text(
                        text = "NPU Accelerated",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
