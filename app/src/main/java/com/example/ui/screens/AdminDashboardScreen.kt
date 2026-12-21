package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Salon
import com.example.data.model.SalonStatus
import com.example.data.model.UserRole
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.SalonStatusBadge
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun AdminDashboardScreen(
    uiState: GullyGroomUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDecision: (salon: Salon, status: SalonStatus, reason: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusFilter by remember { mutableStateOf<SalonStatus?>(null) }
    var pendingAction by remember { mutableStateOf<Pair<Salon, SalonStatus>?>(null) }

    LaunchedEffect(uiState.userSession?.id) {
        if (uiState.userSession?.role == UserRole.ADMIN) onRefresh()
    }

    val isAdmin = uiState.userSession?.role == UserRole.ADMIN
    val salons = uiState.adminSalons.filter { statusFilter == null || it.status == statusFilter }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = GgTheme.extras.espresso,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Admin Console",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Salon verification & moderation",
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
            }
            if (isAdmin) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh admin salons",
                        tint = GgTheme.extras.espresso,
                    )
                }
            }
        }

        if (!isAdmin) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.AdminPanelSettings,
                    title = "Admin access required",
                    description = "Sign in with an ADMIN account connected to the backend to review and moderate salons.",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetricTile("Total", "${uiState.adminSalons.size}", Modifier.weight(1f))
                        AdminMetricTile(
                            "Active",
                            "${uiState.adminSalons.count { it.status == SalonStatus.ACTIVE }}",
                            Modifier.weight(1f),
                        )
                        AdminMetricTile(
                            "Pending",
                            "${uiState.adminSalons.count { it.status == SalonStatus.PENDING }}",
                            Modifier.weight(1f),
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { statusFilter = null },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GgTheme.extras.espresso,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                        items(SalonStatus.entries) { st ->
                            FilterChip(
                                selected = statusFilter == st,
                                onClick = { statusFilter = st },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GgTheme.extras.espresso,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }

                if (uiState.isLoadingAdmin) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (uiState.adminError != null && salons.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.AdminPanelSettings,
                            title = "Could not load salons",
                            description = uiState.adminError,
                            ctaLabel = "Retry",
                            ctaTag = "admin_retry_button",
                            onCtaClick = onRefresh,
                        )
                    }
                } else if (salons.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.AdminPanelSettings,
                            title = "No salons in this view",
                            description = "Listings submitted by salon owners will appear here for review.",
                        )
                    }
                } else {
                    items(salons, key = { it.id }) { salon ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(salon.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = listOf(salon.area, salon.city).filter { it.isNotBlank() }.joinToString(", ").ifBlank { salon.slug },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GgTheme.extras.secondaryText,
                                        )
                                        if (salon.email.isNotBlank()) {
                                            Text(salon.email, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.mutedText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SalonStatusBadge(status = salon.status)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (salon.status != SalonStatus.ACTIVE) {
                                        Button(
                                            onClick = { pendingAction = salon to SalonStatus.ACTIVE },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GgTheme.extras.success),
                                            modifier = Modifier.height(48.dp).weight(1f),
                                        ) {
                                            Text(if (salon.status == SalonStatus.SUSPENDED) "Restore" else "Approve")
                                        }
                                    }
                                    if (salon.status == SalonStatus.PENDING) {
                                        OutlinedButton(
                                            onClick = { pendingAction = salon to SalonStatus.REJECTED },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                            modifier = Modifier.height(48.dp).weight(1f),
                                        ) {
                                            Text("Reject", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    if (salon.status == SalonStatus.ACTIVE) {
                                        OutlinedButton(
                                            onClick = { pendingAction = salon to SalonStatus.SUSPENDED },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                            modifier = Modifier.height(48.dp).weight(1f),
                                        ) {
                                            Text("Suspend", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingAction?.let { (salon, targetStatus) ->
        var reason by remember(salon.id, targetStatus) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text("${targetStatus.label} ${salon.name}?") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Audit reason (required)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reason.trim().length >= 3,
                    onClick = {
                        onDecision(salon, targetStatus, reason.trim())
                        pendingAction = null
                    },
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AdminMetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = GgTheme.extras.creamSurface,
        border = BorderStroke(1.dp, GgTheme.extras.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = GgTheme.extras.espresso)
        }
    }
}
