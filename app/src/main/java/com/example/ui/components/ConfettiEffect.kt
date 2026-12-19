package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class ConfettiParticle(
    val startX: Float,
    val speedY: Float,
    val speedX: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float,
    val isCircle: Boolean
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    particleCount: Int = 60
) {
    val colors = listOf(
        Color(0xFFFF6B6B),
        Color(0xFF4D96FF),
        Color(0xFFFFD93D),
        Color(0xFF6BCB77),
        Color(0xFF9D4EDD),
        Color(0xFFFF9F45),
        Color(0xFFFF7597),
        Color(0xFF00C9A7)
    )

    val particles = remember {
        List(particleCount) {
            ConfettiParticle(
                startX = Random.nextFloat(),
                speedY = Random.nextFloat() * 0.8f + 0.4f,
                speedX = (Random.nextFloat() - 0.5f) * 0.3f,
                size = Random.nextFloat() * 14f + 10f,
                color = colors.random(),
                rotationSpeed = (Random.nextFloat() - 0.5f) * 720f,
                isCircle = Random.nextBoolean()
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        particles.forEach { p ->
            val currentY = (p.speedY * progress * canvasHeight * 1.2f) % (canvasHeight + 100f) - 50f
            val currentX = (p.startX * canvasWidth + p.speedX * progress * canvasWidth) % canvasWidth
            val alpha = (1f - (currentY / canvasHeight).coerceIn(0f, 1f)).coerceIn(0.2f, 1f)

            if (p.isCircle) {
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size / 2f,
                    center = Offset(currentX, currentY)
                )
            } else {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(currentX, currentY),
                    size = Size(p.size, p.size * 0.7f)
                )
            }
        }
    }
}
