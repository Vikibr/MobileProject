package com.example.hw1_spaceship_game.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class Star(
    val xRatio: Float,
    val yRatio: Float,
    val radius: Float,
    val alpha: Float
)

@Composable
fun StarfieldBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val stars = remember {
        List(70) {
            Star(
                xRatio = Random.nextFloat(),
                yRatio = Random.nextFloat(),
                radius = Random.nextFloat() * 3f + 1f,
                alpha = Random.nextFloat() * 0.7f + 0.3f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "StarfieldTransition")
    val offsetYRatio by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "StarOffsetAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B19))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            for (star in stars) {
                val currentY = ((star.yRatio + offsetYRatio) % 1f) * height
                val currentX = star.xRatio * width

                drawCircle(
                    color = Color.White.copy(alpha = star.alpha),
                    radius = star.radius,
                    center = Offset(currentX, currentY)
                )
            }
        }
        content()
    }
}
