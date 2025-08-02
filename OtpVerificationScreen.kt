package com.securebase.presentation.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securebase.presentation.components.*
import com.securebase.presentation.theme.*
import com.securebase.presentation.viewmodels.AuthViewModel
import kotlinx.coroutines.delay

import androidx.lifecycle.compose.collectAsStateWithLifecycle



@Composable
fun OtpVerificationScreen(
    email: String,
    signUpType: String,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: (String) -> Unit,
    onNavigateToBackupCodeReset: (String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var otp by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableStateOf(600) } // 10 minutes
    var canResend by remember { mutableStateOf(false) }

    // Animation
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")
    val backgroundOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "background_offset"
    )

    // Countdown timer
    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000)
            timeLeft--
        } else {
            canResend = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DarkBackground,
                        DarkSurface,
                        DarkBackground
                    )
                )
            )
    ) {
        // Animated background
        AnimatedBackground(animationProgress = backgroundOffset)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Security Icon Animation
            SecurityIconAnimation()

            // Title
            Text(
                text = "Verify Your Email",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = HolographicBlue,
                textAlign = TextAlign.Center
            )

            // Description
            Text(
                text = "We've sent a 6-digit verification code to",
                fontSize = 16.sp,
                color = DarkOnSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Text(
                text = email,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = HolographicBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // OTP Input Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // OTP Input
                    OtpInputField(
                        otp = otp,
                        onOtpChange = {
                            otp = it
                            otpError = null
                        },
                        isError = otpError != null
                    )

                    if (otpError != null) {
                        Text(
                            text = otpError!!,
                            color = SecureRed,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Timer
                    if (timeLeft > 0) {
                        TimerDisplay(timeLeft = timeLeft)
                    }

                    // Verify Button
                    GradientButton(
                        text = "Verify Code",
                        onClick = {
                            val otpValidation = viewModel.validateOtp(otp)
                            if (otpValidation is com.securebase.utils.validation.ValidationResult.Invalid) {
                                otpError = otpValidation.message
                            } else {
                                viewModel.verifyOtp(email, otp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = uiState.isLoading,
                        enabled = otp.length == 6,
                        variant = ButtonVariant.PRIMARY
                    )

                    // Resend Button
                    if (canResend) {
                        TextButton(
                            onClick = {
                                // Implement resend OTP logic
                                timeLeft = 600
                                canResend = false
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = HolographicPurple
                            )
                        ) {
                            Text("Resend Code")
                        }
                    }
                }
            }

            // Alternative Options Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Didn't receive the code?",
                        fontSize = 14.sp,
                        color = DarkOnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    TextButton(
                        onClick = {
                            onNavigateToBackupCodeReset(email)
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = SecureYellow
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Use Backup Code Instead")
                    }
                }
            }

            // Back to Login
            TextButton(
                onClick = onNavigateToLogin,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = DarkOnSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Back to Login")
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Handle UI state changes
    LaunchedEffect(uiState) {
        when {
            uiState.isLoginSuccess -> {
                onNavigateToDashboard(uiState.userRole ?: "")
            }
            uiState.isSignUpSuccess -> {
                // Show success message and navigate to login
                onNavigateToLogin()
            }
            uiState.error != null -> {
                otpError = uiState.error
            }
        }
    }
}

@Composable
private fun SecurityIconAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "icon_animation")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(100.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.MarkEmailRead,
            contentDescription = null,
            tint = HolographicBlue,
            modifier = Modifier.size(80.dp)
        )

        // Glowing effect
        Icon(
            imageVector = Icons.Default.MarkEmailRead,
            contentDescription = null,
            tint = HolographicBlue.copy(alpha = 0.3f),
            modifier = Modifier
                .size(90.dp)
                .graphicsLayer {
                    scaleX = 1.1f
                    scaleY = 1.1f
                }
        )
    }
}

@Composable
private fun OtpInputField(
    otp: String,
    onOtpChange: (String) -> Unit,
    isError: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(6) { index ->
            OtpDigitBox(
                digit = if (index < otp.length) otp[index].toString() else "",
                isFocused = index == otp.length,
                isError = isError
            )
        }
    }

    // Hidden TextField for input handling
    androidx.compose.foundation.text.BasicTextField(
        value = otp,
        onValueChange = { newValue ->
            if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                onOtpChange(newValue)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier
            .size(0.dp)
            .alpha(0f)
    )
}

@Composable
private fun OtpDigitBox(
    digit: String,
    isFocused: Boolean,
    isError: Boolean
) {
    val borderColor = when {
        isError -> SecureRed
        isFocused -> HolographicBlue
        digit.isNotEmpty() -> HolographicBlue
        else -> DarkOnSurfaceVariant.copy(alpha = 0.5f)
    }

    val backgroundColor = when {
        digit.isNotEmpty() -> HolographicBlue.copy(alpha = 0.1f)
        isFocused -> HolographicBlue.copy(alpha = 0.05f)
        else -> DarkSurfaceVariant
    }

    Card(
        modifier = Modifier.size(48.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isFocused) 8.dp else 2.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = digit,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (digit.isNotEmpty()) HolographicBlue else DarkOnSurfaceVariant
            )

            // Cursor animation
            if (isFocused && digit.isEmpty()) {
                CursorAnimation()
            }
        }
    }
}

@Composable
private fun CursorAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "cursor")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    Box(
        modifier = Modifier
            .width(2.dp)
            .height(24.dp)
            .background(
                HolographicBlue.copy(alpha = alpha),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(1.dp)
            )
    )
}

@Composable
private fun TimerDisplay(timeLeft: Int) {
    val minutes = timeLeft / 60
    val seconds = timeLeft % 60

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = null,
            tint = SecureYellow,
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = "Code expires in ${String.format("%02d:%02d", minutes, seconds)}",
            fontSize = 14.sp,
            color = SecureYellow,
            fontWeight = FontWeight.Medium
        )
    }
}
