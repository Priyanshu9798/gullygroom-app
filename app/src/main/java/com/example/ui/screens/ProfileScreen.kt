package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MotionPhotosPaused
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReminderChannel
import com.example.ui.components.EditorialScreenHeader
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: GullyGroomUiState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onUpdateProfile: (fullName: String, channel: ReminderChannel, leadMinutes: Int) -> Unit,
    onOpenBookings: () -> Unit,
    onOpenOwnerWorkspace: () -> Unit,
    onOpenAdminConsole: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupport: () -> Unit,
    onChangeCity: () -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onRetryBackend: () -> Unit,
    onUpdateServerUrl: (String) -> String?,
    modifier: Modifier = Modifier,
) {
    val session = uiState.userSession
    var showEditDialog by remember { mutableStateOf(false) }
    var showServerUrlDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EditorialScreenHeader(
            eyebrow = "Your Account",
            title = "Profile",
            subtitle = "Bookings, preferences, and support",
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // User Card or Sign-In Callout
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (session == null) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(GgTheme.extras.orangeSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Welcome to GullyGroom",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Sign in to manage bookings, saved salons, and reminder preferences.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onSignInClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_sign_in_button"),
                            ) {
                                Text("Sign in", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    } else {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = session.fullName.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = session.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GgTheme.extras.orangeSoft,
                                        ) {
                                            Text(
                                                text = session.role.label,
                                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GgTheme.extras.creamSurface,
                                            border = BorderStroke(1.dp, GgTheme.extras.border),
                                        ) {
                                            Text(
                                                text = "${session.reminderChannel.label} · ${session.reminderLeadMinutes}m",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GgTheme.extras.espresso,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { showEditDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("profile_edit_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        tint = GgTheme.extras.espresso,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit profile", color = GgTheme.extras.espresso)
                                }
                                OutlinedButton(
                                    onClick = onSignOutClick,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("profile_sign_out_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                                        contentDescription = null,
                                        tint = GgTheme.extras.espresso,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sign out", color = GgTheme.extras.espresso)
                                }
                            }
                        }
                    }
                }
            }

            // Workspaces section
            item {
                Text(
                    text = "MY ACTIVITY & WORKSPACES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                ) {
                    Column {
                        ProfileActionRow(
                            icon = Icons.Outlined.CalendarMonth,
                            title = "My Bookings",
                            subtitle = "${uiState.upcomingBookings.size} upcoming appointment${if (uiState.upcomingBookings.size == 1) "" else "s"}",
                            onClick = onOpenBookings,
                            tag = "profile_bookings_row",
                        )
                        RowDivider()
                        ProfileActionRow(
                            icon = Icons.Outlined.Storefront,
                            title = "Salon Owner Workspace",
                            subtitle = "Bookings, check-in, analytics, team & policies",
                            onClick = onOpenOwnerWorkspace,
                            tag = "open_owner_workspace",
                        )
                        RowDivider()
                        ProfileActionRow(
                            icon = Icons.Outlined.AdminPanelSettings,
                            title = "Admin Console",
                            subtitle = "Review pending listings & salon verification",
                            onClick = onOpenAdminConsole,
                            tag = "open_admin_console",
                        )
                    }
                }
            }

            // Preferences & Support
            item {
                Text(
                    text = "PREFERENCES & HELP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                ) {
                    Column {
                        ProfileActionRow(
                            icon = Icons.Outlined.LocationOn,
                            title = "Preferred City",
                            subtitle = "${uiState.selectedCity.name}, ${uiState.selectedCity.state}",
                            onClick = onChangeCity,
                            tag = "profile_city_row",
                        )
                        RowDivider()
                        ProfileActionRow(
                            icon = Icons.Outlined.Notifications,
                            title = "Notifications",
                            subtitle = if (uiState.unreadNotificationCount > 0) {
                                "${uiState.unreadNotificationCount} unread updates"
                            } else {
                                "All caught up"
                            },
                            onClick = onOpenNotifications,
                            tag = "profile_notifications_row",
                        )
                        RowDivider()
                        ProfileActionRow(
                            icon = Icons.Outlined.SupportAgent,
                            title = "Help & FAQs",
                            subtitle = "Booking, payment & review guides",
                            onClick = onOpenSupport,
                            tag = "profile_support_row",
                        )
                        RowDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Outlined.MotionPhotosPaused,
                                    contentDescription = null,
                                    tint = GgTheme.extras.espresso,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Reduce hero motion",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Keep the barber illustration still",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.reducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }

            // Production Backend Health & Server URL Card
            item {
                Text(
                    text = "SERVER CONNECTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                ServerConnectionCard(
                    uiState = uiState,
                    onRetry = onRetryBackend,
                    onConfigureUrl = { showServerUrlDialog = true },
                )
            }
        }
    }

    if (showEditDialog && session != null) {
        var editName by remember(session.id) { mutableStateOf(session.fullName) }
        var editChannel by remember(session.id) { mutableStateOf(session.reminderChannel) }
        var editLead by remember(session.id) { mutableIntStateOf(session.reminderLeadMinutes) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit account & reminders") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
                    )
                    Text("Default reminder channel", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReminderChannel.entries.forEach { ch ->
                            FilterChip(
                                selected = editChannel == ch,
                                onClick = { editChannel = ch },
                                label = { Text(ch.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                    Text("Reminder lead time", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 120).forEach { mins ->
                            FilterChip(
                                selected = editLead == mins,
                                onClick = { editLead = mins },
                                label = { Text(if (mins >= 60) "${mins / 60}h before" else "${mins}m before") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GgTheme.extras.espresso,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(editName, editChannel, editLead)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("edit_profile_save_button"),
                ) {
                    Text("Save", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showServerUrlDialog) {
        var urlInput by remember(uiState.serverBaseUrl) { mutableStateOf(uiState.serverBaseUrl) }
        var urlError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showServerUrlDialog = false },
            title = { Text("Configure API server") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter your GullyGroom Spring Boot API base URL. Live hosts must use HTTPS; local emulator/loopback HTTP is allowed for testing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.secondaryText,
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            urlError = null
                        },
                        label = { Text("API base URL") },
                        placeholder = { Text("https://api.yourdomain.com/api/v1/") },
                        isError = urlError != null,
                        supportingText = urlError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("server_url_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val err = onUpdateServerUrl(urlInput)
                        if (err != null) {
                            urlError = err
                        } else {
                            showServerUrlDialog = false
                        }
                    },
                    modifier = Modifier.testTag("server_url_save_button"),
                ) {
                    Text("Save & check", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerUrlDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ServerConnectionCard(
    uiState: GullyGroomUiState,
    onRetry: () -> Unit,
    onConfigureUrl: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GgTheme.extras.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.isBackendConnected) GgTheme.extras.successSoft
                            else GgTheme.extras.orangeSoft,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (uiState.isBackendConnected) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                        contentDescription = if (uiState.isBackendConnected) "Server connected" else "Server offline",
                        tint = if (uiState.isBackendConnected) GgTheme.extras.success else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.backendStatusText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("backend_status_text"),
                    )
                    Text(
                        text = uiState.serverBaseUrl,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = GgTheme.extras.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRetry,
                    enabled = !uiState.isCheckingBackend,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("backend_retry_button"),
                ) {
                    if (uiState.isCheckingBackend) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking…", color = GgTheme.extras.espresso)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = GgTheme.extras.espresso,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry", color = GgTheme.extras.espresso)
                    }
                }
                OutlinedButton(
                    onClick = onConfigureUrl,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("backend_configure_url_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Dns,
                        contentDescription = null,
                        tint = GgTheme.extras.espresso,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Server URL", color = GgTheme.extras.espresso)
                }
            }
        }
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(horizontal = 16.dp)
            .background(GgTheme.extras.softBeige),
    )
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GgTheme.extras.espresso,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GgTheme.extras.secondaryText,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = GgTheme.extras.mutedText,
        )
    }
}
