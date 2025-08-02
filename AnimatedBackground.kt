package com.securebase.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.securebase.presentation.theme.*
import kotlin.math.*
import kotlin.random.Random

/**
 * SecureBase Animated Background Component
 *
 * Creates a futuristic animated background with:
 * - Floating particles with physics-based movement
 * - Holographic gradient overlays
 * - Animated geometric patterns
 * - Neural network-style connections
 * - Dynamic color transitions
 *
 * Enterprise-grade performance with optimized rendering
 */
@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    animationProgress: Float = 0f,
    particleCount: Int = 50,
    enableConnections: Boolean = true,
    enableHolographicOverlay: Boolean = true,
    intensityLevel: BackgroundIntensity = BackgroundIntensity.MEDIUM
) {
    // Initialize particles with random positions and velocities
    val particles = remember {
        generateParticles(particleCount, intensityLevel)
    }

    // Animation states for different effects
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")

    // Particle movement animation
    val particleOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = intensityLevel.animationDuration,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_movement"
    )

    // Holographic wave animation
    val waveProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 8000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_progress"
    )

    // Geometric pattern rotation
    val geometryRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 20000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "geometry_rotation"
    )

    // Color shifting animation
    val colorShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 12000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "color_shift"
    )

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        // Base gradient background
        drawBaseGradient(colorShift)

        // Animated geometric patterns
        drawGeometricPatterns(geometryRotation, colorShift, intensityLevel)

        // Holographic wave overlay
        if (enableHolographicOverlay) {
            drawHolographicWaves(waveProgress, colorShift, intensityLevel)
        }

        // Floating particles
        drawFloatingParticles(
            particles = particles,
            animationProgress = particleOffset + animationProgress,
            colorShift = colorShift,
            intensityLevel = intensityLevel
        )

        // Neural network connections
        if (enableConnections) {
            drawNeuralConnections(
                particles = particles,
                animationProgress = particleOffset + animationProgress,
                colorShift = colorShift,
                intensityLevel = intensityLevel
            )
        }

        // Scanning lines effect
        drawScanningLines(waveProgress, colorShift, intensityLevel)

        // Holographic grid overlay
        drawHolographicGrid(geometryRotation, colorShift, intensityLevel)
    }
}

/**
 * Draws the base gradient background with dynamic color transitions
 */
private fun DrawScope.drawBaseGradient(colorShift: Float) {
    val colors = listOf(
        DarkBackground.copy(alpha = 1f),
        DarkSurface.copy(alpha = 0.8f),
        HolographicBlue.copy(alpha = 0.1f + sin(colorShift * 2 * PI).toFloat() * 0.05f),
        HolographicPurple.copy(alpha = 0.05f + cos(colorShift * 2 * PI).toFloat() * 0.03f),
        DarkBackground.copy(alpha = 0.9f)
    )

    val gradient = Brush.verticalGradient(
        colors = colors,
        startY = 0f,
        endY = size.height
    )

    drawRect(
        brush = gradient,
        size = size
    )
}

/**
 * Draws animated geometric patterns in the background
 */
private fun DrawScope.drawGeometricPatterns(
    rotation: Float,
    colorShift: Float,
    intensity: BackgroundIntensity
) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val maxRadius = minOf(size.width, size.height) * 0.8f

    // Rotating hexagons
    rotate(degrees = rotation, pivot = Offset(centerX, centerY)) {
        repeat(3) { index ->
            val radius = maxRadius * (0.3f + index * 0.2f)
            val alpha = (0.1f - index * 0.02f) * intensity.particleAlpha

            drawHexagon(
                center = Offset(centerX, centerY),
                radius = radius,
                color = HolographicBlue.copy(alpha = alpha),
                strokeWidth = 2.dp.toPx()
            )
        }
    }

    // Pulsing circles
    repeat(5) { index ->
        val radius = (50f + index * 80f) * (1f + sin(colorShift * 2 * PI + index).toFloat() * 0.3f)
        val alpha = (0.15f - index * 0.02f) * intensity.particleAlpha

        drawCircle(
            color = HolographicPurple.copy(alpha = alpha),
            radius = radius,
            center = Offset(
                centerX + cos(colorShift * PI + index).toFloat() * 100f,
                centerY + sin(colorShift * PI + index).toFloat() * 100f
            ),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Draws holographic wave effects
 */
private fun DrawScope.drawHolographicWaves(
    waveProgress: Float,
    colorShift: Float,
    intensity: BackgroundIntensity
) {
    val path = Path()
    val amplitude = 40f * intensity.waveAmplitude
    val frequency = 0.01f
    val waveSpeed = waveProgress

    repeat(3) { waveIndex ->
        path.reset()

        val yOffset = size.height * (0.2f + waveIndex * 0.3f)
        val phaseShift = waveIndex * PI.toFloat() / 3f

        // Create wave path
        for (x in 0..size.width.toInt() step 5) {
            val y = yOffset + amplitude * sin(x * frequency + waveSpeed + phaseShift).toFloat()

            if (x == 0) {
                path.moveTo(x.toFloat(), y)
            } else {
                path.lineTo(x.toFloat(), y)
            }
        }

        // Draw wave with gradient
        val waveColor = when (waveIndex) {
            0 -> HolographicBlue.copy(alpha = 0.3f * intensity.particleAlpha)
            1 -> HolographicPurple.copy(alpha = 0.2f * intensity.particleAlpha)
            else -> SecureGreen.copy(alpha = 0.15f * intensity.particleAlpha)
        }

        drawPath(
            path = path,
            color = waveColor,
            style = Stroke(
                width = (2f + waveIndex).dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

/**
 * Draws floating particles with physics-based movement
 */
private fun DrawScope.drawFloatingParticles(
    particles: List<Particle>,
    animationProgress: Float,
    colorShift: Float,
    intensityLevel: BackgroundIntensity
) {
    particles.forEach { particle ->
        // Calculate particle position with physics
        val currentX = particle.calculateX(animationProgress, size.width)
        val currentY = particle.calculateY(animationProgress, size.height)

        // Particle color with dynamic shifting
        val baseColor = when (particle.type) {
            ParticleType.PRIMARY -> HolographicBlue
            ParticleType.SECONDARY -> HolographicPurple
            ParticleType.ACCENT -> SecureGreen
            ParticleType.SPECIAL -> GradientEnd
        }

        val particleColor = baseColor.copy(
            alpha = (particle.baseAlpha * intensityLevel.particleAlpha *
                    (0.5f + sin(colorShift * 2 * PI + particle.phase).toFloat() * 0.5f))
        )

        // Draw particle with glow effect
        repeat(3) { glowIndex ->
            val glowRadius = particle.size * (1f + glowIndex * 0.8f)
            val glowAlpha = particleColor.alpha / (glowIndex + 1f)

            drawCircle(
                color = particleColor.copy(alpha = glowAlpha),
                radius = glowRadius,
                center = Offset(currentX, currentY)
            )
        }

        // Core particle
        drawCircle(
            color = particleColor.copy(alpha = particleColor.alpha * 1.5f),
            radius = particle.size * 0.3f,
            center = Offset(currentX, currentY)
        )
    }
}

/**
 * Draws neural network-style connections between particles
 */
private fun DrawScope.drawNeuralConnections(
    particles: List<Particle>,
    animationProgress: Float,
    colorShift: Float,
    intensityLevel: BackgroundIntensity
) {
    val connectionDistance = 150f * intensityLevel.connectionDistance

    for (i in particles.indices) {
        val particle1 = particles[i]
        val pos1 = Offset(
            particle1.calculateX(animationProgress, size.width),
            particle1.calculateY(animationProgress, size.height)
        )

        for (j in i + 1 until particles.size) {
            val particle2 = particles[j]
            val pos2 = Offset(
                particle2.calculateX(animationProgress, size.width),
                particle2.calculateY(animationProgress, size.height)
            )

            val distance = sqrt((pos1.x - pos2.x).pow(2) + (pos1.y - pos2.y).pow(2))

            if (distance < connectionDistance) {
                val alpha = ((connectionDistance - distance) / connectionDistance) *
                        intensityLevel.connectionAlpha *
                        (0.3f + sin(colorShift * 2 * PI).toFloat() * 0.2f)

                val connectionColor = HolographicBlue.copy(alpha = alpha)

                drawLine(
                    color = connectionColor,
                    start = pos1,
                    end = pos2,
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Draws scanning lines effect for cyberpunk feel
 */
private fun DrawScope.drawScanningLines(
    waveProgress: Float,
    colorShift: Float,
    intensity: BackgroundIntensity
) {
    val lineSpacing = 120f
    val scanSpeed = waveProgress * 2f

    repeat(3) { scanIndex ->
        val yPosition = (scanSpeed * size.height + scanIndex * size.height / 3f) % (size.height + 200f) - 100f

        val scanColor = HolographicBlue.copy(
            alpha = 0.4f * intensity.scanLineAlpha *
                    (0.5f + sin(colorShift * 2 * PI + scanIndex).toFloat() * 0.5f)
        )

        // Main scan line
        drawLine(
            color = scanColor,
            start = Offset(0f, yPosition),
            end = Offset(size.width, yPosition),
            strokeWidth = 3.dp.toPx()
        )

        // Glow effect
        repeat(2) { glowIndex ->
            drawLine(
                color = scanColor.copy(alpha = scanColor.alpha / (glowIndex + 2f)),
                start = Offset(0f, yPosition),
                end = Offset(size.width, yPosition),
                strokeWidth = (8f + glowIndex * 4f).dp.toPx()
            )
        }
    }
}

/**
 * Draws holographic grid overlay
 */
private fun DrawScope.drawHolographicGrid(
    rotation: Float,
    colorShift: Float,
    intensity: BackgroundIntensity
) {
    val gridSpacing = 80f
    val gridAlpha = 0.1f * intensity.gridAlpha *
            (0.3f + sin(colorShift * PI).toFloat() * 0.2f)

    val gridColor = HolographicBlue.copy(alpha = gridAlpha)

    // Vertical lines
    var x = 0f
    while (x <= size.width) {
        drawLine(
            color = gridColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 0.5.dp.toPx()
        )
        x += gridSpacing
    }

    // Horizontal lines
    var y = 0f
    while (y <= size.height) {
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 0.5.dp.toPx()
        )
        y += gridSpacing
    }
}

/**
 * Draws a hexagon shape
 */
private fun DrawScope.drawHexagon(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    val angleStep = PI.toFloat() / 3f // 60 degrees

    repeat(6) { index ->
        val angle = index * angleStep
        val x = center.x + radius * cos(angle)
        val y = center.y + radius * sin(angle)

        if (index == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

/**
 * Generates particles with random properties
 */
private fun generateParticles(count: Int, intensity: BackgroundIntensity): List<Particle> {
    return buildList {
        repeat(count) { index ->
            add(
                Particle(
                    id = index,
                    initialX = Random.nextFloat(),
                    initialY = Random.nextFloat(),
                    velocityX = (Random.nextFloat() - 0.5f) * intensity.particleSpeed,
                    velocityY = (Random.nextFloat() - 0.5f) * intensity.particleSpeed,
                    size = Random.nextFloat() * 8f + 2f,
                    baseAlpha = Random.nextFloat() * 0.8f + 0.2f,
                    phase = Random.nextFloat() * 2f * PI.toFloat(),
                    type = ParticleType.values()[Random.nextInt(ParticleType.values().size)]
                )
            )
        }
    }
}

/**
 * Particle data class for background animation
 */
data class Particle(
    val id: Int,
    val initialX: Float,
    val initialY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val size: Float,
    val baseAlpha: Float,
    val phase: Float,
    val type: ParticleType
) {
    fun calculateX(progress: Float, screenWidth: Float): Float {
        val x = (initialX + velocityX * progress) % 1.2f
        return (if (x < 0) x + 1.2f else x) * screenWidth
    }

    fun calculateY(progress: Float, screenHeight: Float): Float {
        val y = (initialY + velocityY * progress + sin(progress * 2 * PI + phase).toFloat() * 0.1f) % 1.2f
        return (if (y < 0) y + 1.2f else y) * screenHeight
    }
}

/**
 * Particle types for different visual effects
 */
enum class ParticleType {
    PRIMARY,    // Main blue particles
    SECONDARY,  // Purple accent particles
    ACCENT,     // Green special particles
    SPECIAL     // Rare gradient particles
}

/**
 * Background intensity levels for performance optimization
 */
enum class BackgroundIntensity(
    val particleSpeed: Float,
    val particleAlpha: Float,
    val connectionDistance: Float,
    val connectionAlpha: Float,
    val waveAmplitude: Float,
    val scanLineAlpha: Float,
    val gridAlpha: Float,
    val animationDuration: Int
) {
    LOW(0.3f, 0.4f, 0.8f, 0.3f, 0.6f, 0.2f, 0.5f, 25000),
    MEDIUM(0.5f, 0.7f, 1.0f, 0.5f, 1.0f, 0.4f, 0.8f, 20000),
    HIGH(0.8f, 1.0f, 1.2f, 0.8f, 1.4f, 0.6f, 1.0f, 15000),
    ULTRA(1.0f, 1.0f, 1.5f, 1.0f, 1.8f, 0.8f, 1.2f, 12000)
}

/**
 * Simplified version for low-performance devices
 */
@Composable
fun SimpleAnimatedBackground(
    modifier: Modifier = Modifier,
    animationProgress: Float = 0f
) {
    AnimatedBackground(
        modifier = modifier,
        animationProgress = animationProgress,
        particleCount = 20,
        enableConnections = false,
        enableHolographicOverlay = true,
        intensityLevel = BackgroundIntensity.LOW
    )
}

/**
 * High-performance version for flagship devices
 */
@Composable
fun UltraAnimatedBackground(
    modifier: Modifier = Modifier,
    animationProgress: Float = 0f
) {
    AnimatedBackground(
        modifier = modifier,
        animationProgress = animationProgress,
        particleCount = 80,
        enableConnections = true,
        enableHolographicOverlay = true,
        intensityLevel = BackgroundIntensity.ULTRA
    )
}
