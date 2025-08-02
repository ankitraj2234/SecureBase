package com.securebase.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securebase.presentation.theme.*
import com.securebase.utils.validation.Validators
import com.securebase.utils.validation.getColor

@Composable
fun PasswordStrengthIndicator(
    password: String,
    modifier: Modifier = Modifier
) {
    val passwordStrength = Validators.validatePasswordStrength(password)

    val animatedProgress by animateFloatAsState(
        targetValue = passwordStrength.percentage / 100f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "strength_progress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Strength Label
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Password Strength",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkOnSurface
                )

                Text(
                    text = passwordStrength.level.name.replace("_", " "),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = passwordStrength.level.getColor()
                )
            }

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(DarkOnSurfaceVariant.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .clip(RoundedCornerShape(3.dp))
                        .background(passwordStrength.level.getColor())
                )
            }

            // Criteria Checklist
            if (passwordStrength.checks.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    passwordStrength.checks.forEach { check ->
                        Text(
                            text = check,
                            fontSize = 12.sp,
                            color = if (check.startsWith("✓")) {
                                SecureGreen
                            } else {
                                DarkOnSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}
