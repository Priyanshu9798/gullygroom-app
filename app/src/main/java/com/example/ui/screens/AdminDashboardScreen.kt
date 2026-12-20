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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.ui.components.SalonStatusBadge
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun AdminDashboardScreen(
    uiState: GullyGroomUiState,
    onBack: () -> Unit,
    onUpdateStatus: (salonId: String, status: SalonStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusFilter by remember { mutableStateOf<SalonStatus?>(null) }
    var pendingSuspendSalon by remember { mutableStateOf<Salon?>(null) }

    val salons = uiState.allSalons.filter { statusFilter == null || it.status == statusFilter }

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
            Column {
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
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminMetricTile("Total", "${uiState.allSalons.size}", Modifier.weight(1f))
                    AdminMetricTile(
                        "Active",
                        "${uiState.allSalons.count { it.status == SalonStatus.ACTIVE }}",
                        Modifier.weight(1f),
                    )
                    AdminMetricTile(
                        "Pending",
                        "${uiState.allSalons.count { it.status == SalonStatus.PENDING }}",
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
                                Text(
                                    text = salon.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${salon.area}, ${salon.city} · Owner: ${salon.ownerName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.secondaryText,
                                )
                                Text(
                                    text = "${salon.services.size} listed services",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.mutedText,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SalonStatusBadge(status = salon.status)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (salon.status != SalonStatus.ACTIVE) {
                                Button(
                                    onClick = { onUpdateStatus(salon.id, SalonStatus.ACTIVE) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GgTheme.extras.success),
                                    modifier = Modifier.height(48.dp).weight(1f),
                                ) {
                                    Text("Approve")
                                }
                            }
                            if (salon.status != SalonStatus.SUSPENDED) {
                                OutlinedButton(
                                    onClick = { pendingSuspendSalon = salon },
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

    pendingSuspendSalon?.let { salon ->
        AlertDialog(
            onDismissRequest = { pendingSuspendSalon = null },
            title = { Text("Suspend listing?") },
            text = { Text("\"${salon.name}\" will be hidden from customer discovery until restored.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateStatus(salon.id, SalonStatus.SUSPENDED)
                        pendingSuspendSalon = null
                    },
                ) { Text("Suspend", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingSuspendSalon = null }) { Text("Cancel") }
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
