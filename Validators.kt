package com.securebase.utils.validation

import android.util.Patterns
import java.util.regex.Pattern

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

object Validators {

    private val PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#\$%^&+=!])(?=.{8,})"
    )

    private val PHONE_PATTERN = Pattern.compile(
        "^[+]?[1-9]\\d{1,14}\$"
    )

    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Invalid("Email is required")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                ValidationResult.Invalid("Please enter a valid email address")
            email.length > 254 -> ValidationResult.Invalid("Email is too long")
            else -> ValidationResult.Valid
        }
    }

    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult.Invalid("Password is required")
            password.length < 8 -> ValidationResult.Invalid("Password must be at least 8 characters")
            password.length > 128 -> ValidationResult.Invalid("Password is too long")
            !PASSWORD_PATTERN.matcher(password).matches() ->
                ValidationResult.Invalid("Password must contain uppercase, lowercase, number and special character")
            containsCommonPasswords(password) ->
                ValidationResult.Invalid("Password is too common, please choose a stronger one")
            else -> ValidationResult.Valid
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): ValidationResult {
        return when {
            confirmPassword.isBlank() -> ValidationResult.Invalid("Please confirm your password")
            password != confirmPassword -> ValidationResult.Invalid("Passwords do not match")
            else -> ValidationResult.Valid
        }
    }

    fun validateName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult.Invalid("Name is required")
            name.length < 2 -> ValidationResult.Invalid("Name must be at least 2 characters")
            name.length > 50 -> ValidationResult.Invalid("Name is too long")
            !name.matches(Regex("^[a-zA-Z\\s]+\$")) ->
                ValidationResult.Invalid("Name can only contain letters and spaces")
            else -> ValidationResult.Valid
        }
    }

    fun validatePhone(phone: String): ValidationResult {
        return when {
            phone.isBlank() -> ValidationResult.Invalid("Phone number is required")
            !PHONE_PATTERN.matcher(phone.replace("[\\s-()]".toRegex(), "")).matches() ->
                ValidationResult.Invalid("Please enter a valid phone number")
            else -> ValidationResult.Valid
        }
    }

    fun validateOtp(otp: String): ValidationResult {
        return when {
            otp.isBlank() -> ValidationResult.Invalid("OTP is required")
            otp.length != 6 -> ValidationResult.Invalid("OTP must be 6 digits")
            !otp.matches(Regex("^\\d{6}\$")) -> ValidationResult.Invalid("OTP can only contain numbers")
            else -> ValidationResult.Valid
        }
    }

    fun validateOrganizationName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult.Invalid("Organization name is required")
            name.length < 3 -> ValidationResult.Invalid("Organization name must be at least 3 characters")
            name.length > 100 -> ValidationResult.Invalid("Organization name is too long")
            !name.matches(Regex("^[a-zA-Z0-9\\s&.,'-]+\$")) ->
                ValidationResult.Invalid("Organization name contains invalid characters")
            else -> ValidationResult.Valid
        }
    }

    fun validateBackupCode(code: String): ValidationResult {
        return when {
            code.isBlank() -> ValidationResult.Invalid("Backup code is required")
            code.length != 10 -> ValidationResult.Invalid("Backup code must be 10 characters")
            !code.matches(Regex("^[a-zA-Z0-9@#\$%^&+=!]+\$")) ->
                ValidationResult.Invalid("Invalid backup code format")
            else -> ValidationResult.Valid
        }
    }

    private fun containsCommonPasswords(password: String): Boolean {
        val commonPasswords = listOf(
            "password", "123456", "password123", "admin", "qwerty",
            "letmein", "welcome", "monkey", "1234567890", "abc123"
        )

        return commonPasswords.any {
            password.lowercase().contains(it.lowercase())
        }
    }

    fun validatePasswordStrength(password: String): PasswordStrength {
        var score = 0
        val checks = mutableListOf<String>()

        if (password.length >= 8) {
            score += 1
            checks.add("✓ At least 8 characters")
        } else {
            checks.add("✗ At least 8 characters")
        }

        if (password.matches(Regex(".*[a-z].*"))) {
            score += 1
            checks.add("✓ Contains lowercase letter")
        } else {
            checks.add("✗ Contains lowercase letter")
        }

        if (password.matches(Regex(".*[A-Z].*"))) {
            score += 1
            checks.add("✓ Contains uppercase letter")
        } else {
            checks.add("✗ Contains uppercase letter")
        }

        if (password.matches(Regex(".*\\d.*"))) {
            score += 1
            checks.add("✓ Contains number")
        } else {
            checks.add("✗ Contains number")
        }

        if (password.matches(Regex(".*[@#\$%^&+=!].*"))) {
            score += 1
            checks.add("✓ Contains special character")
        } else {
            checks.add("✗ Contains special character")
        }

        val strength = when (score) {
            0, 1 -> PasswordStrengthLevel.VERY_WEAK
            2 -> PasswordStrengthLevel.WEAK
            3 -> PasswordStrengthLevel.FAIR
            4 -> PasswordStrengthLevel.GOOD
            5 -> PasswordStrengthLevel.STRONG
            else -> PasswordStrengthLevel.VERY_WEAK
        }

        return PasswordStrength(strength, checks, score * 20)
    }
}

data class PasswordStrength(
    val level: PasswordStrengthLevel,
    val checks: List<String>,
    val percentage: Int
)

enum class PasswordStrengthLevel {
    VERY_WEAK,
    WEAK,
    FAIR,
    GOOD,
    STRONG
}

fun PasswordStrengthLevel.getColor(): androidx.compose.ui.graphics.Color {
    return when (this) {
        PasswordStrengthLevel.VERY_WEAK -> androidx.compose.ui.graphics.Color(0xFFFF0000)
        PasswordStrengthLevel.WEAK -> androidx.compose.ui.graphics.Color(0xFFFF5722)
        PasswordStrengthLevel.FAIR -> androidx.compose.ui.graphics.Color(0xFFFF9800)
        PasswordStrengthLevel.GOOD -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
        PasswordStrengthLevel.STRONG -> androidx.compose.ui.graphics.Color(0xFF2E7D32)
    }
}
