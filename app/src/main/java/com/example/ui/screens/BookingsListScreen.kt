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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialScreenHeader
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun BookingsListScreen(
    uiState: GullyGroomUiState,
    onRefresh: () -> Unit,
    onVisitAction: (visitId: String, action: String, reason: String?) -> Unit,
    onSubmitReview: (visitId: String, rating: Int, comment: String, onResult: (String?) -> Unit) -> Unit,
    onBookAgain: (salonSlug: String) -> Unit,
    onExploreClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showUpcoming by remember { mutableStateOf(true) }
    var cancelTarget by remember { mutableStateOf<AppointmentBooking?>(null) }
    var reviewTarget by remember { mutableStateOf<AppointmentBooking?>(null) }
    val signedIn = uiState.userSession != null

    LaunchedEffect(uiState.userSession?.id) {
        if (signedIn) onRefresh()
    }

    val list = if (showUpcoming) uiState.upcomingBookings else uiState.bookingHistory

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EditorialScreenHeader(
            eyebrow = "Appointments",
            title = "My Bookings",
            subtitle = if (signedIn) "Live status from the GullyGroom server" else "Sign in to manage bookings",
            trailing = {
                if (signedIn) {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh bookings", tint = GgTheme.extras.espresso)
                    }
                }
            },
        )

        if (!signedIn) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.CalendarMonth,
                    title = "Sign in to view bookings",
                    description = "Book appointments, track check-in status, cancel, and leave verified reviews once signed in.",
                    ctaLabel = "Sign in",
                    onCtaClick = onSignInClick,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = showUpcoming,
                            onClick = { showUpcoming = true },
                            label = { Text("Upcoming (${uiState.upcomingBookings.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                        FilterChip(
                            selected = !showUpcoming,
                            onClick = { showUpcoming = false },
                            label = { Text("History (${uiState.bookingHistory.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }

                if (uiState.isLoadingVisits) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (uiState.visitsError != null && list.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.CalendarMonth,
                            title = "Could not load bookings",
                            description = uiState.visitsError,
                            ctaLabel = "Retry",
                            ctaTag = "bookings_retry_button",
                            onCtaClick = onRefresh,
                        )
                    }
                } else if (list.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            icon = Icons.Outlined.CalendarMonth,
                            title = if (showUpcoming) "No upcoming bookings" else "No past bookings yet",
                            description = if (showUpcoming) {
                                "Explore verified salons to pick a live slot and reserve your chair."
                            } else {
                                "Completed and cancelled visits will appear here."
                            },
                            ctaLabel = "Explore salons",
                            onCtaClick = onExploreClick,
                        )
                    }
                } else {
                    items(list, key = { it.id }) { booking ->
                        BookingCard(
                            booking = booking,
                            onCancel = { cancelTarget = booking },
                            onReview = { reviewTarget = booking },
                            onBookAgain = { onBookAgain(booking.salonSlug.ifBlank { booking.salonId }) },
                        )
                    }
                }
            }
        }
    }

    cancelTarget?.let { booking ->
        var reason by remember(booking.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            title = { Text("Cancel booking?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cancel your visit at ${booking.salonName} on ${booking.dateLabel} at ${booking.timeSlot}?")
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onVisitAction(booking.id, "cancel", reason.trim().ifBlank { "Customer cancelled" })
                        cancelTarget = null
                    },
                ) { Text("Cancel visit", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) { Text("Keep") }
            },
        )
    }

    reviewTarget?.let { booking ->
        var rating by remember(booking.id) { mutableIntStateOf(5) }
        var comment by remember(booking.id) { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Rate ${booking.salonName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) MaterialTheme.colorScheme.primary else GgTheme.extras.mutedText,
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it; error = null },
                        label = { Text("Your verified review") },
                        minLines = 3,
                        isError = error != null,
                        supportingText = error?.let { e -> { Text(e) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSubmitReview(booking.id, rating, comment) { err ->
                            if (err != null) error = err else reviewTarget = null
                        }
                    },
                ) { Text("Submit review") }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun BookingCard(
    booking: AppointmentBooking,
    onCancel: () -> Unit,
    onReview: () -> Unit,
    onBookAgain: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GgTheme.extras.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.salonName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = listOfNotNull(booking.dateLabel.ifBlank { null }, booking.timeSlot.ifBlank { null }).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.secondaryText,
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = GgTheme.extras.orangeSoft) {
                    Text(
                        text = booking.status.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (booking.serviceNames.isNotEmpty()) {
                Text(booking.serviceNames.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = buildString {
                        append(booking.stylistName)
                        if (booking.seatNumber != null) append(" · Chair #${booking.seatNumber}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
                Text("₹${booking.totalPriceInr}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }

            if (booking.tokenPaise > 0) {
                Text(
                    text = "Booking fee: ₹${booking.tokenPaise / 100} · ${booking.paymentStatus.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GgTheme.extras.espresso,
                )
            }

            if (booking.history.isNotEmpty()) {
                Text(
                    text = booking.history.last(),
                    style = MaterialTheme.typography.labelSmall,
                    color = GgTheme.extras.mutedText,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (booking.isActive && booking.status != BookingStatus.IN_PROGRESS && booking.status != BookingStatus.CHECKED_IN) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("booking_cancel_${booking.id}"),
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                    }
                }
                if (booking.status == BookingStatus.COMPLETED && !booking.reviewed) {
                    Button(
                        onClick = onReview,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Rate visit")
                    }
                }
                if (!booking.isActive) {
                    OutlinedButton(
                        onClick = onBookAgain,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Book again", color = GgTheme.extras.espresso)
                    }
                }
            }
        }
    }
}
