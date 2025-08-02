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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securebase.domain.models.OrganizationType
import com.securebase.domain.models.getAllOrganizationTypes
import com.securebase.domain.models.getDisplayName
import com.securebase.presentation.components.*
import com.securebase.presentation.theme.*
import com.securebase.presentation.viewmodels.AuthViewModel
import com.securebase.utils.validation.ValidationResult



import androidx.compose.foundation.clickable

import androidx.lifecycle.compose.collectAsStateWithLifecycle

enum class SignUpType {
    INDIVIDUAL,
    JOIN_ORGANIZATION,
    CREATE_ORGANIZATION
}

@Composable
fun SignUpScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOtpVerification: (String, String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedSignUpType by remember { mutableStateOf(SignUpType.INDIVIDUAL) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var organizationType by remember { mutableStateOf<OrganizationType?>(null) }
    var organizationName by remember { mutableStateOf("") }

    // Error states
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var organizationNameError by remember { mutableStateOf<String?>(null) }

    // Animation
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")
    val backgroundOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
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
            Spacer(modifier = Modifier.height(40.dp))

            // Logo
            AnimatedLogo(size = 120)

            // Title
            Text(
                text = "Join SecureBase",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = HolographicBlue,
                style = MaterialTheme.typography.headlineMedium
            )

            // Sign Up Type Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Choose Account Type",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkOnSurface
                    )

                    SignUpTypeSelector(
                        selectedType = selectedSignUpType,
                        onTypeSelected = {
                            selectedSignUpType = it
                            // Clear organization fields when switching types
                            if (it == SignUpType.INDIVIDUAL) {
                                organizationType = null
                                organizationName = ""
                            }
                        }
                    )
                }
            }

            // Sign Up Form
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
                    // Name Field
                    SecureTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = "Full Name",
                        placeholder = "Enter your full name",
                        isError = nameError != null,
                        errorMessage = nameError,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )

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

                    // Phone Field
                    SecureTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            phoneError = null
                        },
                        label = "Phone Number",
                        placeholder = "Enter your phone number",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phoneError != null,
                        errorMessage = phoneError,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )

                    // Organization Fields (for JOIN_ORGANIZATION and CREATE_ORGANIZATION)
                    if (selectedSignUpType != SignUpType.INDIVIDUAL) {
                        OrganizationTypeDropdown(
                            selectedType = organizationType,
                            onTypeSelected = { organizationType = it }
                        )

                        if (selectedSignUpType == SignUpType.JOIN_ORGANIZATION) {
                            SecureTextField(
                                value = organizationName,
                                onValueChange = {
                                    organizationName = it
                                    organizationNameError = null
                                },
                                label = "Organization Name",
                                placeholder = "Enter organization name",
                                isError = organizationNameError != null,
                                errorMessage = organizationNameError,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        tint = HolographicBlue
                                    )
                                }
                            )
                        } else if (selectedSignUpType == SignUpType.CREATE_ORGANIZATION) {
                            SecureTextField(
                                value = organizationName,
                                onValueChange = {
                                    organizationName = it
                                    organizationNameError = null
                                },
                                label = "New Organization Name",
                                placeholder = "Enter new organization name",
                                isError = organizationNameError != null,
                                errorMessage = organizationNameError,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = HolographicBlue
                                    )
                                }
                            )
                        }
                    }

                    // Password Field
                    SecureTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = "Password",
                        placeholder = "Create a strong password",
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

                    // Password Strength Indicator
                    if (password.isNotEmpty()) {
                        PasswordStrengthIndicator(password = password)
                    }

                    // Confirm Password Field
                    SecureTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                        },
                        label = "Confirm Password",
                        placeholder = "Confirm your password",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = confirmPasswordError != null,
                        errorMessage = confirmPasswordError,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )

                    // Sign Up Button
                    GradientButton(
                        text = when (selectedSignUpType) {
                            SignUpType.INDIVIDUAL -> "Create Account"
                            SignUpType.JOIN_ORGANIZATION -> "Request to Join"
                            SignUpType.CREATE_ORGANIZATION -> "Request Organization"
                        },
                        onClick = {
                            // Validate all fields
                            val validations = validateSignUpForm(
                                name, email, phone, password, confirmPassword,
                                selectedSignUpType, organizationType, organizationName, viewModel
                            )

                            nameError = validations.nameError
                            emailError = validations.emailError
                            phoneError = validations.phoneError
                            passwordError = validations.passwordError
                            confirmPasswordError = validations.confirmPasswordError
                            organizationNameError = validations.organizationNameError

                            if (validations.isValid) {
                                when (selectedSignUpType) {
                                    SignUpType.INDIVIDUAL -> {
                                        viewModel.signUpIndividual(name, email, phone, password)
                                    }
                                    SignUpType.JOIN_ORGANIZATION -> {
                                        organizationType?.let { type ->
                                            viewModel.requestJoinOrganization(
                                                name, email, phone, password, type, organizationName
                                            )
                                        }
                                    }
                                    SignUpType.CREATE_ORGANIZATION -> {
                                        organizationType?.let { type ->
                                            viewModel.requestCreateOrganization(
                                                name, email, phone, password, organizationName, type
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = uiState.isLoading,
                        variant = ButtonVariant.PRIMARY
                    )
                }
            }

            // Login Link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Already have an account?",
                    color = DarkOnSurfaceVariant
                )

                TextButton(
                    onClick = onNavigateToLogin,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = HolographicBlue
                    )
                ) {
                    Text(
                        text = "Login",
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
            uiState.requiresOtp && uiState.otpSent -> {
                onNavigateToOtpVerification(email, selectedSignUpType.name)
            }
            uiState.error != null -> {
                emailError = uiState.error
            }
        }
    }
}

@Composable
private fun SignUpTypeSelector(
    selectedType: SignUpType,
    onTypeSelected: (SignUpType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SignUpTypeOption(
            title = "Individual Account",
            description = "Create a personal account",
            icon = Icons.Default.Person,
            isSelected = selectedType == SignUpType.INDIVIDUAL,
            onClick = { onTypeSelected(SignUpType.INDIVIDUAL) }
        )

        SignUpTypeOption(
            title = "Join Organization",
            description = "Request to join an existing organization",
            icon = Icons.Default.Business,
            isSelected = selectedType == SignUpType.JOIN_ORGANIZATION,
            onClick = { onTypeSelected(SignUpType.JOIN_ORGANIZATION) }
        )

        SignUpTypeOption(
            title = "Create Organization",
            description = "Request to create a new organization",
            icon = Icons.Default.Add,
            isSelected = selectedType == SignUpType.CREATE_ORGANIZATION,
            onClick = { onTypeSelected(SignUpType.CREATE_ORGANIZATION) }
        )
    }
}

@Composable
private fun SignUpTypeOption(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) HolographicBlue.copy(alpha = 0.2f) else DarkSurfaceVariant
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, HolographicBlue) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) HolographicBlue else DarkOnSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) HolographicBlue else DarkOnSurface
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = HolographicBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun OrganizationTypeDropdown(
    selectedType: OrganizationType?,
    onTypeSelected: (OrganizationType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Organization Type",
                        fontSize = 14.sp,
                        color = DarkOnSurfaceVariant
                    )
                    Text(
                        text = selectedType?.getDisplayName() ?: "Select organization type",
                        fontSize = 16.sp,
                        color = if (selectedType != null) DarkOnSurface else DarkOnSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = HolographicBlue
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            getAllOrganizationTypes().forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.getDisplayName()) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

private data class SignUpValidation(
    val isValid: Boolean,
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val organizationNameError: String? = null
)

private fun validateSignUpForm(
    name: String,
    email: String,
    phone: String,
    password: String,
    confirmPassword: String,
    signUpType: SignUpType,
    organizationType: OrganizationType?,
    organizationName: String,
    viewModel: AuthViewModel
): SignUpValidation {
    val nameValidation = viewModel.validateName(name)
    val emailValidation = viewModel.validateEmail(email)
    val phoneValidation = viewModel.validatePhone(phone)
    val passwordValidation = viewModel.validatePassword(password)
    val confirmPasswordValidation = viewModel.validateConfirmPassword(password, confirmPassword)

    val organizationNameValidation = if (signUpType != SignUpType.INDIVIDUAL && organizationName.isNotEmpty()) {
        viewModel.validateOrganizationName(organizationName)
    } else if (signUpType != SignUpType.INDIVIDUAL) {
        ValidationResult.Invalid("Organization name is required")
    } else {
        ValidationResult.Valid
    }

    val typeValidation = if (signUpType != SignUpType.INDIVIDUAL && organizationType == null) {
        ValidationResult.Invalid("Organization type is required")
    } else {
        ValidationResult.Valid
    }

    return SignUpValidation(
        isValid = nameValidation is ValidationResult.Valid &&
                emailValidation is ValidationResult.Valid &&
                phoneValidation is ValidationResult.Valid &&
                passwordValidation is ValidationResult.Valid &&
                confirmPasswordValidation is ValidationResult.Valid &&
                organizationNameValidation is ValidationResult.Valid &&
                typeValidation is ValidationResult.Valid,
        nameError = if (nameValidation is ValidationResult.Invalid) nameValidation.message else null,
        emailError = if (emailValidation is ValidationResult.Invalid) emailValidation.message else null,
        phoneError = if (phoneValidation is ValidationResult.Invalid) phoneValidation.message else null,
        passwordError = if (passwordValidation is ValidationResult.Invalid) passwordValidation.message else null,
        confirmPasswordError = if (confirmPasswordValidation is ValidationResult.Invalid) confirmPasswordValidation.message else null,
        organizationNameError = if (organizationNameValidation is ValidationResult.Invalid) organizationNameValidation.message else null
    )
}
