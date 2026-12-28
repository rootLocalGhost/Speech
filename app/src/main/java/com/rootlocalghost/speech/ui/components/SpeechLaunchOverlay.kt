package com.rootlocalghost.speech.ui.components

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

/** Shows the launch splash overlay matching the active app theme. */
@Composable
fun SpeechLaunchOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    var visible by remember { mutableStateOf(true) }

    val containerScale = remember { Animatable(0.76f) }
    val waveProgress = remember { Animatable(0f) }

    val ripple1 = remember { Animatable(0f) }
    val ripple2 = remember { Animatable(0f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(20f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val spatialSpring = motionScheme.defaultSpatialSpec<Float>()
        val fastSpatialSpring = motionScheme.fastSpatialSpec<Float>()
        val effectsSpec = motionScheme.defaultEffectsSpec<Float>()

        launch { containerScale.animateTo(1f, spatialSpring) }
        launch {
            ripple1.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        launch {
            delay(160)
            ripple2.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        launch {
            delay(90)
            waveProgress.animateTo(1f, fastSpatialSpring)
        }
        launch {
            delay(360)
            launch { titleAlpha.animateTo(1f, effectsSpec) }
            launch { titleOffsetY.animateTo(0f, spatialSpring) }
        }
        launch {
            delay(540)
            badgeAlpha.animateTo(1f, effectsSpec)
        }

        delay(1250)
        visible = false
        delay(320)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = motionScheme.defaultEffectsSpec()) +
            scaleOut(targetScale = 1.03f, animationSpec = motionScheme.defaultSpatialSpec()),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                val maxR = size.minDimension / 2f
                listOf(
                    ripple1.value to colorScheme.primary,
                    ripple2.value to colorScheme.tertiary
                ).forEach { (progress, ringColor) ->
                    if (progress > 0f && progress < 1f) {
                        val radius = 56.dp.toPx() + (maxR - 56.dp.toPx()) * progress
                        val alpha = (1f - progress) * 0.34f
                        drawCircle(
                            color = ringColor.copy(alpha = alpha),
                            radius = radius,
                            style = Stroke(width = 2.dp.toPx() * (1f - progress * 0.5f))
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = containerScale.value
                            scaleY = containerScale.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SpeechLogo(
                        modifier = Modifier.size(124.dp),
                        drawBackground = true,
                        animated = false,
                        waveProgress = waveProgress.value
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleOffsetY.value
                    }
                ) {
                    Text(
                        text = "Speech",
                        style = MaterialTheme.typography.displaySmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Private On-Device Transcription",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer,
                    contentColor = colorScheme.onPrimaryContainer,
                    modifier = Modifier.alpha(badgeAlpha.value)
                ) {
                    Text(
                        text = "Offline · Whistle Engine",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
