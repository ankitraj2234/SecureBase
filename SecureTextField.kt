package com.securebase.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securebase.presentation.theme.*

@Composable
fun SecureTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    // Animation for focus effect
    val borderAnimation by animateColorAsState(
        targetValue = when {
            isError -> SecureRed
            isFocused -> HolographicBlue
            else -> DarkOnSurfaceVariant.copy(alpha = 0.3f)
        },
        animationSpec = tween(300),
        label = "border_color"
    )

    val backgroundAnimation by animateColorAsState(
        targetValue = when {
            isFocused -> HolographicBlue.copy(alpha = 0.05f)
            else -> DarkSurfaceVariant
        },
        animationSpec = tween(300),
        label = "background_color"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Label
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isError) SecureRed else DarkOnSurface
            )
        }

        // Text Field Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(backgroundAnimation)
                .border(
                    width = 2.dp,
                    color = borderAnimation,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Leading Icon
                leadingIcon?.invoke()

                // Text Field
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 16.sp,
                            color = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            color = DarkOnSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        keyboardOptions = keyboardOptions,
                        visualTransformation = visualTransformation,
                        enabled = enabled,
                        singleLine = singleLine,
                        cursorBrush = Brush.verticalGradient(
                            colors = listOf(HolographicBlue, HolographicPurple)
                        )
                    )
                }

                // Trailing Icon
                trailingIcon?.invoke()
            }
        }

        // Error Message
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = SecureRed,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
