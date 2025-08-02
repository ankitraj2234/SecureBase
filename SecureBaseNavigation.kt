package com.securebase.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.securebase.presentation.screens.auth.*
import com.securebase.presentation.screens.dashboard.*
import com.securebase.presentation.screens.profile.ProfileScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object OtpVerification : Screen("otp/{email}/{signUpType}") {
        fun createRoute(email: String, signUpType: String) = "otp/$email/$signUpType"
    }
    object ForgotPassword : Screen("forgot_password")
    object BackupCodeReset : Screen("backup_code_reset/{email}") {
        fun createRoute(email: String) = "backup_code_reset/$email"
    }
    object SecurityAdminDashboard : Screen("security_admin_dashboard")
    object OrgAdminDashboard : Screen("org_admin_dashboard")
    object UserDashboard : Screen("user_dashboard")
    object IndividualDashboard : Screen("individual_dashboard")
    object Profile : Screen("profile")
    object TrashUsers : Screen("trash_users")
}

@Composable
fun SecureBaseNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { 1000 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -1000 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -1000 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { 1000 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                },
                onNavigateToDashboard = { role ->
                    val destination = when (role.uppercase()) {
                        "SECURITY_ADMIN" -> Screen.SecurityAdminDashboard.route
                        "ORGANIZATION_ADMIN" -> Screen.OrgAdminDashboard.route
                        "NORMAL_USER" -> Screen.UserDashboard.route
                        "INDIVIDUAL_USER" -> Screen.IndividualDashboard.route
                        else -> Screen.IndividualDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToOtpVerification = { email ->
                    navController.navigate(Screen.OtpVerification.createRoute(email, "LOGIN"))
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onNavigateToOtpVerification = { email, signUpType ->
                    navController.navigate(Screen.OtpVerification.createRoute(email, signUpType))
                }
            )
        }

        composable(Screen.OtpVerification.route) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val signUpType = backStackEntry.arguments?.getString("signUpType") ?: ""

            OtpVerificationScreen(
                email = email,
                signUpType = signUpType,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = when (role.uppercase()) {
                        "SECURITY_ADMIN" -> Screen.SecurityAdminDashboard.route
                        "ORGANIZATION_ADMIN" -> Screen.OrgAdminDashboard.route
                        "NORMAL_USER" -> Screen.UserDashboard.route
                        "INDIVIDUAL_USER" -> Screen.IndividualDashboard.route
                        else -> Screen.IndividualDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToBackupCodeReset = { email ->
                    navController.navigate(Screen.BackupCodeReset.createRoute(email))
                }
            )
        }

        composable(Screen.SecurityAdminDashboard.route) {
            SecurityAdminDashboard(
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToTrashUsers = {
                    navController.navigate(Screen.TrashUsers.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Add other dashboard routes...

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
