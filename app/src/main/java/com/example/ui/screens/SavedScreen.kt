package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.Salon
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialScreenHeader
import com.example.ui.components.SalonCard
import com.example.viewmodel.GullyGroomUiState

@Composable
fun SavedScreen(
    uiState: GullyGroomUiState,
    onOpenSalon: (Salon) -> Unit,
    onBookSalon: (Salon) -> Unit,
    onToggleSave: (String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val saved = uiState.savedSalons

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EditorialScreenHeader(
            eyebrow = "Your Shortlist",
            title = "Saved Salons",
            subtitle = if (saved.isEmpty()) "Bookmark studios you want to revisit" else "${saved.size} synced with your account",
        )

        if (saved.isEmpty()) {
            EditorialEmptyState(
                icon = Icons.Outlined.FavoriteBorder,
                title = "No saved salons yet",
                description = "Tap the heart icon on any salon to keep it handy for your next grooming session.",
                ctaLabel = "Explore salons",
                ctaTag = "saved_explore_button",
                onCtaClick = onExploreClick,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(saved, key = { it.id }) { salon ->
                    SalonCard(
                        salon = salon,
                        isSaved = true,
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
