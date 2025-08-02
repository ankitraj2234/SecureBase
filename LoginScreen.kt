package com.securebase.presentation.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securebase.presentation.components.*
import com.securebase.presentation.theme.*
import com.securebase.presentation.viewmodels.AuthViewModel
import com.securebase.utils.validation.ValidationResult


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*




@Composable
fun LoginScreen(
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToDashboard: (String) -> Unit,
    onNavigateToOtpVerification: (String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")
    val backgroundOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "background_offset"
    )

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
        // Animated background particles
        AnimatedBackground(animationProgress = backgroundOffset)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Logo
            AnimatedLogo(size = 150)

            // Title
            Text(
                text = "SecureBase",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = HolographicBlue,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Enter the secure zone",
                fontSize = 16.sp,
                color = DarkOnSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Login Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Email Field
                    SecureTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                        },
                        label = "Email Address",
                        placeholder = "Enter your email",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        errorMessage = emailError,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )

                    // Password Field
                    SecureTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = "Password",
                        placeholder = "Enter your password",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = passwordError != null,
                        errorMessage = passwordError,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )

                    // Forgot Password
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onNavigateToForgotPassword,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = HolographicPurple
                            )
                        ) {
                            Text("Forgot Password?")
                        }
                    }

                    // Login Button
                    GradientButton(
                        text = "Login",
                        onClick = {
                            // Validate inputs
                            val emailValidation = viewModel.validateEmail(email)
                            val passwordValidation = viewModel.validatePassword(password)

                            emailError = if (emailValidation is ValidationResult.Invalid) {
                                emailValidation.message
                            } else null

                            passwordError = if (passwordValidation is ValidationResult.Invalid) {
                                passwordValidation.message
                            } else null

                            if (emailError == null && passwordError == null) {
                                viewModel.login(email, password)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = uiState.isLoading,
                        variant = ButtonVariant.PRIMARY
                    )
                }
            }

            // Sign Up Link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Don't have an account?",
                    color = DarkOnSurfaceVariant
                )

                TextButton(
                    onClick = onNavigateToSignUp,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = HolographicBlue
                    )
                ) {
                    Text(
                        text = "Sign Up",
                        fontWeight = FontWeight.SemiBold
                    )
                }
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
            uiState.requiresOtp -> {
                onNavigateToOtpVerification(email)
            }
            uiState.error != null -> {
                // Show error message
                emailError = uiState.error
            }
        }
    }
}
