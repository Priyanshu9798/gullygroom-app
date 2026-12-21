package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CityOption
import com.example.data.model.Salon
import com.example.data.model.SalonReview
import com.example.data.model.Stylist
import com.example.ui.components.SalonStatusBadge
import com.example.ui.components.StarRatingBadge
import com.example.ui.theme.GgTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SalonDetailScreen(
    salon: Salon,
    stylists: List<Stylist>,
    reviews: List<SalonReview>,
    averageRating: Double?,
    city: CityOption,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onCopyAddress: (String) -> Unit,
    onBookClick: (stylistId: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    fun copySalonAddress() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Salon address", salon.fullAddress))
        onCopyAddress("Address copied to clipboard")
    }
    val images = salon.imageResIds.ifEmpty { listOf(R.drawable.img_salon_papermind_1797772104247) }
    val pagerState = rememberPagerState(pageCount = { images.size })
    val activeServices = salon.services.filter { it.isActive }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 114.dp),
        ) {
            // Carousel header with floating Back & Save buttons
            item {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10.6f)) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        Image(
                            painter = painterResource(id = images[page]),
                            contentDescription = "${salon.name} photo ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(shape = CircleShape, color = Color(0xEBFFFFFF), shadowElevation = 3.dp) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = GgTheme.extras.espresso)
                            }
                        }
                        Surface(shape = CircleShape, color = Color(0xEBFFFFFF), shadowElevation = 3.dp) {
                            IconButton(onClick = onToggleSave, modifier = Modifier.testTag("detail_save_button")) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isSaved) stringResource(R.string.cd_unsave_salon) else stringResource(R.string.cd_save_salon),
                                    tint = if (isSaved) MaterialTheme.colorScheme.primary else GgTheme.extras.espresso,
                                )
                            }
                        }
                    }
                    if (images.size > 1) {
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(images.size) { idx ->
                                val active = pagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (active) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.7f)),
                                )
                            }
                        }
                    }
                }
            }

            // Core identity & ratings
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(salon.categoryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            StarRatingBadge(
                                rating = averageRating ?: salon.ratingAverage,
                                reviewCount = if (reviews.isNotEmpty()) reviews.size else salon.reviewCount.toInt(),
                            )
                        }
                        SalonStatusBadge(status = salon.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(salon.name, style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = GgTheme.extras.secondaryText, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(salon.fullAddress, style = MaterialTheme.typography.bodyMedium, color = GgTheme.extras.secondaryText)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = GgTheme.extras.mutedText, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = salon.openingHours ?: stringResource(R.string.hours_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (salon.openingHours != null) MaterialTheme.colorScheme.onSurface else GgTheme.extras.mutedText,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(salon.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)

                    if (salon.facilities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            salon.facilities.forEach { facility ->
                                Surface(shape = RoundedCornerShape(50), color = GgTheme.extras.creamSurface, border = BorderStroke(1.dp, GgTheme.extras.border)) {
                                    Text(facility, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = GgTheme.extras.espresso, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }

                    salon.holidayNotice?.let { notice ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(14.dp), color = GgTheme.extras.warningSoft, border = BorderStroke(1.dp, Color(0xFFE7C580)), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.EventNote, contentDescription = null, tint = Color(0xFF9E6B12), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Holiday hours (${notice.dateRange}): ${notice.reason}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B480C))
                            }
                        }
                    }
                }
            }

            // Stylists Carousel
            if (stylists.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                            Text("OUR TEAM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Meet the Stylists", style = MaterialTheme.typography.headlineSmall)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(stylists, key = { it.id }) { st ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier
                                        .width(196.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onBookClick(st.id) },
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier.size(40.dp).clip(CircleShape).background(GgTheme.extras.orangeSoft),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(st.name.take(1).uppercase(Locale.US), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(st.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                                Text("${st.experienceYears} yrs exp", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp), color = GgTheme.extras.mutedText)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(st.specialty, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = GgTheme.extras.espresso)
                                        if (st.bio.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(st.bio, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText, maxLines = 2)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Book with ${st.name.substringBefore(" ")} →", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Service Menu
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    HorizontalDivider(color = GgTheme.extras.border)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("SERVICES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Service Menu (${activeServices.size})", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            if (activeServices.isEmpty()) {
                item {
                    Text("Service menu not published yet.", style = MaterialTheme.typography.bodyMedium, color = GgTheme.extras.mutedText, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
                }
            } else {
                items(activeServices, key = { it.id }) { svc ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(svc.name, style = MaterialTheme.typography.titleSmall)
                                Text(svc.description, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                                svc.durationMinutes?.let {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = GgTheme.extras.mutedText, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$it min", style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.mutedText)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(svc.priceInr?.let { "₹$it" } ?: "—", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GgTheme.extras.espresso)
                        }
                    }
                }
            }

            // Booking Policy Breakdown
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp).padding(top = 20.dp)) {
                    Surface(shape = RoundedCornerShape(18.dp), color = GgTheme.extras.creamSurface, border = BorderStroke(1.dp, GgTheme.extras.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Policy, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Booking & Cancellation Policy", style = MaterialTheme.typography.titleMedium)
                            }
                            PolicyLine("Advance window", "Book up to ${salon.policy.maxAdvanceDays} days ahead")
                            PolicyLine("Minimum notice", "${salon.policy.minAdvanceMinutes} min before slot")
                            PolicyLine("Free cancellation", "Up to ${salon.policy.freeCancellationHours} hours before")
                            PolicyLine("Cleanup buffer", "${salon.policy.cleanupBufferMinutes} min between visits")
                            PolicyLine("Late arrival grace", "${salon.policy.lateGraceMinutes} min")
                            PolicyLine("Walk-ins", if (salon.policy.walkInsAccepted) "Accepted" else "Appointment only")
                            PolicyLine(
                                "Payment modes",
                                buildList {
                                    if (salon.policy.payAtSalonAccepted) add("Pay at Salon")
                                    if (salon.policy.onlinePaymentAccepted) add("UPI / Card (gateway pending)")
                                }.ifEmpty { listOf("Pay at Salon") }.joinToString(", "),
                            )
                        }
                    }
                }
            }

            // Weekly Business Hours
            if (salon.weeklyHours.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 18.dp).padding(top = 18.dp)) {
                        Text("WEEKLY HOURS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, GgTheme.extras.border), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                salon.weeklyHours.forEach { day ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(day.dayName, style = MaterialTheme.typography.labelLarge, color = GgTheme.extras.espresso)
                                        Text(
                                            text = if (day.isClosed) "Closed" else day.hours,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (day.isClosed) MaterialTheme.colorScheme.error else GgTheme.extras.secondaryText,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Verified Customer Reviews
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp).padding(top = 20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("REVIEWS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Customer Feedback", style = MaterialTheme.typography.headlineSmall)
                        }
                        StarRatingBadge(
                            rating = averageRating ?: salon.ratingAverage,
                            reviewCount = if (reviews.isNotEmpty()) reviews.size else salon.reviewCount.toInt(),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            if (reviews.isEmpty()) {
                item {
                    Text(
                        "No reviews yet — complete a visit to share the first rating.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.mutedText,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            } else {
                items(reviews, key = { it.id }) { rev ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(rev.customerName, style = MaterialTheme.typography.titleSmall)
                                Text(rev.dateLabel, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.mutedText)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row {
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < rev.rating) Color(0xFFD9820B) else GgTheme.extras.softBeige,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
                            rev.reply?.takeIf { it.isNotBlank() }?.let { reply ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GgTheme.extras.creamSurface,
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "SALON REPLY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(reply, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.espresso)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Visit & Contact Card (no Google Maps dependency)
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 22.dp)) {
                    Text("VISIT & CONTACT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Find ${salon.name}", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GgTheme.extras.creamSurface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${salon.area}, ${salon.city}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = salon.fullAddress.ifBlank { "${salon.area}, ${city.name}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                    )
                                }
                            }
                            if (salon.phone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = null,
                                        tint = GgTheme.extras.espresso,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = salon.phone,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = GgTheme.extras.espresso,
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { copySalonAddress() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GgTheme.extras.border),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_copy_address_button"),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = GgTheme.extras.espresso, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy full address", color = GgTheme.extras.espresso)
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Action Bar
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, GgTheme.extras.border),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        if (salon.phone.isNotBlank()) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${salon.phone}"))) }
                        } else {
                            copySalonAddress()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GgTheme.extras.espresso),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("detail_call_button"),
                ) {
                    Icon(
                        imageVector = if (salon.phone.isNotBlank()) Icons.Outlined.Call else Icons.Outlined.ContentCopy,
                        contentDescription = if (salon.phone.isNotBlank()) "Call ${salon.name}" else stringResource(R.string.cd_copy_address),
                        tint = GgTheme.extras.espresso,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (salon.phone.isNotBlank()) "Call salon" else "Address", color = GgTheme.extras.espresso, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onBookClick(null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1.35f).height(48.dp).testTag("detail_book_button"),
                ) {
                    Text("Book now", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun PolicyLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = GgTheme.extras.secondaryText)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = GgTheme.extras.espresso)
    }
}
