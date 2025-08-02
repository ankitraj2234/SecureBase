package com.securebase.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.securebase.presentation.theme.HolographicBlue
import com.securebase.presentation.theme.HolographicPurple
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = HolographicBlue,
    strokeWidth: Dp = 4.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_animation")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * kotlin.math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier.size(size)
    ) {
        drawSecureLoadingAnimation(
            rotation = rotation,
            phase = phase,
            color = color,
            strokeWidth = strokeWidth.toPx()
        )
    }
}

@Composable
fun SecurityLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "security_loading")

    val rotation1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rotation"
    )

    val rotation2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(
        modifier = modifier.size(size)
    ) {
        drawSecurityLoadingRings(
            outerRotation = rotation1,
            innerRotation = rotation2,
            pulseScale = pulse
        )
    }
}

private fun DrawScope.drawSecureLoadingAnimation(
    rotation: Float,
    phase: Float,
    color: Color,
    strokeWidth: Float
) {
    val radius = size.minDimension / 2f - strokeWidth / 2f
    val dotCount = 8
    val maxDotRadius = strokeWidth / 2f

    rotate(rotation) {
        repeat(dotCount) { index ->
            val angle = (index * 360f / dotCount) * (kotlin.math.PI / 180f)
            val x = center.x + radius * cos(angle).toFloat()
            val y = center.y + radius * sin(angle).toFloat()

            // Calculate alpha based on position and phase
            val alpha = (sin(phase + index * kotlin.math.PI / 4).toFloat() + 1f) / 2f
            val dotRadius = maxDotRadius * (0.3f + alpha * 0.7f)

            drawCircle(
                color = color.copy(alpha = alpha),
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.drawSecurityLoadingRings(
    outerRotation: Float,
    innerRotation: Float,
    pulseScale: Float
) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val baseRadius = size.minDimension / 4f

    // Outer ring
    rotate(outerRotation, pivot = Offset(centerX, centerY)) {
        drawCircle(
            color = HolographicBlue.copy(alpha = 0.6f),
            radius = baseRadius * pulseScale,
            center = Offset(centerX, centerY),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // Draw security dots on outer ring
        repeat(6) { index ->
            val angle = (index * 60f) * (kotlin.math.PI / 180f)
            val dotX = centerX + (baseRadius * pulseScale + 12.dp.toPx()) * cos(angle).toFloat()
            val dotY = centerY + (baseRadius * pulseScale + 12.dp.toPx()) * sin(angle).toFloat()

            drawCircle(
                color = HolographicBlue,
                radius = 4.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }
    }

    // Inner ring
    rotate(innerRotation, pivot = Offset(centerX, centerY)) {
        drawCircle(
            color = HolographicPurple.copy(alpha = 0.8f),
            radius = baseRadius * 0.6f,
            center = Offset(centerX, centerY),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // Inner security indicator
        drawCircle(
            color = HolographicPurple,
            radius = 6.dp.toPx(),
            center = Offset(centerX, centerY)
        )
    }
}

@Composable
fun PulseLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_loading")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(
        modifier = modifier.size(size)
    ) {
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = (size.toPx() / 2f) * scale
        )
    }
}
