package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppointmentBooking
import com.example.data.model.Salon
import com.example.data.model.SalonServiceItem
import com.example.data.model.UserSession
import com.example.ui.components.launchGoogleMapsDirections
import com.example.ui.theme.GgTheme
import com.example.viewmodel.BookingResult
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class BookingDateOption(
    val iso: String,
    val label: String,
    val dayName: String,
    val dayNumber: String,
    val monthShort: String,
)

private fun upcomingDates(count: Int = 14): List<BookingDateOption> {
    val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val labelFmt = SimpleDateFormat("EEE, d MMM", Locale.US)
    val dayFmt = SimpleDateFormat("EEE", Locale.US)
    val numFmt = SimpleDateFormat("d", Locale.US)
    val monFmt = SimpleDateFormat("MMM", Locale.US)
    val cal = Calendar.getInstance()
    return List(count) { idx ->
        val d = cal.time
        val dayName = when (idx) {
            0 -> "Today"
            1 -> "Tmrw"
            else -> dayFmt.format(d)
        }
        BookingDateOption(
            iso = isoFmt.format(d),
            label = labelFmt.format(d),
            dayName = dayName,
            dayNumber = numFmt.format(d),
            monthShort = monFmt.format(d),
        ).also {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
    }
}

private val groupedTimeSlots = listOf(
    "Morning" to listOf("09:30 AM", "10:15 AM", "11:00 AM", "11:45 AM"),
    "Afternoon" to listOf("12:30 PM", "02:00 PM", "03:00 PM", "04:00 PM"),
    "Evening" to listOf("05:00 PM", "06:00 PM", "07:00 PM", "08:00 PM"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    salon: Salon,
    userSession: UserSession?,
    bookedSlotsProvider: (salonId: String, dateIso: String) -> Set<String>,
    onBack: () -> Unit,
    onConfirmBooking: (
        salon: Salon,
        selectedServices: List<SalonServiceItem>,
        dateIso: String,
        dateLabel: String,
        timeSlot: String,
        customerName: String,
        customerPhone: String,
        notes: String,
    ) -> BookingResult,
    onViewBookings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val activeServices = remember(salon.id) { salon.services.filter { it.isActive } }
    val dateOptions = remember(salon.policy.maxAdvanceDays) {
        upcomingDates(salon.policy.maxAdvanceDays.coerceIn(3, 30))
    }

    var selectedServiceIds by remember(salon.id) {
        mutableStateOf(activeServices.firstOrNull()?.let { setOf(it.id) } ?: emptySet())
    }
    var selectedDate by remember { mutableStateOf(dateOptions.first()) }
    var selectedTimeSlot by remember { mutableStateOf<String?>(null) }
    var customerName by remember(userSession) { mutableStateOf(userSession?.fullName.orEmpty()) }
    var customerPhone by remember(userSession) { mutableStateOf(userSession?.phone.orEmpty()) }
    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmedBooking by remember { mutableStateOf<AppointmentBooking?>(null) }

    val bookedSlots = bookedSlotsProvider(salon.id, selectedDate.iso)
    val selectedServices = activeServices.filter { it.id in selectedServiceIds }
    val totalPrice = selectedServices.sumOf { it.priceInr ?: 0 }
    val totalDuration = selectedServices.sumOf { it.durationMinutes ?: 30 }

    confirmedBooking?.let { booking ->
        BookingConfirmationView(
            booking = booking,
            onOpenDirections = { launchGoogleMapsDirections(context, salon) },
            onViewBookings = onViewBookings,
            onDone = onBack,
            modifier = modifier,
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("booking_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = GgTheme.extras.espresso,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Book Appointment",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${salon.name} · ${salon.area}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 16.dp,
                    bottom = 120.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Step 1: Select grooming services
                item {
                    StepHeader(step = "1", title = "Select grooming services", subtitle = "Choose one or more services")
                    Spacer(modifier = Modifier.height(10.dp))
                    if (activeServices.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GgTheme.extras.creamSurface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "This salon has not published services yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GgTheme.extras.secondaryText,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeServices.forEach { svc ->
                                val isSelected = svc.id in selectedServiceIds
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            errorMessage = null
                                            selectedServiceIds = if (isSelected) {
                                                selectedServiceIds - svc.id
                                            } else {
                                                selectedServiceIds + svc.id
                                            }
                                        }
                                        .testTag("booking_service_${svc.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) GgTheme.extras.orangeSoft else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else GgTheme.extras.border,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary else GgTheme.extras.softBeige,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = svc.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = svc.durationMinutes?.let { "$it min" } ?: "Duration varies",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = GgTheme.extras.secondaryText,
                                            )
                                        }
                                        Text(
                                            text = svc.priceInr?.let { "₹$it" } ?: "—",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GgTheme.extras.espresso,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 2: Pick Date
                item {
                    StepHeader(step = "2", title = "Pick a date", subtitle = "Available upcoming days")
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dateOptions, key = { it.iso }) { opt ->
                            val selected = opt.iso == selectedDate.iso
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else GgTheme.extras.border,
                                ),
                                modifier = Modifier
                                    .width(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDate = opt
                                        errorMessage = null
                                        if (selectedTimeSlot in bookedSlotsProvider(salon.id, opt.iso)) {
                                            selectedTimeSlot = null
                                        }
                                    }
                                    .testTag("booking_date_${opt.iso}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = opt.dayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White.copy(alpha = 0.85f) else GgTheme.extras.mutedText,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = opt.dayNumber,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = opt.monthShort,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) Color.White.copy(alpha = 0.9f) else GgTheme.extras.secondaryText,
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 3: Pick Time Slot
                item {
                    StepHeader(step = "3", title = "Choose a time slot", subtitle = "For ${selectedDate.label}")
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        groupedTimeSlots.forEach { (period, slots) ->
                            Column {
                                Text(
                                    text = period.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GgTheme.extras.mutedText,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    slots.forEach { slot ->
                                        val isBooked = slot in bookedSlots
                                        val isSelected = selectedTimeSlot == slot && !isBooked
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = when {
                                                isBooked -> GgTheme.extras.softBeige
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                when {
                                                    isBooked -> GgTheme.extras.border
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    else -> GgTheme.extras.border
                                                },
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(enabled = !isBooked) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedTimeSlot = slot
                                                    errorMessage = null
                                                }
                                                .testTag("booking_slot_${slot.replace(" ", "_").replace(":", "")}"),
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = if (isBooked) "$slot · Full" else slot,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = when {
                                                        isBooked -> GgTheme.extras.mutedText
                                                        isSelected -> Color.White
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 4: Contact Details
                item {
                    StepHeader(step = "4", title = "Your details", subtitle = "So the salon can confirm your visit")
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; errorMessage = null },
                            label = { Text("Full name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_name_input"),
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it; errorMessage = null },
                            label = { Text("Phone number *") },
                            placeholder = { Text("+91 98260 00000") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_phone_input"),
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Styling notes (optional)") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GgTheme.extras.creamSurface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "BOOKING SUMMARY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SummaryRow("Salon", salon.name)
                            SummaryRow("Date", selectedDate.label)
                            SummaryRow("Time", selectedTimeSlot ?: "Not selected")
                            SummaryRow(
                                "Services",
                                if (selectedServices.isEmpty()) "None" else selectedServices.joinToString(", ") { it.name },
                            )
                            SummaryRow(
                                "Payment",
                                buildList {
                                    if (salon.policy.payAtSalonAccepted) add("Pay at salon")
                                    if (salon.policy.onlinePaymentAccepted) add("Online")
                                }.ifEmpty { listOf("Pay at salon") }.joinToString(" / "),
                            )
                            SummaryRow(
                                "Cancellation",
                                "Free up to ${salon.policy.freeCancellationHours}h before",
                            )
                            HorizontalDivider(
                                color = GgTheme.extras.border,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Estimated total ($totalDuration min)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "₹$totalPrice",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = GgTheme.extras.espresso,
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    item {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // Sticky Confirm Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, GgTheme.extras.border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column {
                    Text(
                        text = "₹$totalPrice",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GgTheme.extras.espresso,
                    )
                    Text(
                        text = "${selectedServices.size} service · $totalDuration min",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.secondaryText,
                    )
                }
                Button(
                    onClick = {
                        val result = onConfirmBooking(
                            salon,
                            selectedServices,
                            selectedDate.iso,
                            selectedDate.label,
                            selectedTimeSlot.orEmpty(),
                            customerName,
                            customerPhone,
                            notes,
                        )
                        when (result) {
                            is BookingResult.Success -> {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                confirmedBooking = result.booking
                            }
                            is BookingResult.Error -> errorMessage = result.message
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_booking_button"),
                ) {
                    Text(
                        text = "Confirm Booking",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHeader(step: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(GgTheme.extras.orangeSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GgTheme.extras.secondaryText,
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = GgTheme.extras.secondaryText,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun BookingConfirmationView(
    booking: AppointmentBooking,
    onOpenDirections: () -> Unit,
    onViewBookings: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn(animationSpec = spring(dampingRatio = 0.6f)),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(GgTheme.extras.successSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Booking confirmed",
                    tint = GgTheme.extras.success,
                    modifier = Modifier.size(52.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Appointment Confirmed!",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Ref #${booking.id}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GgTheme.extras.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(booking.salonName, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${booking.salonArea}, ${booking.salonCity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
                HorizontalDivider(color = GgTheme.extras.border, modifier = Modifier.padding(vertical = 12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(booking.dateLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(booking.timeSlot, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(modifier = Modifier.height(10.dp))
                SummaryRow("Services", booking.serviceNames.joinToString(", "))
                SummaryRow("Duration", "${booking.totalDurationMinutes} min")
                SummaryRow("Total", "₹${booking.totalPriceInr}")
                SummaryRow("Guest", "${booking.customerName} (${booking.customerPhone})")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onViewBookings,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("view_my_bookings_after_confirm"),
        ) {
            Text("View My Bookings", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onOpenDirections,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GgTheme.extras.espresso),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Outlined.Directions, contentDescription = null, tint = GgTheme.extras.espresso, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Directions", color = GgTheme.extras.espresso)
            }
            OutlinedButton(
                onClick = onDone,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GgTheme.extras.border),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text("Done", color = GgTheme.extras.espresso)
            }
        }
    }
}
