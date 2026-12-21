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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BackendCategories
import com.example.data.model.BookingStatus
import com.example.data.model.SalonPolicy
import com.example.data.model.SalonServiceItem
import com.example.data.model.SalonStatus
import com.example.data.model.Stylist
import com.example.data.model.UserRole
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.SalonStatusBadge
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

private enum class OwnerTab(val label: String) {
    BOOKINGS("Visits"),
    READINESS("Readiness"),
    SERVICES("Services"),
    TEAM("Team"),
    CHAIRS("Chairs"),
    REPUTATION("Reputation"),
}

@Composable
fun OwnerWorkspaceScreen(
    uiState: GullyGroomUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onVisitAction: (visitId: String, action: String, reason: String?) -> Unit,
    onRegisterSalon: (name: String, type: String, email: String, phone: String, desc: String, onResult: (String?) -> Unit) -> Unit,
    onSubmitForReview: () -> Unit,
    onTogglePause: (pause: Boolean) -> Unit,
    onAddService: (name: String, category: String, price: Int, duration: Int, desc: String) -> Unit,
    onArchiveService: (SalonServiceItem) -> Unit,
    onAddStylist: (name: String, specialty: String, years: Int, bio: String) -> Unit,
    onToggleStylistStatus: (Stylist, String) -> Unit,
    onAddChair: (number: Int, name: String) -> Unit,
    onUpdatePolicy: (SalonPolicy, (String?) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(OwnerTab.BOOKINGS) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var showAddStylistDialog by remember { mutableStateOf(false) }
    var showAddChairDialog by remember { mutableStateOf(false) }

    val session = uiState.userSession
    val isOwner = session?.role == UserRole.OWNER || session?.role == UserRole.ADMIN
    val salon = uiState.ownerSalon

    LaunchedEffect(session?.id) {
        if (isOwner) onRefresh()
    }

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
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = GgTheme.extras.espresso)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Owner Workspace", style = MaterialTheme.typography.headlineSmall)
                Text(
                    salon?.name ?: "Connect your salon to the backend",
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
            }
            if (isOwner) {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh workspace", tint = GgTheme.extras.espresso)
                }
            }
        }

        if (!isOwner) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.Storefront,
                    title = "Salon Owner account required",
                    description = "Sign in or register as a Salon Owner to manage listings, chairs, staff, services, and visits.",
                )
            }
            return@Column
        }

        if (uiState.isLoadingOwner && salon == null) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Column
        }

        if (uiState.ownerError != null && salon == null) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.ErrorOutline,
                    title = "Could not load workspace",
                    description = uiState.ownerError,
                    ctaLabel = "Retry",
                    ctaTag = "owner_retry_button",
                    onCtaClick = onRefresh,
                )
            }
            return@Column
        }

        if (salon == null) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.Storefront,
                    title = "No salon registered yet",
                    description = "Create your salon draft on the GullyGroom backend to configure services, barbers, chairs, and hours.",
                    ctaLabel = "Create salon draft",
                    onCtaClick = { showRegisterDialog = true },
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(salon.name, style = MaterialTheme.typography.titleMedium)
                                    Text(salon.categoryLabel, style = MaterialTheme.typography.labelSmall, color = GgTheme.extras.secondaryText)
                                }
                                SalonStatusBadge(status = salon.status)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (salon.status == SalonStatus.DRAFT || salon.status == SalonStatus.REJECTED) {
                                    Button(
                                        onClick = onSubmitForReview,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("Submit for review") }
                                } else if (salon.status == SalonStatus.ACTIVE) {
                                    OutlinedButton(
                                        onClick = { onTogglePause(true) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("Pause listing") }
                                } else if (salon.status == SalonStatus.PAUSED) {
                                    Button(
                                        onClick = { onTogglePause(false) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("Resume listing") }
                                }
                                OutlinedButton(
                                    onClick = { showRegisterDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp),
                                ) { Text("New") }
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OwnerTab.entries) { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = { Text(tab.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }

                when (activeTab) {
                    OwnerTab.BOOKINGS -> {
                        val visits = uiState.ownerBookings()
                        if (visits.isEmpty()) {
                            item {
                                Text("No customer visits recorded for this salon yet.", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                            }
                        } else {
                            items(visits, key = { it.id }) { v ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(v.customerName.ifBlank { "Customer" }, style = MaterialTheme.typography.titleSmall)
                                            Text(v.status.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Text("${v.dateLabel} · ${v.timeSlot} · ${v.serviceNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            when (v.status) {
                                                BookingStatus.AWAITING_APPROVAL -> {
                                                    Button(onClick = { onVisitAction(v.id, "approve", null) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Approve") }
                                                    OutlinedButton(onClick = { onVisitAction(v.id, "decline", "Slot unavailable") }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Decline") }
                                                }
                                                BookingStatus.CONFIRMED -> {
                                                    Button(onClick = { onVisitAction(v.id, "checkin", null) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Check in") }
                                                    OutlinedButton(onClick = { onVisitAction(v.id, "noshow", "No show") }, modifier = Modifier.weight(1f).height(48.dp)) { Text("No-show") }
                                                }
                                                BookingStatus.CHECKED_IN -> {
                                                    Button(onClick = { onVisitAction(v.id, "start", null) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Start service") }
                                                }
                                                BookingStatus.IN_PROGRESS -> {
                                                    Button(onClick = { onVisitAction(v.id, "finish", null) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Finish") }
                                                }
                                                else -> Unit
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OwnerTab.READINESS -> {
                        val readiness = uiState.ownerReadiness
                        if (readiness == null) {
                            item { Text("Readiness checks loading…", style = MaterialTheme.typography.bodySmall) }
                        } else {
                            items(readiness.checks, key = { it.code }) { chk ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (chk.ready) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (chk.ready) GgTheme.extras.success else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(chk.code, style = MaterialTheme.typography.titleSmall)
                                            Text(chk.message, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OwnerTab.SERVICES -> {
                        item {
                            Button(onClick = { showAddServiceDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add service")
                            }
                        }
                        items(salon.services, key = { it.id }) { svc ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GgTheme.extras.border),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(svc.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${svc.categoryId} · ₹${svc.priceInr ?: 0} · ${svc.durationMinutes ?: 0}m", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                    }
                                    IconButton(onClick = { onArchiveService(svc) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Archive service", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    OwnerTab.TEAM -> {
                        item {
                            Button(onClick = { showAddStylistDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add staff member")
                            }
                        }
                        val team = uiState.stylistsForSalon(salon.id, includeInactive = true)
                        items(team, key = { it.id }) { st ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GgTheme.extras.border),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${st.level} · ${st.specialty.ifBlank { "General" }} · ${st.experienceYears}y", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                    }
                                    TextButton(onClick = { onToggleStylistStatus(st, if (st.isActive) "INACTIVE" else "ACTIVE") }) {
                                        Text(if (st.isActive) "Pause" else "Activate")
                                    }
                                }
                            }
                        }
                    }

                    OwnerTab.CHAIRS -> {
                        item {
                            Button(onClick = { showAddChairDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add chair")
                            }
                        }
                        items(uiState.ownerChairs, key = { it.id }) { chair ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GgTheme.extras.border),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Chair #${chair.number} · ${chair.name}", style = MaterialTheme.typography.titleSmall)
                                        Text(chair.status, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                    }
                                }
                            }
                        }
                    }

                    OwnerTab.REPUTATION -> {
                        val rep = uiState.ownerReputation
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GgTheme.extras.border),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Verified Reputation (30 Days)", style = MaterialTheme.typography.titleSmall)
                                    if (rep == null) {
                                        Text("Loading reputation report from backend…", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                    } else {
                                        Text("Lifetime Rating: ${rep.lifetimeAverage?.let { "%.2f".format(it) } ?: "—"} (${rep.lifetimeVotes} votes)", style = MaterialTheme.typography.bodyMedium)
                                        Text("30-Day Rating: ${rep.periodAverage?.let { "%.2f".format(it) } ?: "—"} (${rep.periodVotes} votes)", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                        Text("Awaiting Owner Replies: ${rep.awaitingReplies}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        var name by remember { mutableStateOf("") }
        var shopType by remember { mutableStateOf("UNISEX") }
        var email by remember { mutableStateOf(session?.email.orEmpty()) }
        var phone by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            title = { Text("Create salon draft") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Salon name") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("UNISEX", "GENTS", "LADIES", "BARBER_SHOP")) { t ->
                            FilterChip(selected = shopType == t, onClick = { shopType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Contact email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onRegisterSalon(name, shopType, email, phone, desc) { error ->
                            if (error != null) err = error else showRegisterDialog = false
                        }
                    },
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showRegisterDialog = false }) { Text("Cancel") } },
        )
    }

    if (showAddServiceDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(BackendCategories.all.first().id) }
        var price by remember { mutableStateOf("250") }
        var duration by remember { mutableStateOf("30") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = { Text("Add service") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service name") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BackendCategories.all) { c ->
                            FilterChip(selected = category == c.id, onClick = { category = c.id }, label = { Text(c.shortLabel) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (₹)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit) }, label = { Text("Mins") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddService(name, category, price.toIntOrNull() ?: 0, duration.toIntOrNull() ?: 30, desc)
                        showAddServiceDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddServiceDialog = false }) { Text("Cancel") } },
        )
    }

    if (showAddStylistDialog) {
        var name by remember { mutableStateOf("") }
        var spec by remember { mutableStateOf("") }
        var years by remember { mutableStateOf("3") }
        var bio by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddStylistDialog = false },
            title = { Text("Add staff member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialization") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = years, onValueChange = { years = it.filter(Char::isDigit) }, label = { Text("Experience (years)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddStylist(name, spec, years.toIntOrNull() ?: 0, bio)
                        showAddStylistDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddStylistDialog = false }) { Text("Cancel") } },
        )
    }

    if (showAddChairDialog) {
        var number by remember { mutableStateOf("${uiState.ownerChairs.size + 1}") }
        var name by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddChairDialog = false },
            title = { Text("Add chair (1–4)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = number, onValueChange = { number = it.filter(Char::isDigit).take(1) }, label = { Text("Chair number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Chair label") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && (number.toIntOrNull() in 1..4),
                    onClick = {
                        onAddChair(number.toInt(), name)
                        showAddChairDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddChairDialog = false }) { Text("Cancel") } },
        )
    }
}
