package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Salon
import com.example.ui.components.AnimatedBarberHero
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.HowItWorksSection
import com.example.ui.components.OwnerPromoBanner
import com.example.ui.components.SalonCard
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
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onViewAllSalons: () -> Unit,
    onOpenSalon: (Salon) -> Unit,
    onBookSalon: (Salon) -> Unit,
    onToggleSave: (String) -> Unit,
    onListYourSalonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Brand Header + City Selector matching attached screenshot
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 18.dp)
                    .padding(top = 10.dp, bottom = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandLogoMark(size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                letterSpacing = (-0.2).sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier.testTag("header_notifications_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = GgTheme.extras.espresso,
                                    modifier = Modifier.size(23.dp),
                                )
                            }
                            if (uiState.unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-10).dp, y = 11.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                        IconButton(
                            onClick = onProfileClick,
                            modifier = Modifier.testTag("header_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = stringResource(R.string.cd_profile),
                                tint = GgTheme.extras.espresso,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCityClick)
                        .testTag("city_selector_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = stringResource(R.string.cd_city_selector),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = uiState.selectedCity.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = null,
                            tint = GgTheme.extras.secondaryText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Animated Editorial Barber Hero + Search
        item {
            AnimatedBarberHero(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onSubmitSearch = onSubmitSearch,
                reducedMotion = uiState.reducedMotion,
            )
        }

        // Explore Services 3x2 Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 18.dp),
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

        items(uiState.featuredSalons, key = { it.id }) { salon ->
            SalonCard(
                salon = salon,
                isSaved = salon.id in uiState.savedSalonIds,
                onToggleSave = { onToggleSave(salon.id) },
                onViewDetails = { onOpenSalon(salon) },
                onBookNow = { onBookSalon(salon) },
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
            )
        }

        // Trust Indicators
        item {
            TrustIndicatorRow(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .padding(top = 16.dp),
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
