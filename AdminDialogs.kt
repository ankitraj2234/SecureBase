package com.securebase.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.securebase.data.local.entities.OrganizationRequest
import com.securebase.presentation.theme.*

@Composable
fun OrganizationRequestDetailsDialog(
    request: OrganizationRequest,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f)
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(
                containerColor = DarkSurface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                DarkSurface,
                                DarkSurfaceVariant.copy(alpha = 0.5f)
                            )
                        )
                    )
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(HolographicBlue, HolographicPurple)
                            )
                        )
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Organization Request Details",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }

                // Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Organization Information
                    DetailSection(
                        title = "Organization Information",
                        icon = Icons.Default.Business
                    ) {
                        DetailRow("Organization Name", request.organizationName)
                        DetailRow("Organization Type", request.organizationType.name.replace("_", " "))
                        DetailRow("Request Status", request.status.name)
                        DetailRow("Request Date", formatTimestamp(request.createdAt))
                        if (request.expiresAt > 0) {
                            DetailRow("Expires At", formatTimestamp(request.expiresAt))
                        }
                    }

                    // Admin Information
                    DetailSection(
                        title = "Administrator Information",
                        icon = Icons.Default.Person
                    ) {
                        DetailRow("Full Name", request.adminName)
                        DetailRow("Email Address", request.adminEmail)
                        DetailRow("Phone Number", request.adminPhone)
                    }

                    // Security Information
                    DetailSection(
                        title = "Security & Location Information",
                        icon = Icons.Default.Security
                    ) {
                        DetailRow("Request IP Address", request.requestIpAddress)
                        DetailRow("Device Name", request.requestDeviceName)
                        DetailRow("Location", request.requestLocationName)
                        DetailRow("Coordinates", "${request.requestLatitude}, ${request.requestLongitude}")
                    }

                    // Review Information (if available) - FIXED ICON
                    if (request.reviewedBy != null && request.reviewNotes != null) {
                        DetailSection(
                            title = "Review Information",
                            icon = Icons.Default.RateReview // FIXED: Use RateReview instead of ReviewsApprovalPreview
                        ) {
                            DetailRow("Reviewed By", request.reviewedBy!!)
                            DetailRow("Review Date", formatTimestamp(request.reviewedAt ?: 0))
                            DetailRow("Review Notes", request.reviewNotes!!)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionConfirmationDialog(
    action: String,
    organizationName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var notes by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isProcessing,
            dismissOnClickOutside = !isProcessing
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(
                containerColor = DarkSurface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                DarkSurface,
                                DarkSurfaceVariant.copy(alpha = 0.3f)
                            )
                        )
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (action.lowercase() == "approve") Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = if (action.lowercase() == "approve") SecureGreen else SecureRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "${action.replaceFirstChar { it.titlecase() }} Organization Request",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (action.lowercase() == "approve") SecureGreen else SecureRed
                    )
                }

                // Warning message
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (action.lowercase() == "approve")
                            SecureGreen.copy(alpha = 0.1f) else SecureRed.copy(alpha = 0.1f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (action.lowercase() == "approve") SecureGreen else SecureRed
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (action.lowercase() == "approve") SecureGreen else SecureRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Confirmation Required",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (action.lowercase() == "approve") SecureGreen else SecureRed
                            )
                        }

                        Text(
                            text = if (action.lowercase() == "approve") {
                                "Are you sure you want to approve the organization request for '$organizationName'? This will create the organization and grant admin access to the requester."
                            } else {
                                "Are you sure you want to deny the organization request for '$organizationName'? This action cannot be undone."
                            },
                            fontSize = 14.sp,
                            color = DarkOnSurface
                        )
                    }
                }

                // Notes input
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Review Notes ${if (action.lowercase() == "deny") "(Required)" else "(Optional)"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkOnSurface
                    )

                    SecureTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = if (action.lowercase() == "approve") {
                            "Enter approval notes (optional)..."
                        } else {
                            "Enter denial reason (required)..."
                        },
                        singleLine = false,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Note,
                                contentDescription = null,
                                tint = HolographicBlue
                            )
                        }
                    )
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (!isProcessing) onDismiss() },
                        modifier = Modifier.weight(1f),
                        enabled = !isProcessing,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DarkOnSurfaceVariant
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            DarkOnSurfaceVariant
                        )
                    ) {
                        if (isProcessing) {
                            LoadingIndicator(size = 16.dp)
                        } else {
                            Text("Cancel")
                        }
                    }

                    val isFormValid = if (action.lowercase() == "deny") notes.isNotBlank() else true

                    GradientButton(
                        text = action.replaceFirstChar { it.titlecase() },
                        onClick = {
                            if (isFormValid && !isProcessing) {
                                isProcessing = true
                                onConfirm(notes)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        variant = if (action.lowercase() == "approve") ButtonVariant.SECONDARY else ButtonVariant.DANGER,
                        enabled = isFormValid && !isProcessing,
                        isLoading = isProcessing
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurfaceVariant.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HolographicBlue,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HolographicBlue
                )
            }

            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = DarkOnSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = DarkOnSurface,
            fontWeight = FontWeight.Normal
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0) return "N/A"

    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000} minutes ago"
        diff < 86_400_000 -> "${diff / 3_600_000} hours ago"
        diff < 604_800_000 -> "${diff / 86_400_000} days ago"
        else -> {
            val date = java.text.SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", java.util.Locale.getDefault())
            date.format(java.util.Date(timestamp))
        }
    }
}
