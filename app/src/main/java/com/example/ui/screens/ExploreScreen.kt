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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Salon
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.SalonCard
import com.example.ui.components.SalonCardSkeleton
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun ExploreScreen(
    uiState: GullyGroomUiState,
    onCityClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCommitSearch: () -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectTypeFilter: (String?) -> Unit,
    onToggleTopRated: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onOpenSalon: (Salon) -> Unit,
    onBookSalon: (Salon) -> Unit,
    onToggleSave: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val salons = uiState.filteredExploreSalons
    val typeFilters = listOf("Unisex", "Men's", "Barbershop")
    val hasActiveFilter = uiState.searchQuery.isNotBlank() ||
        uiState.selectedCategoryId != null ||
        uiState.selectedSalonTypeFilter != null ||
        uiState.topRatedOnly

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Warm Editorial Header + City Selector (Google Maps removed)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFFFFF4E6),
                        0.85f to MaterialTheme.colorScheme.surface,
                        1f to MaterialTheme.colorScheme.surface,
                    ),
                )
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DISCOVER NEARBY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Explore Salons",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCityClick)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${uiState.selectedCity.name} · ${salons.size} studio${if (salons.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Elevated Search bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgTheme.extras.border),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Search salon, service, or area…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GgTheme.extras.mutedText,
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onCommitSearch() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 11.dp)
                                .testTag("explore_search_input"),
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = GgTheme.extras.mutedText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Recent search pills when idle
            if (uiState.searchQuery.isEmpty() && uiState.recentSearches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(uiState.recentSearches.take(4)) { term ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GgTheme.extras.creamSurface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onSearchQueryChange(term)
                                    onCommitSearch()
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = GgTheme.extras.mutedText,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = term,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = GgTheme.extras.secondaryText,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal category, rating & shop-type filter chips (synced with Phase 06 backend discovery)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = !hasActiveFilter,
                        onClick = onClearFilters,
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("filter_chip_all"),
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.topRatedOnly,
                        onClick = { onToggleTopRated(!uiState.topRatedOnly) },
                        label = { Text("Top Rated") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (uiState.topRatedOnly) Color.White else Color(0xFFD9820B),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GgTheme.extras.espresso,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("filter_chip_top_rated"),
                    )
                }
                items(uiState.categories.filterNot { it.id == "more" }) { cat ->
                    val selected = uiState.selectedCategoryId == cat.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat.id) },
                        label = { Text(cat.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("filter_chip_${cat.id}"),
                    )
                }
                items(typeFilters) { type ->
                    val selected = uiState.selectedSalonTypeFilter == type
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTypeFilter(type) },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GgTheme.extras.espresso,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        when {
            uiState.isLoadingInitial || (uiState.isLoadingShops && salons.isEmpty()) -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(3) { SalonCardSkeleton() }
                }
            }
            uiState.shopsError != null && uiState.allSalons.isEmpty() -> {
                EditorialEmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = "Could not load salons",
                    description = uiState.shopsError,
                    ctaLabel = "Retry",
                    ctaTag = "explore_retry_button",
                    onCtaClick = onRetry,
                    modifier = Modifier.weight(1f),
                )
            }
            salons.isEmpty() -> {
                EditorialEmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = "No matching salons found",
                    description = if (hasActiveFilter) {
                        "Try clearing your search or choosing another neighbourhood in ${uiState.selectedCity.name}."
                    } else {
                        "No published salons are listed yet for ${uiState.selectedCity.name}."
                    },
                    ctaLabel = "Reset filters",
                    ctaTag = "explore_reset_filters_button",
                    onCtaClick = onClearFilters,
                    modifier = Modifier.weight(1f),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(salons, key = { it.id }) { salon ->
                        SalonCard(
                            salon = salon,
                            isSaved = salon.slug in uiState.savedSalonIds || salon.id in uiState.savedSalonIds,
                            onToggleSave = { onToggleSave(salon.slug) },
                            onViewDetails = { onOpenSalon(salon) },
                            onBookNow = { onBookSalon(salon) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}
