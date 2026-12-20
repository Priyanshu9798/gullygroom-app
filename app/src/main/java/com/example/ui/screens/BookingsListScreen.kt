package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun BookingsListScreen(
    uiState: GullyGroomUiState,
    onCancelBooking: (String) -> Unit,
    onBookAgain: (salonId: String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }
    var bookingToCancel by remember { mutableStateOf<AppointmentBooking?>(null) }

    val items = if (showHistory) uiState.bookingHistory else uiState.upcomingBookings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(
                text = "My Bookings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${uiState.upcomingBookings.size} upcoming appointment${if (uiState.upcomingBookings.size == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = GgTheme.extras.secondaryText,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showHistory,
                    onClick = { showHistory = false },
                    label = { Text("Upcoming (${uiState.upcomingBookings.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("bookings_tab_upcoming"),
                )
                FilterChip(
                    selected = showHistory,
                    onClick = { showHistory = true },
                    label = { Text("History (${uiState.bookingHistory.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GgTheme.extras.espresso,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("bookings_tab_history"),
                )
            }
        }

        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventBusy,
                    contentDescription = null,
                    tint = GgTheme.extras.mutedText,
                    modifier = Modifier.size(52.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (showHistory) "No past bookings" else "No upcoming bookings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (showHistory) {
                        "Cancelled or completed visits will appear here."
                    } else {
                        "Pick a neighbourhood salon, select your grooming services, and reserve a time slot."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = GgTheme.extras.secondaryText,
                    textAlign = TextAlign.Center,
                )
                if (!showHistory) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bookings_explore_cta"),
                    ) {
                        Text("Find a salon")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items, key = { it.id }) { booking ->
                    val isConfirmed = booking.status == BookingStatus.CONFIRMED
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "REF #${booking.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = booking.salonName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${booking.salonArea}, ${booking.salonCity}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isConfirmed) GgTheme.extras.successSoft else GgTheme.extras.errorSoft,
                                ) {
                                    Text(
                                        text = booking.status.label,
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                                        color = if (isConfirmed) GgTheme.extras.success else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = GgTheme.extras.softBeige,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = GgTheme.extras.espresso, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(booking.dateLabel, style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.width(14.dp))
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = GgTheme.extras.espresso, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(booking.timeSlot, style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = booking.serviceNames.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.secondaryText,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "₹${booking.totalPriceInr}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GgTheme.extras.espresso,
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isConfirmed) {
                                    OutlinedButton(
                                        onClick = {
                                            val uri = Uri.parse(
                                                "geo:${booking.salonLatitude},${booking.salonLongitude}?q=${booking.salonLatitude},${booking.salonLongitude}(${Uri.encode(booking.salonName)})",
                                            )
                                            val fallback = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://www.google.com/maps/search/?api=1&query=${booking.salonLatitude},${booking.salonLongitude}"),
                                            )
                                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                setPackage("com.google.android.apps.maps")
                                            }
                                            context.startActivity(if (intent.resolveActivity(context.packageManager) != null) intent else fallback)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, GgTheme.extras.espresso),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Outlined.Directions, contentDescription = null, tint = GgTheme.extras.espresso, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Directions", color = GgTheme.extras.espresso)
                                    }
                                    OutlinedButton(
                                        onClick = { bookingToCancel = booking },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    Button(
                                        onClick = { onBookAgain(booking.salonId) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                    ) {
                                        Text("Book again")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    bookingToCancel?.let { b ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("Cancel appointment?") },
            text = { Text("Cancel your booking at ${b.salonName} on ${b.dateLabel} at ${b.timeSlot}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancelBooking(b.id)
                        bookingToCancel = null
                    },
                ) { Text("Cancel booking", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) { Text("Keep booking") }
            },
        )
    }
}
