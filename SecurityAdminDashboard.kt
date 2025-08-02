package com.securebase.presentation.screens.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securebase.data.local.entities.*
import com.securebase.domain.models.RequestStatus
import com.securebase.domain.models.getColor
import com.securebase.presentation.components.*
import com.securebase.presentation.theme.*
import com.securebase.presentation.viewmodels.AdminViewModel
import com.securebase.presentation.viewmodels.SystemStats // FIXED: Proper import
import com.securebase.presentation.viewmodels.ThreatLevel // FIXED: Proper import

@Composable
fun SecurityAdminDashboard(
    onNavigateToProfile: () -> Unit,
    onNavigateToTrashUsers: () -> Unit,
    onLogout: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(0) }

    // Animation with proper label parameter
    val infiniteTransition = rememberInfiniteTransition(label = "background_animation")
    val backgroundOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "background_offset"
    )

    LaunchedEffect(Unit) {
        viewModel.loadSecurityAdminData()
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
        AnimatedBackground(animationProgress = backgroundOffset)

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            SecurityAdminTopBar(
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToTrashUsers = onNavigateToTrashUsers,
                onLogout = onLogout
            )

            // Stats Cards with enhanced security metrics
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                item {
                    StatsCard(
                        title = "Total Organizations",
                        value = uiState.totalOrganizations.toString(),
                        icon = Icons.Default.Business,
                        color = HolographicBlue
                    )
                }
                item {
                    StatsCard(
                        title = "Pending Requests",
                        value = uiState.pendingRequests.toString(),
                        icon = Icons.Default.PendingActions,
                        color = SecureYellow
                    )
                }
                item {
                    StatsCard(
                        title = "Total Users",
                        value = uiState.totalUsers.toString(),
                        icon = Icons.Default.Group,
                        color = SecureGreen
                    )
                }
                item {
                    StatsCard(
                        title = "Active Users",
                        value = uiState.activeUsers.toString(),
                        icon = Icons.Default.PersonAdd,
                        color = HolographicPurple
                    )
                }
                item {
                    StatsCard(
                        title = "Security Alerts",
                        value = uiState.recentAlerts.size.toString(),
                        icon = Icons.Default.Warning,
                        color = SecureRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tab Bar with enhanced security sections
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(horizontal = 16.dp),
                containerColor = DarkSurface,
                contentColor = HolographicBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = HolographicBlue
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Organization Requests") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Organizations") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Broadcast Alert") }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Security Monitor") }
                )
            }

            // Tab Content with enhanced functionality
            when (selectedTab) {
                0 -> OrganizationRequestsTab(
                    requests = uiState.organizationRequests,
                    onApprove = { requestId, notes ->
                        viewModel.approveOrganizationRequest(requestId, notes)
                    },
                    onDeny = { requestId, notes ->
                        viewModel.denyOrganizationRequest(requestId, notes)
                    },
                    isLoading = uiState.isLoading
                )
                1 -> OrganizationsTab(
                    organizations = uiState.organizations,
                    onDeleteOrganization = { orgId ->
                        viewModel.deleteOrganization(orgId)
                    }
                )
                2 -> BroadcastAlertTab(
                    organizations = uiState.organizations,
                    onSendAlert = { title, message, targetOrgs, isGlobal ->
                        viewModel.sendBroadcastAlert(title, message, targetOrgs, isGlobal)
                    },
                    isLoading = uiState.isLoading
                )
                3 -> SecurityMonitorTab(
                    systemStats = uiState.systemStats,
                    onPerformSecurityScan = { viewModel.performSecurityScan() },
                    isLoading = uiState.isLoading
                )
            }
        }
    }

    // Handle success/error messages
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            viewModel.clearMessages()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecurityAdminTopBar(
    onNavigateToProfile: () -> Unit,
    onNavigateToTrashUsers: () -> Unit,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = HolographicBlue,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Security Admin",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = HolographicBlue
                )
            }
        },
        actions = {
            IconButton(onClick = onNavigateToTrashUsers) {
                Icon(
                    imageVector = Icons.Default.RestoreFromTrash,
                    contentDescription = "Trashed Users",
                    tint = DarkOnSurface
                )
            }
            IconButton(onClick = onNavigateToProfile) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = DarkOnSurface
                )
            }
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = SecureRed
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkSurface.copy(alpha = 0.9f),
            titleContentColor = DarkOnSurface,
            actionIconContentColor = DarkOnSurface
        )
    )
}

@Composable
private fun StatsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant,
                    maxLines = 2
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun OrganizationRequestsTab(
    requests: List<OrganizationRequest>,
    onApprove: (String, String) -> Unit,
    onDeny: (String, String) -> Unit,
    isLoading: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (requests.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.CheckCircle,
                    title = "No pending requests",
                    description = "All organization requests have been processed",
                    iconTint = SecureGreen
                )
            }
        }

        items(requests) { request ->
            OrganizationRequestCard(
                request = request,
                onApprove = { notes -> onApprove(request.id, notes) },
                onDeny = { notes -> onDeny(request.id, notes) },
                isLoading = isLoading
            )
        }
    }
}

@Composable
private fun OrganizationRequestCard(
    request: OrganizationRequest,
    onApprove: (String) -> Unit,
    onDeny: (String) -> Unit,
    isLoading: Boolean
) {
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showActionDialog by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header - FIXED alignment issue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.organizationName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = HolographicBlue
                    )
                    Text(
                        text = request.organizationType.name.replace("_", " "),
                        fontSize = 14.sp,
                        color = DarkOnSurfaceVariant
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = request.status.getColor().copy(alpha = 0.2f)
                    )
                ) {
                    Text(
                        text = request.status.name,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = request.status.getColor()
                    )
                }
            }

            // Admin Info - FIXED icon usage and alignment
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${request.adminName} (${request.adminEmail})",
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }

            // Request Time - FIXED icon usage and alignment
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = formatTimestamp(request.createdAt),
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }

            // Location Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = request.requestLocationName,
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }

            // Device Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = request.requestDeviceName,
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }

            // Actions
            if (request.status == RequestStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDetailsDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = HolographicBlue
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HolographicBlue)
                    ) {
                        Text("View Details")
                    }

                    GradientButton(
                        text = "Approve",
                        onClick = { showActionDialog = "approve" },
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.SECONDARY,
                        enabled = !isLoading
                    )

                    GradientButton(
                        text = "Deny",
                        onClick = { showActionDialog = "deny" },
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.DANGER,
                        enabled = !isLoading
                    )
                }
            }
        }
    }

    // Details Dialog
    if (showDetailsDialog) {
        OrganizationRequestDetailsDialog(
            request = request,
            onDismiss = { showDetailsDialog = false }
        )
    }

    // Action Dialog
    showActionDialog?.let { action ->
        ActionConfirmationDialog(
            action = action,
            organizationName = request.organizationName,
            onConfirm = { notes ->
                if (action == "approve") {
                    onApprove(notes)
                } else {
                    onDeny(notes)
                }
                showActionDialog = null
            },
            onDismiss = { showActionDialog = null }
        )
    }
}

@Composable
private fun OrganizationsTab(
    organizations: List<Organization>,
    onDeleteOrganization: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (organizations.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Business,
                    title = "No organizations",
                    description = "No organizations have been created yet",
                    iconTint = HolographicBlue
                )
            }
        }

        items(organizations) { organization ->
            OrganizationCard(
                organization = organization,
                onDelete = { onDeleteOrganization(organization.id) }
            )
        }
    }
}

@Composable
private fun OrganizationCard(
    organization: Organization,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = organization.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = HolographicBlue
                    )
                    Text(
                        text = organization.type.name.replace("_", " "),
                        fontSize = 14.sp,
                        color = DarkOnSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = SecureRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Organization"
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${organization.memberCount} members",
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Created ${formatTimestamp(organization.createdAt)}",
                    fontSize = 14.sp,
                    color = DarkOnSurface
                )
            }
        }
    }
}

@Composable
private fun BroadcastAlertTab(
    organizations: List<Organization>,
    onSendAlert: (String, String, List<String>, Boolean) -> Unit,
    isLoading: Boolean
) {
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var selectedOrgs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isGlobalAlert by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = DarkSurface.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "🚨 Broadcast Security Alert",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecureRed
                )

                SecureTextField(
                    value = alertTitle,
                    onValueChange = { alertTitle = it },
                    label = "Alert Title",
                    placeholder = "Enter alert title (max 100 characters)",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = SecureRed
                        )
                    }
                )

                SecureTextField(
                    value = alertMessage,
                    onValueChange = { alertMessage = it },
                    label = "Alert Message",
                    placeholder = "Enter detailed alert message (max 1000 characters)",
                    singleLine = false,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Message,
                            contentDescription = null,
                            tint = SecureRed
                        )
                    }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = isGlobalAlert,
                        onCheckedChange = { isGlobalAlert = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = SecureRed,
                            uncheckedColor = DarkOnSurfaceVariant
                        )
                    )
                    Text(
                        text = "Send as Global Alert (to all organizations)",
                        fontSize = 14.sp,
                        color = DarkOnSurface
                    )
                }

                if (!isGlobalAlert && organizations.isNotEmpty()) {
                    Text(
                        text = "Select Target Organizations:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkOnSurface
                    )

                    LazyColumn(
                        modifier = Modifier.height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(organizations) { org ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = selectedOrgs.contains(org.id),
                                    onCheckedChange = { isChecked ->
                                        selectedOrgs = if (isChecked) {
                                            selectedOrgs + org.id
                                        } else {
                                            selectedOrgs - org.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = HolographicBlue
                                    )
                                )
                                Text(
                                    text = "${org.name} (${org.memberCount} members)",
                                    fontSize = 14.sp,
                                    color = DarkOnSurface
                                )
                            }
                        }
                    }
                }

                GradientButton(
                    text = if (isGlobalAlert) "Send Global Alert" else "Send to Selected Organizations",
                    onClick = {
                        onSendAlert(
                            alertTitle,
                            alertMessage,
                            selectedOrgs.toList(),
                            isGlobalAlert
                        )
                        // Clear form after sending
                        alertTitle = ""
                        alertMessage = ""
                        selectedOrgs = emptySet()
                        isGlobalAlert = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    variant = ButtonVariant.DANGER,
                    enabled = !isLoading && alertTitle.isNotBlank() && alertMessage.isNotBlank() &&
                            (isGlobalAlert || selectedOrgs.isNotEmpty()),
                    isLoading = isLoading
                )
            }
        }
    }
}

@Composable
private fun SecurityMonitorTab(
    systemStats: SystemStats, // FIXED: Now properly imported
    onPerformSecurityScan: () -> Unit,
    isLoading: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // System Threat Level Card - FIXED: All ThreatLevel references
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (systemStats.threatLevel) {
                        ThreatLevel.LOW -> SecureGreen.copy(alpha = 0.2f)
                        ThreatLevel.MEDIUM -> SecureYellow.copy(alpha = 0.2f)
                        ThreatLevel.HIGH -> SecureRed.copy(alpha = 0.2f)
                        ThreatLevel.CRITICAL -> SecureRed.copy(alpha = 0.4f)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = when (systemStats.threatLevel) {
                                ThreatLevel.LOW -> SecureGreen
                                ThreatLevel.MEDIUM -> SecureYellow
                                ThreatLevel.HIGH -> SecureRed
                                ThreatLevel.CRITICAL -> SecureRed
                            },
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "System Threat Level: ${systemStats.threatLevel.name}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (systemStats.threatLevel) {
                                ThreatLevel.LOW -> SecureGreen
                                ThreatLevel.MEDIUM -> SecureYellow
                                ThreatLevel.HIGH -> SecureRed
                                ThreatLevel.CRITICAL -> SecureRed
                            }
                        )
                    }

                    GradientButton(
                        text = "Perform Security Scan",
                        onClick = onPerformSecurityScan,
                        modifier = Modifier.fillMaxWidth(),
                        variant = ButtonVariant.PRIMARY,
                        enabled = !isLoading,
                        isLoading = isLoading
                    )
                }
            }
        }

        item {
            // Security Statistics - FIXED: All property references
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecurityStatCard(
                    title = "Failed Logins",
                    value = systemStats.failedLoginAttempts.toString(), // FIXED
                    icon = Icons.Default.Block,
                    color = SecureRed,
                    modifier = Modifier.weight(1f)
                )
                SecurityStatCard(
                    title = "Security Violations",
                    value = systemStats.securityViolations.toString(), // FIXED
                    icon = Icons.Default.Warning,
                    color = SecureYellow,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecurityStatCard(
                    title = "Breach Attempts",
                    value = systemStats.dataBreachAttempts.toString(), // FIXED
                    icon = Icons.Default.ErrorOutline,
                    color = SecureRed,
                    modifier = Modifier.weight(1f)
                )
                SecurityStatCard(
                    title = "System Uptime",
                    value = "${systemStats.systemUptime}h", // FIXED
                    icon = Icons.Default.Schedule,
                    color = SecureGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SecurityStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
            }
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    iconTint: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface.copy(alpha = 0.5f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterVertically as Alignment.Horizontal,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkOnSurface
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
            }
        }
    }
}

// Enhanced timestamp formatting function
private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        diff < 604_800_000 -> "${diff / 86_400_000}d ago"
        else -> "${diff / 604_800_000}w ago"
    }
}
