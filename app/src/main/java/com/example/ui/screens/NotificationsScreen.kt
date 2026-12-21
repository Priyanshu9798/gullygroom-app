package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NotificationCategory
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialScreenHeader
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun NotificationsScreen(
    uiState: GullyGroomUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onOpenBooking: () -> Unit,
    onOpenSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(NotificationCategory.ALL) }
    val signedIn = uiState.userSession != null

    LaunchedEffect(uiState.userSession?.id) {
        if (signedIn) onRefresh()
    }

    val filtered = uiState.notifications.filter { n ->
        selectedCategory == NotificationCategory.ALL || n.category.equals(selectedCategory.label, ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EditorialScreenHeader(
            eyebrow = "Inbox",
            title = "Notifications",
            subtitle = if (signedIn) "Booking updates, reminders & receipts" else "Sign in to view your live inbox",
            trailing = {
                Row {
                    if (signedIn) {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh inbox", tint = GgTheme.extras.espresso)
                        }
                    }
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = GgTheme.extras.espresso,
                        )
                    }
                }
            },
        )

        if (!signedIn) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.NotificationsOff,
                    title = "Sign in to see updates",
                    description = "Your real-time booking alerts, reminders, and review updates sync from the backend after sign-in.",
                    ctaLabel = "Sign in",
                    onCtaClick = onOpenSignIn,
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
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Email booking reminders", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Receive reminders before upcoming visits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.secondaryText,
                                )
                            }
                            Switch(
                                checked = uiState.remindersEnabled,
                                onCheckedChange = onToggleReminders,
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NotificationCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        if (uiState.unreadNotificationCount > 0) {
                            TextButton(onClick = onMarkAllRead) { Text("Mark all") }
                        }
                    }
                }

                if (uiState.notificationsError != null && filtered.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.NotificationsOff,
                            title = "Could not load notifications",
                            description = uiState.notificationsError,
                            ctaLabel = "Retry",
                            ctaTag = "notifications_retry_button",
                            onCtaClick = onRefresh,
                        )
                    }
                } else if (filtered.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.NotificationsOff,
                            title = "All caught up",
                            description = "No backend notifications in this category yet.",
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (item.isRead) MaterialTheme.colorScheme.surface else GgTheme.extras.orangeSoft.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, if (item.isRead) GgTheme.extras.border else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!item.isRead) onMarkRead(item.id)
                                    if (item.relatedBookingId != null) onOpenBooking()
                                },
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                if (!item.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(item.timestampLabel, style = MaterialTheme.typography.labelSmall, color = GgTheme.extras.mutedText)
                                    }
                                    Text(
                                        item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold),
                                    )
                                    if (item.message.isNotBlank()) {
                                        Text(item.message, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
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
