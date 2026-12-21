package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppointmentBooking
import com.example.data.model.Salon
import com.example.ui.components.AnimatedBarberHero
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.HowItWorksSection
import com.example.ui.components.OwnerPromoBanner
import com.example.ui.components.SalonCard
import com.example.ui.components.SalonCardSkeleton
import com.example.ui.components.SectionEyebrowHeading
import com.example.ui.components.ServiceCategoryCard
import com.example.ui.components.TrustIndicatorRow
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun HomeScreen(
    uiState: GullyGroomUiState,
    onCityClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBookingsClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onAreaQuickClick: (String) -> Unit,
    onViewAllSalons: () -> Unit,
    onOpenSalon: (Salon) -> Unit,
    onBookSalon: (Salon) -> Unit,
    onToggleSave: (String) -> Unit,
    onListYourSalonClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { contentVisible = true }

    val pulseTransition = rememberInfiniteTransition(label = "unread_dot_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (uiState.reducedMotion || uiState.unreadNotificationCount == 0) 1f else 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "unread_scale",
    )

    val nextBooking = uiState.upcomingBookings.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Brand Header + City Selector + Notification Centre badge
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF4E6))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    BrandLogoMark(size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                letterSpacing = (-0.2).sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onCityClick)
                                .padding(end = 6.dp, top = 2.dp, bottom = 2.dp)
                                .testTag("city_selector_button"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = stringResource(R.string.cd_city_selector),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = uiState.selectedCity.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = GgTheme.extras.espresso,
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = GgTheme.extras.secondaryText,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                        ) {
                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier.testTag("header_notifications_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = GgTheme.extras.espresso,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        if (uiState.unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-2).dp, y = 2.dp)
                                    .scale(pulseScale)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = uiState.unreadNotificationCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                    ) {
                        IconButton(
                            onClick = onProfileClick,
                            modifier = Modifier.testTag("header_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = stringResource(R.string.cd_profile),
                                tint = GgTheme.extras.espresso,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                    }
                }
            }
        }

        // Animated Editorial Barber Hero with user-supplied artwork
        item {
            AnimatedBarberHero(
                searchQuery = uiState.searchQuery,
                cityName = uiState.selectedCity.name,
                salonCount = uiState.citySalons.size,
                onSearchQueryChange = onSearchQueryChange,
                onSubmitSearch = onSubmitSearch,
                reducedMotion = uiState.reducedMotion,
            )
        }

        // Active Upcoming Booking Shortcut Card
        if (nextBooking != null) {
            item {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(350)) + slideInVertically { it / 4 },
                ) {
                    UpcomingBookingBanner(
                        booking = nextBooking,
                        onClick = onBookingsClick,
                        modifier = Modifier
                            .padding(horizontal = 18.dp)
                            .padding(top = 10.dp),
                    )
                }
            }
        }

        // Quick Neighbourhood Pills (shown only when backend returns areas for the city)
        if (uiState.selectedCity.areas.isNotEmpty()) {
            item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
            ) {
                Text(
                    text = "POPULAR AREAS IN ${uiState.selectedCity.name.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GgTheme.extras.mutedText,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.selectedCity.areas) { area ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onAreaQuickClick(area) }
                                .testTag("home_area_${area.lowercase().replace(" ", "_")}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = area,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GgTheme.extras.espresso,
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // Explore Services 3x2 Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 22.dp),
            ) {
                SectionEyebrowHeading(
                    eyebrow = stringResource(R.string.explore_services_eyebrow),
                    title = stringResource(R.string.explore_services_title),
                    subtitle = stringResource(R.string.explore_services_subtitle),
                )
                Spacer(modifier = Modifier.height(14.dp))
                val rows = uiState.categories.chunked(3)
                rows.forEachIndexed { idx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { category ->
                            ServiceCategoryCard(
                                category = category,
                                selected = uiState.selectedCategoryId == category.id,
                                onClick = { onCategoryClick(category.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (idx < rows.lastIndex) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        // Featured Salons in Selected City
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 24.dp, bottom = 12.dp),
            ) {
                SectionEyebrowHeading(
                    eyebrow = stringResource(R.string.featured_eyebrow),
                    title = stringResource(R.string.featured_title_format, uiState.selectedCity.name),
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = onViewAllSalons,
                )
            }
        }

        if (uiState.isLoadingInitial || uiState.isLoadingShops) {
            items(2) {
                SalonCardSkeleton(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                )
            }
        } else if (uiState.shopsError != null && uiState.featuredSalons.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Could not load salons", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = uiState.shopsError,
                            style = MaterialTheme.typography.bodySmall,
                            color = GgTheme.extras.secondaryText,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("home_retry_button"),
                            ) { Text("Retry") }
                            OutlinedButton(
                                onClick = onProfileClick,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) { Text("Server settings") }
                        }
                    }
                }
            }
        } else if (uiState.featuredSalons.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("No salons published yet", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Verified salons returned by your backend will appear here automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                }
            }
        } else {
            items(uiState.featuredSalons, key = { it.id }) { salon ->
                SalonCard(
                    salon = salon,
                    isSaved = salon.slug in uiState.savedSalonIds || salon.id in uiState.savedSalonIds,
                    onToggleSave = { onToggleSave(salon.slug) },
                    onViewDetails = { onOpenSalon(salon) },
                    onBookNow = { onBookSalon(salon) },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                )
            }
        }

        // Trust Indicators
        item {
            TrustIndicatorRow(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .padding(top = 18.dp),
            )
        }

        // How GullyGroom Works
        item {
            HowItWorksSection(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .padding(top = 16.dp),
            )
        }

        // Owner Promotional Banner
        item {
            OwnerPromoBanner(
                onListSalonClick = onListYourSalonClick,
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .padding(top = 18.dp),
            )
        }
    }
}

@Composable
private fun UpcomingBookingBanner(
    booking: AppointmentBooking,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_upcoming_booking_card"),
        shape = RoundedCornerShape(18.dp),
        color = GgTheme.extras.espresso,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "UPCOMING · CODE ${booking.checkInCode}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
                    color = Color(0xFFF9B27A),
                )
                Text(
                    text = booking.salonName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFD9C7B8),
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${booking.dateLabel} · ${booking.timeSlot} · ${booking.paymentStatus.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEBDCD0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open booking",
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
