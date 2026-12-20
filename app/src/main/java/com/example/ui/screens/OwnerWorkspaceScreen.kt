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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SalonServiceItem
import com.example.ui.components.SalonStatusBadge
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun OwnerWorkspaceScreen(
    uiState: GullyGroomUiState,
    onBack: () -> Unit,
    onUpdateSalon: (name: String, type: String, area: String, address: String, phone: String, hours: String, desc: String) -> Unit,
    onToggleVisibility: () -> Unit,
    onAddService: (name: String, categoryId: String, price: Int?, duration: Int?, desc: String) -> Unit,
    onToggleServiceActive: (String) -> Unit,
    onDeleteService: (String) -> Unit,
    onRegisterSalon: (name: String, type: String, city: String, area: String, address: String, phone: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ownerSalon = uiState.ownerSalon ?: return
    var activeTab by remember { mutableStateOf(0) } // 0: Profile, 1: Services, 2: Register
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var serviceToDelete by remember { mutableStateOf<SalonServiceItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = GgTheme.extras.espresso,
                    )
                }
                Column {
                    Text(
                        text = "Owner Workspace",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = ownerSalon.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.secondaryText,
                    )
                }
            }
            SalonStatusBadge(status = ownerSalon.status, modifier = Modifier.padding(end = 10.dp))
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Salon Profile", "Services (${ownerSalon.services.size})", "New Listing").forEachIndexed { i, label ->
                FilterChip(
                    selected = activeTab == i,
                    onClick = { activeTab = i },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GgTheme.extras.espresso,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        when (activeTab) {
            0 -> {
                var name by remember(ownerSalon.id) { mutableStateOf(ownerSalon.name) }
                var type by remember(ownerSalon.id) { mutableStateOf(ownerSalon.categoryLabel) }
                var area by remember(ownerSalon.id) { mutableStateOf(ownerSalon.area) }
                var address by remember(ownerSalon.id) { mutableStateOf(ownerSalon.fullAddress) }
                var phone by remember(ownerSalon.id) { mutableStateOf(ownerSalon.phone) }
                var hours by remember(ownerSalon.id) { mutableStateOf(ownerSalon.openingHours.orEmpty()) }
                var desc by remember(ownerSalon.id) { mutableStateOf(ownerSalon.description) }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Honest business stats (derived strictly from actual salon record)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OwnerStatCard(
                                label = "Active Services",
                                value = "${ownerSalon.services.count { it.isActive }}",
                                modifier = Modifier.weight(1f),
                            )
                            OwnerStatCard(
                                label = "Listing Visibility",
                                value = if (ownerSalon.isVisible) "Live" else "Hidden",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Show in public discovery", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Customers in ${ownerSalon.city} can view your salon",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                                Switch(
                                    checked = ownerSalon.isVisible,
                                    onCheckedChange = { onToggleVisibility() },
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Salon name") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = type,
                            onValueChange = { type = it },
                            label = { Text("Salon type (e.g., UNISEX SALON)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Neighbourhood / Area") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Full address") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = hours,
                            onValueChange = { hours = it },
                            label = { Text("Opening hours (blank = Hours unavailable)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text("About your salon") },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        Button(
                            onClick = { onUpdateSalon(name, type, area, address, phone, hours, desc) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("owner_save_profile_button"),
                        ) {
                            Text("Save changes", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Button(
                            onClick = { showAddServiceDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("owner_add_service_button"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add service", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    items(ownerSalon.services, key = { it.id }) { svc ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(svc.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = buildString {
                                            append(svc.priceInr?.let { "₹$it" } ?: "Price TBD")
                                            svc.durationMinutes?.let { append(" · ${it} min") }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                                Switch(
                                    checked = svc.isActive,
                                    onCheckedChange = { onToggleServiceActive(svc.id) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                )
                                IconButton(onClick = { serviceToDelete = svc }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete ${svc.name}",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                var newName by remember { mutableStateOf("") }
                var newType by remember { mutableStateOf("UNISEX SALON") }
                var newCity by remember { mutableStateOf(uiState.selectedCity.name) }
                var newArea by remember { mutableStateOf("") }
                var newAddress by remember { mutableStateOf("") }
                var newPhone by remember { mutableStateOf("") }
                var err by remember { mutableStateOf<String?>(null) }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            text = "Register a new salon",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "New submissions enter Pending Review and appear in the Admin Console.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it; err = null },
                            label = { Text("Salon name *") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newType,
                            onValueChange = { newType = it },
                            label = { Text("Salon category") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newCity,
                            onValueChange = { newCity = it },
                            label = { Text("City") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newArea,
                            onValueChange = { newArea = it },
                            label = { Text("Area / Locality *") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newAddress,
                            onValueChange = { newAddress = it },
                            label = { Text("Street address") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = newPhone,
                            onValueChange = { newPhone = it },
                            label = { Text("Contact phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (err != null) {
                        item {
                            Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                if (newName.isBlank() || newArea.isBlank()) {
                                    err = "Enter both salon name and area."
                                } else {
                                    onRegisterSalon(newName, newType, newCity, newArea, newAddress, newPhone)
                                    activeTab = 0
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("owner_register_submit_button"),
                        ) {
                            Text("Submit for verification", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }

    if (showAddServiceDialog) {
        var sName by remember { mutableStateOf("") }
        var sPrice by remember { mutableStateOf("") }
        var sDuration by remember { mutableStateOf("") }
        var sDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = { Text("Add service") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sName, onValueChange = { sName = it }, label = { Text("Service name") }, singleLine = true)
                    OutlinedTextField(
                        value = sPrice,
                        onValueChange = { sPrice = it.filter(Char::isDigit) },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = sDuration,
                        onValueChange = { sDuration = it.filter(Char::isDigit) },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(value = sDesc, onValueChange = { sDesc = it }, label = { Text("Short description") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (sName.isNotBlank()) {
                            onAddService(sName, "haircut", sPrice.toIntOrNull(), sDuration.toIntOrNull(), sDesc)
                            showAddServiceDialog = false
                        }
                    },
                ) { Text("Add", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showAddServiceDialog = false }) { Text("Cancel") }
            },
        )
    }

    serviceToDelete?.let { svc ->
        AlertDialog(
            onDismissRequest = { serviceToDelete = null },
            title = { Text("Remove service?") },
            text = { Text("Remove \"${svc.name}\" from your salon menu?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteService(svc.id)
                        serviceToDelete = null
                    },
                ) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { serviceToDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun OwnerStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = GgTheme.extras.creamSurface,
        border = BorderStroke(1.dp, GgTheme.extras.border),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = GgTheme.extras.espresso)
        }
    }
}
