package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Salon
import com.example.data.model.Stylist
import com.example.data.model.UserSession
import com.example.data.network.VisitQuoteDto
import com.example.data.repository.ApiResult
import com.example.ui.components.EditorialEmptyState
import com.example.ui.theme.GgTheme
import com.example.viewmodel.BookingResult
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private data class BookingDateChip(val iso: String, val label: String)

private fun nextDates(days: Int): List<BookingDateChip> {
    val tz = TimeZone.getTimeZone("Asia/Kolkata")
    val cal = Calendar.getInstance(tz)
    val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
    val lblFmt = SimpleDateFormat("EEE, d MMM", Locale.US).apply { timeZone = tz }
    return (0 until days.coerceIn(1, 14)).map { offset ->
        val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
        BookingDateChip(
            iso = isoFmt.format(c.time),
            label = if (offset == 0) "Today" else lblFmt.format(c.time),
        )
    }
}

private fun formatQuoteTime(iso: String): String {
    val tz = TimeZone.getTimeZone("Asia/Kolkata")
    val parsed = runCatching {
        val cleaned = iso.replace(Regex("\\.\\d+Z$"), "Z")
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(cleaned)
    }.getOrNull() ?: return iso.drop(11).take(5)
    return SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = tz }.format(parsed)
}

@Composable
fun BookingScreen(
    salon: Salon,
    stylists: List<Stylist>,
    preselectedStylistId: String?,
    userSession: UserSession?,
    onFetchShopMeta: suspend (slug: String) -> Pair<Long?, Boolean>,
    onSearchSlots: suspend (shopId: Long, serviceIds: List<Long>, staffId: Long?, dateIso: String) -> ApiResult<List<VisitQuoteDto>>,
    onConfirmBooking: suspend (quote: VisitQuoteDto, instant: Boolean, notes: String) -> BookingResult,
    onBack: () -> Unit,
    onSignInClick: () -> Unit,
    onViewBookings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val dates = remember(salon.policy.maxAdvanceDays) { nextDates(salon.policy.maxAdvanceDays.coerceAtLeast(7)) }

    val selectedServiceIds = remember { mutableStateListOf<String>() }
    var selectedStylistId by remember(preselectedStylistId) { mutableStateOf(preselectedStylistId) }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var notes by remember { mutableStateOf("") }

    var shopNumericId by remember { mutableStateOf<Long?>(salon.shopNumericId) }
    var instantBooking by remember { mutableStateOf(false) }
    var isLoadingMeta by remember { mutableStateOf(false) }
    var isLoadingSlots by remember { mutableStateOf(false) }
    var slotError by remember { mutableStateOf<String?>(null) }
    var availableQuotes by remember { mutableStateOf<List<VisitQuoteDto>>(emptyList()) }
    var selectedQuote by remember { mutableStateOf<VisitQuoteDto?>(null) }

    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var confirmedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(salon.slug, userSession?.id) {
        if (userSession != null) {
            isLoadingMeta = true
            val (id, instant) = onFetchShopMeta(salon.slug)
            shopNumericId = id ?: salon.shopNumericId
            instantBooking = instant
            isLoadingMeta = false
        }
    }

    LaunchedEffect(shopNumericId, selectedServiceIds.toList(), selectedStylistId, selectedDate.iso, userSession?.id) {
        val sid = shopNumericId
        val svcLongs = selectedServiceIds.mapNotNull { it.toLongOrNull() }
        selectedQuote = null
        slotError = null
        if (userSession == null || sid == null || svcLongs.isEmpty()) {
            availableQuotes = emptyList()
            return@LaunchedEffect
        }
        isLoadingSlots = true
        when (val res = onSearchSlots(sid, svcLongs, selectedStylistId?.toLongOrNull(), selectedDate.iso)) {
            is ApiResult.Success -> {
                availableQuotes = res.data
                if (res.data.isEmpty()) slotError = "No live slots available on ${selectedDate.label}."
            }
            is ApiResult.Error -> {
                availableQuotes = emptyList()
                slotError = res.message
            }
        }
        isLoadingSlots = false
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
            Column {
                Text("Book appointment", style = MaterialTheme.typography.titleMedium)
                Text(salon.name, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
            }
        }

        if (userSession == null) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.Lock,
                    title = "Sign in to reserve a slot",
                    description = "Real-time availability, quotes, and appointment holds require an authenticated customer account.",
                    ctaLabel = "Sign in",
                    onCtaClick = onSignInClick,
                )
            }
            return@Column
        }

        if (confirmedId != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = GgTheme.extras.success, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (instantBooking) "Slot held · payment pending" else "Booking requested",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Visit ID: ${confirmedId!!.take(8).uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onViewBookings,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) { Text("View my bookings") }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text("1. SELECT SERVICES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (salon.services.isEmpty()) {
                item {
                    Text(
                        "No bookable services returned by the server for this salon yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.secondaryText,
                    )
                }
            } else {
                items(salon.services, key = { it.id }) { svc ->
                    val selected = svc.id in selectedServiceIds
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) GgTheme.extras.orangeSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else GgTheme.extras.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = svc.isActive) {
                                if (selected) selectedServiceIds.remove(svc.id) else selectedServiceIds.add(svc.id)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(svc.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = svc.unavailableReason ?: buildString {
                                        if (svc.durationMinutes != null) append("${svc.durationMinutes} min")
                                        if (svc.bufferMinutes > 0) append(" + ${svc.bufferMinutes}m cleanup")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (svc.unavailableReason != null) MaterialTheme.colorScheme.error else GgTheme.extras.secondaryText,
                                )
                            }
                            Text(
                                text = svc.priceInr?.let { "₹$it" } ?: "—",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            if (stylists.isNotEmpty()) {
                item {
                    Text("2. PREFERRED BARBER", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedStylistId == null,
                                onClick = { selectedStylistId = null },
                                label = { Text("Any available") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GgTheme.extras.espresso,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                        items(stylists, key = { it.id }) { st ->
                            FilterChip(
                                selected = selectedStylistId == st.id,
                                onClick = { selectedStylistId = st.id },
                                label = { Text(st.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GgTheme.extras.espresso,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            }

            item {
                Text("3. CHOOSE DATE & LIVE SLOT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dates, key = { it.iso }) { d ->
                        FilterChip(
                            selected = selectedDate.iso == d.iso,
                            onClick = { selectedDate = d },
                            label = { Text(d.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            item {
                when {
                    isLoadingMeta || isLoadingSlots -> {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    selectedServiceIds.isEmpty() -> {
                        Text("Select at least one service to load live server slots.", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                    }
                    shopNumericId == null -> {
                        Text("This salon is not currently ready for online booking.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    slotError != null -> {
                        Text(slotError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    else -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableQuotes) { quote ->
                                val timeLbl = quote.pick.start?.let(::formatQuoteTime) ?: "Slot"
                                val active = selectedQuote == quote
                                FilterChip(
                                    selected = active,
                                    onClick = { selectedQuote = quote; submitError = null },
                                    label = { Text(timeLbl) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            selectedQuote?.let { q ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GgTheme.extras.creamSurface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Live Server Quote", style = MaterialTheme.typography.titleSmall)
                            }
                            Text("Barber: ${q.barber} · Chair #${q.seat}", style = MaterialTheme.typography.bodySmall)
                            Text("Service Total: ₹${q.price.toInt()}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            if (q.token > 0) {
                                Text("Online Booking Fee: ₹${q.token / 100} (Razorpay)", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.espresso)
                            }
                            Text("Due at Salon: ₹${q.atSalon.toInt()}", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 300) notes = it },
                    label = { Text("Notes for your barber (optional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (submitError != null) {
                item {
                    Text(submitError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                enabled = selectedQuote != null && !isSubmitting,
                onClick = {
                    val q = selectedQuote ?: return@Button
                    scope.launch {
                        isSubmitting = true
                        submitError = null
                        when (val res = onConfirmBooking(q, instantBooking, notes)) {
                            is BookingResult.Success -> confirmedId = res.bookingId
                            is BookingResult.Error -> submitError = res.message
                        }
                        isSubmitting = false
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
                    .testTag("booking_confirm_button"),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (instantBooking) "Hold slot & continue" else "Request appointment",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
