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
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.Salon
import com.example.ui.components.SalonCard
import com.example.ui.components.SalonMapView
import com.example.ui.theme.GgTheme
import com.example.viewmodel.GullyGroomUiState

@Composable
fun ExploreScreen(
    uiState: GullyGroomUiState,
    hasLocationPermission: Boolean,
    onCityClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCommitSearch: () -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectTypeFilter: (String?) -> Unit,
    onToggleMapMode: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onOpenSalon: (Salon) -> Unit,
    onBookSalon: (Salon) -> Unit,
    onToggleSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val salons = uiState.filteredExploreSalons
    val typeFilters = listOf("Unisex", "Men's", "Traditional")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header + City + List/Map Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                            text = "${uiState.selectedCity.name} · ${salons.size} found",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = GgTheme.extras.secondaryText,
                        )
                    }
                }

                // List vs Map Segmented Control
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GgTheme.extras.creamSurface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        SegmentToggleButton(
                            label = "List",
                            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            selected = !uiState.showMapMode,
                            onClick = { onToggleMapMode(false) },
                            tag = "explore_mode_list",
                        )
                        SegmentToggleButton(
                            label = "Map",
                            icon = Icons.Outlined.Map,
                            selected = uiState.showMapMode,
                            onClick = { onToggleMapMode(true) },
                            tag = "explore_mode_map",
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GgTheme.extras.creamSurface,
                border = BorderStroke(1.dp, GgTheme.extras.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = GgTheme.extras.mutedText,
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
                                .padding(vertical = 10.dp)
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

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal filter chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategoryId == null && uiState.selectedSalonTypeFilter == null,
                        onClick = onClearFilters,
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("filter_chip_all"),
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

        if (uiState.showMapMode) {
            SalonMapView(
                city = uiState.selectedCity,
                salons = salons,
                hasLocationPermission = hasLocationPermission,
                onOpenSalon = onOpenSalon,
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
            )
        } else {
            if (salons.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = GgTheme.extras.mutedText,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No matching salons found",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try clearing your search or choosing another neighbourhood in ${uiState.selectedCity.name}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GgTheme.extras.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onClearFilters,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Reset filters")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(salons, key = { it.id }) { salon ->
                        SalonCard(
                            salon = salon,
                            isSaved = salon.id in uiState.savedSalonIds,
                            onToggleSave = { onToggleSave(salon.id) },
                            onViewDetails = { onOpenSalon(salon) },
                            onBookNow = { onBookSalon(salon) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentToggleButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else GgTheme.extras.espresso,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else GgTheme.extras.espresso,
            )
        }
    }
}
