package com.securebase.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedLogo(
    modifier: Modifier = Modifier,
    size: Int = 120
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_animation")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val colorShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "color_shift"
    )

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .rotate(rotationAngle)
        ) {
            drawHolographicLogo(
                size = this.size,
                pulseScale = pulseScale,
                colorShift = colorShift
            )
        }

        // Particle effects
        ParticleEffect(
            modifier = Modifier.fillMaxSize(),
            particleCount = 20,
            animationProgress = colorShift
        )
    }
}

private fun DrawScope.drawHolographicLogo(
    size: androidx.compose.ui.geometry.Size,
    pulseScale: Float,
    colorShift: Float
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = (size.minDimension / 3f) * pulseScale

    // Create holographic gradient
    val gradient = Brush.sweepGradient(
        colors = listOf(
            Color(0xFF00FFFF).copy(alpha = 0.8f),
            Color(0xFF0066FF).copy(alpha = 0.9f),
            Color(0xFF6600FF).copy(alpha = 0.8f),
            Color(0xFFFF33CC).copy(alpha = 0.7f),
            Color(0xFF00FFFF).copy(alpha = 0.8f)
        ),
        center = center
    )

    // Outer ring
    drawCircle(
        brush = gradient,
        radius = radius,
        center = center,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx())
    )

    // Inner core with pulsing effect
    val coreRadius = radius * 0.3f * pulseScale
    val coreGradient = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.9f),
            Color(0xFF00CCFF).copy(alpha = 0.6f),
            Color.Transparent
        ),
        center = center,
        radius = coreRadius
    )

    drawCircle(
        brush = coreGradient,
        radius = coreRadius,
        center = center
    )

    // Security shield pattern
    rotate(colorShift * 360f, center) {
        drawSecurityPattern(center, radius * 0.7f)
    }
}

private fun DrawScope.drawSecurityPattern(center: Offset, radius: Float) {
    val points = 6
    val angleStep = 360f / points

    for (i in 0 until points) {
        val angle = Math.toRadians((i * angleStep).toDouble())
        val x = center.x + cos(angle).toFloat() * radius
        val y = center.y + sin(angle).toFloat() * radius

        drawLine(
            color = Color(0xFF00FFFF).copy(alpha = 0.6f),
            start = center,
            end = Offset(x, y),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ParticleEffect(
    modifier: Modifier = Modifier,
    particleCount: Int,
    animationProgress: Float
) {
    Canvas(modifier = modifier) {
        repeat(particleCount) { index ->
            val angle = (index * 360f / particleCount) + (animationProgress * 360f)
            val distance = (size.minDimension / 4f) + (sin(animationProgress * Math.PI * 2).toFloat() * 20f)

            val x = size.width / 2f + cos(Math.toRadians(angle.toDouble())).toFloat() * distance
            val y = size.height / 2f + sin(Math.toRadians(angle.toDouble())).toFloat() * distance

            val particleColor = when (index % 3) {
                0 -> Color(0xFF00FFFF)
                1 -> Color(0xFF6600FF)
                else -> Color(0xFFFF33CC)
            }

            drawCircle(
                color = particleColor.copy(alpha = 0.7f),
                radius = 2.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
