package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.EditorialScreenHeader
import com.example.ui.theme.GgTheme

private data class FaqItem(val question: String, val answer: String)

private val faqItems = listOf(
    FaqItem(
        question = "How does booking confirmation work?",
        answer = "Instant-booking salons create a payment hold for the booking fee via Razorpay; approval-based salons hold your slot while the owner confirms your request.",
    ),
    FaqItem(
        question = "How are slot times calculated?",
        answer = "Slots are computed live by the server from the salon's opening hours, holidays, barber shifts, active chairs, and service cleanup buffers.",
    ),
    FaqItem(
        question = "When can I leave a review?",
        answer = "Verified customer reviews unlock once a visit is marked completed (DONE) and confirmed within the 30-day review window.",
    ),
    FaqItem(
        question = "Can I reschedule or cancel a booking?",
        answer = "Open My Bookings to cancel or reschedule directly against the backend lifecycle endpoint.",
    ),
)

@Composable
fun SupportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedFaqIndex by remember { mutableStateOf<Int?>(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EditorialScreenHeader(
            eyebrow = "Help Centre",
            title = "Help & FAQs",
            subtitle = "Answers for bookings, payments, and verified reviews",
            trailing = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("support_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = GgTheme.extras.espresso,
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = "FREQUENTLY ASKED QUESTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                ) {
                    Column {
                        faqItems.forEachIndexed { index, item ->
                            val isExpanded = expandedFaqIndex == index
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedFaqIndex = if (isExpanded) null else index
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = item.question,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                                        tint = GgTheme.extras.espresso,
                                    )
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Text(
                                        text = item.answer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GgTheme.extras.secondaryText,
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                            }
                            if (index < faqItems.lastIndex) {
                                HorizontalDivider(
                                    color = GgTheme.extras.softBeige,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
