package com.securebase.presentation.screens.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securebase.presentation.components.*
import com.securebase.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    // Animation
    val infiniteTransition = rememberInfiniteTransition(label = "profile_animation")
    val backgroundOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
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
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = HolographicBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Profile Settings",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = HolographicBlue
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkOnSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface.copy(alpha = 0.9f),
                    titleContentColor = DarkOnSurface,
                    actionIconContentColor = DarkOnSurface
                )
            )

            // Profile Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Profile Avatar Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface.copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterVertically as Alignment.Horizontal,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            HolographicBlue,
                                            HolographicPurple,
                                            SecureBlue
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(60.dp)
                            )
                        }

                        Text(
                            text = "Security Administrator",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = HolographicBlue
                        )

                        Text(
                            text = "admin@securebase.com",
                            fontSize = 16.sp,
                            color = DarkOnSurfaceVariant
                        )
                    }
                }

                // Security Settings
                ProfileSection(
                    title = "Security Settings",
                    icon = Icons.Default.Security
                ) {
                    ProfileMenuItem(
                        title = "Change Password",
                        description = "Update your account password",
                        icon = Icons.Default.Lock,
                        onClick = { /* TODO: Implement password change */ }
                    )

                    ProfileMenuItem(
                        title = "Two-Factor Authentication",
                        description = "Manage 2FA settings",
                        icon = Icons.Default.VerifiedUser,
                        onClick = { /* TODO: Implement 2FA settings */ }
                    )

                    ProfileMenuItem(
                        title = "Backup Codes",
                        description = "Generate new backup codes",
                        icon = Icons.Default.VpnKey,
                        onClick = { /* TODO: Implement backup codes */ }
                    )

                    ProfileMenuItem(
                        title = "Session Management",
                        description = "View and manage active sessions",
                        icon = Icons.Default.Devices,
                        onClick = { /* TODO: Implement session management */ }
                    )
                }

                // Account Settings
                ProfileSection(
                    title = "Account Settings",
                    icon = Icons.Default.Settings
                ) {
                    ProfileMenuItem(
                        title = "Personal Information",
                        description = "Update your profile details",
                        icon = Icons.Default.Edit,
                        onClick = { /* TODO: Implement profile edit */ }
                    )

                    ProfileMenuItem(
                        title = "Notification Preferences",
                        description = "Manage email and push notifications",
                        icon = Icons.Default.Notifications,
                        onClick = { /* TODO: Implement notification settings */ }
                    )

                    // FIXED: Changed Privacy to Shield icon
                    ProfileMenuItem(
                        title = "Privacy Settings",
                        description = "Control your privacy preferences",
                        icon = Icons.Default.Shield, // FIXED: Using Shield instead of Privacy
                        onClick = { /* TODO: Implement privacy settings */ }
                    )
                }

                // System Information
                ProfileSection(
                    title = "System Information",
                    icon = Icons.Default.Info
                ) {
                    ProfileInfoItem(
                        label = "App Version",
                        value = "1.0.0 (Enterprise)"
                    )

                    ProfileInfoItem(
                        label = "Security Level",
                        value = "FIPS 140-2 Level 3"
                    )

                    ProfileInfoItem(
                        label = "Last Login",
                        value = "Today, 09:30 AM"
                    )

                    ProfileInfoItem(
                        label = "Session Expires",
                        value = "In 4 hours"
                    )
                }

                // Logout Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SecureRed.copy(alpha = 0.1f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = null,
                                tint = SecureRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Secure Logout",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SecureRed
                            )
                        }

                        Text(
                            text = "This will securely end your session and clear all cached data.",
                            fontSize = 14.sp,
                            color = DarkOnSurfaceVariant
                        )

                        GradientButton(
                            text = "Logout Securely",
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth(),
                            variant = ButtonVariant.DANGER
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HolographicBlue,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HolographicBlue
                )
            }
            content()
        }
    }
}

@Composable
private fun ProfileMenuItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurfaceVariant.copy(alpha = 0.6f)
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DarkOnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkOnSurface
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = DarkOnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileInfoItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = DarkOnSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = DarkOnSurface
        )
    }
}
