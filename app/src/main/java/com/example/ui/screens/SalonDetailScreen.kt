package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CityOption
import com.example.data.model.Salon
import com.example.ui.components.SalonMapView
import com.example.ui.components.SalonStatusBadge
import com.example.ui.components.launchGoogleMapsDirections
import com.example.ui.theme.GgTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SalonDetailScreen(
    salon: Salon,
    city: CityOption,
    isSaved: Boolean,
    hasLocationPermission: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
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
            contentPadding = PaddingValues(bottom = 110.dp),
        ) {
            // Carousel header with floating Back & Save buttons
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f),
                ) {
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
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = GgTheme.extras.espresso,
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = Color(0xEBFFFFFF), shadowElevation = 3.dp) {
                            IconButton(onClick = onToggleSave, modifier = Modifier.testTag("detail_save_button")) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isSaved) {
                                        stringResource(R.string.cd_unsave_salon)
                                    } else {
                                        stringResource(R.string.cd_save_salon)
                                    },
                                    tint = if (isSaved) MaterialTheme.colorScheme.primary else GgTheme.extras.espresso,
                                )
                            }
                        }
                    }

                    if (images.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp),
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

            // Salon core identity info
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = salon.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        SalonStatusBadge(status = salon.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = salon.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = GgTheme.extras.secondaryText,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = salon.fullAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = GgTheme.extras.mutedText,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = salon.openingHours ?: stringResource(R.string.hours_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (salon.openingHours != null) MaterialTheme.colorScheme.onSurface else GgTheme.extras.mutedText,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = salon.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    if (salon.facilities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            salon.facilities.forEach { facility ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GgTheme.extras.creamSurface,
                                    border = BorderStroke(1.dp, GgTheme.extras.border),
                                ) {
                                    Text(
                                        text = facility,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = GgTheme.extras.espresso,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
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
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "SERVICES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Service Menu (${activeServices.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (activeServices.isEmpty()) {
                item {
                    Text(
                        text = "Service menu not published yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GgTheme.extras.mutedText,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    )
                }
            } else {
                items(activeServices, key = { it.id }) { svc ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GgTheme.extras.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = svc.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = svc.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.secondaryText,
                                )
                                if (svc.durationMinutes != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = GgTheme.extras.mutedText,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${svc.durationMinutes} min",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GgTheme.extras.mutedText,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = svc.priceInr?.let { "₹$it" } ?: "—",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GgTheme.extras.espresso,
                            )
                        }
                    }
                }
            }

            // Location Map Preview
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 22.dp),
                ) {
                    Text(
                        text = "LOCATION ON GOOGLE MAPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Find ${salon.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SalonMapView(
                        city = city.copy(latitude = salon.latitude, longitude = salon.longitude),
                        salons = listOf(salon),
                        hasLocationPermission = hasLocationPermission,
                        onOpenSalon = { launchGoogleMapsDirections(context, salon) },
                        modifier = Modifier.height(250.dp),
                    )
                }
            }
        }

        // Sticky Bottom Action Bar: Call icon + Directions + Book Appointment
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GgTheme.extras.creamSurface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                ) {
                    IconButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${salon.phone}"))
                            context.startActivity(dialIntent)
                        },
                        modifier = Modifier.testTag("detail_call_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Call,
                            contentDescription = "Call ${salon.name}",
                            tint = GgTheme.extras.espresso,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                OutlinedButton(
                    onClick = { launchGoogleMapsDirections(context, salon) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GgTheme.extras.espresso),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_directions_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Directions,
                        contentDescription = null,
                        tint = GgTheme.extras.espresso,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Directions",
                        color = GgTheme.extras.espresso,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("detail_book_button"),
                ) {
                    Text(
                        text = "Book now",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
