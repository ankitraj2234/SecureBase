package com.securebase.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securebase.presentation.theme.*

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) {
    var isPressed by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val infiniteTransition = rememberInfiniteTransition(label = "button_animation")

    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "button_scale"
    )

    val gradient = when (variant) {
        ButtonVariant.PRIMARY -> Brush.horizontalGradient(
            colors = listOf(
                SecureBlue,
                SecureBlueLight,
                HolographicBlue
            )
        )
        ButtonVariant.SECONDARY -> Brush.horizontalGradient(
            colors = listOf(
                SecureGreen,
                SecureGreenLight,
                Color(0xFF00FF99)
            )
        )
        ButtonVariant.DANGER -> Brush.horizontalGradient(
            colors = listOf(
                SecureRed,
                SecureRedLight,
                Color(0xFFFF6666)
            )
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isLoading
            ) {
                isPressed = true
                onClick()
            }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LoadingIndicator(size = 20.dp, color = Color.White)
                Text(
                    text = "Processing...",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Holographic shimmer effect
        if (enabled && !isLoading) {
            HolographicShimmer(shimmerProgress)
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

@Composable
private fun HolographicShimmer(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val shimmerWidth = size.width * 0.3f
        val shimmerX = (size.width + shimmerWidth) * progress - shimmerWidth

        if (shimmerX > -shimmerWidth && shimmerX < size.width) {
            val shimmerGradient = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.3f),
                    Color.Transparent
                ),
                startX = shimmerX,
                endX = shimmerX + shimmerWidth
            )

            drawRect(
                brush = shimmerGradient,
                size = size
            )
        }
    }
}

enum class ButtonVariant {
    PRIMARY,
    SECONDARY,
    DANGER
}
