package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import com.example.ui.theme.GgTheme

private data class DailyMetric(
    val dateLabel: String,
    val bookingCount: Int,
    val revenueInr: Int,
)

@Composable
fun OwnerAnalyticsSection(
    salonName: String,
    bookings: List<AppointmentBooking>,
    modifier: Modifier = Modifier,
) {
    if (bookings.isEmpty()) {
        EditorialEmptyState(
            icon = Icons.Outlined.BarChart,
            title = "No booking analytics yet",
            description = "Once customers book appointments at $salonName, daily booking counts and revenue totals will appear here.",
            modifier = modifier,
        )
        return
    }

    val summary = remember(bookings) {
        val completed = bookings.filter { it.status == BookingStatus.COMPLETED }
        val active = bookings.filter { it.isActive }
        val closedNoRevenue = bookings.filter { it.status == BookingStatus.CANCELLED || it.status == BookingStatus.NO_SHOW }

        val realizedRevenue = completed.sumOf { it.totalPriceInr }
        val projectedRevenue = active.sumOf { it.totalPriceInr }

        val byDay = bookings
            .groupBy { it.dateIso to it.dateLabel }
            .toList()
            .sortedBy { it.first.first }
            .takeLast(7)
            .map { (key, list) ->
                DailyMetric(
                    dateLabel = key.second.substringBefore(",").trim().ifBlank { key.first.takeLast(5) },
                    bookingCount = list.size,
                    revenueInr = list
                        .filter { it.status != BookingStatus.CANCELLED && it.status != BookingStatus.NO_SHOW }
                        .sumOf { it.totalPriceInr },
                )
            }

        AnalyticsSummary(
            totalCount = bookings.size,
            completedCount = completed.size,
            activeCount = active.size,
            cancelledOrNoShowCount = closedNoRevenue.size,
            realizedRevenueInr = realizedRevenue,
            projectedRevenueInr = projectedRevenue,
            dailyMetrics = byDay,
        )
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentSoft = MaterialTheme.colorScheme.primaryContainer
    val espresso = GgTheme.extras.espresso
    val trackColor = GgTheme.extras.softBeige

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Revenue highlight cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(
                label = "Completed Revenue",
                value = "₹${summary.realizedRevenueInr}",
                footnote = "${summary.completedCount} completed",
                highlight = true,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Active Pipeline",
                value = "₹${summary.projectedRevenueInr}",
                footnote = "${summary.activeCount} upcoming",
                highlight = false,
                modifier = Modifier.weight(1f),
            )
        }

        // Booking status breakdown row
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GgTheme.extras.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CountPill(label = "Total", count = summary.totalCount, dotColor = espresso)
                CountPill(label = "Active", count = summary.activeCount, dotColor = primaryColor)
                CountPill(label = "Completed", count = summary.completedCount, dotColor = GgTheme.extras.success)
                CountPill(label = "Missed/Cxl", count = summary.cancelledOrNoShowCount, dotColor = MaterialTheme.colorScheme.error)
            }
        }

        // Daily Bookings bar chart
        val maxBookings = (summary.dailyMetrics.maxOfOrNull { it.bookingCount } ?: 1).coerceAtLeast(1)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GgTheme.extras.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DAILY BOOKINGS",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                )
                Text(
                    text = "Appointments by visit date",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                ) {
                    val count = summary.dailyMetrics.size.coerceAtLeast(1)
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(40.dp.toPx())
                    val maxBarHeight = size.height - 6.dp.toPx()

                    summary.dailyMetrics.forEachIndexed { index, metric ->
                        val centerX = slotWidth * index + slotWidth / 2f
                        val left = centerX - barWidth / 2f

                        // Background track
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, maxBarHeight),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        )

                        val ratio = metric.bookingCount.toFloat() / maxBookings.toFloat()
                        val filledH = (maxBarHeight * ratio).coerceAtLeast(if (metric.bookingCount > 0) 10.dp.toPx() else 0f)
                        if (filledH > 0f) {
                            drawRoundRect(
                                color = if (index == summary.dailyMetrics.lastIndex) primaryColor else espresso,
                                topLeft = Offset(left, maxBarHeight - filledH),
                                size = Size(barWidth, filledH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    summary.dailyMetrics.forEach { metric ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${metric.bookingCount}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = espresso,
                            )
                            Text(
                                text = metric.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = GgTheme.extras.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }

        // Daily Revenue bar chart
        val maxRev = (summary.dailyMetrics.maxOfOrNull { it.revenueInr } ?: 1).coerceAtLeast(1)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GgTheme.extras.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "REVENUE TREND",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                )
                Text(
                    text = "Booked value (excludes cancelled & no-show)",
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.secondaryText,
                )
                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summary.dailyMetrics.forEach { metric ->
                        val ratio = metric.revenueInr.toFloat() / maxRev.toFloat()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = metric.dateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = GgTheme.extras.secondaryText,
                                modifier = Modifier.width(62.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(18.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp),
                                ) {
                                    drawRoundRect(
                                        color = accentSoft.copy(alpha = 0.55f),
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    )
                                    if (metric.revenueInr > 0) {
                                        drawRoundRect(
                                            color = primaryColor,
                                            topLeft = Offset.Zero,
                                            size = Size((size.width * ratio).coerceAtLeast(10.dp.toPx()), size.height),
                                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "₹${metric.revenueInr}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = espresso,
                                modifier = Modifier.width(56.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
        }

        // Honest note
        Text(
            text = "Metrics reflect bookings stored on this device. Live settlement reconciliation connects when the payment gateway goes live.",
            style = MaterialTheme.typography.bodySmall,
            color = GgTheme.extras.mutedText,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

private data class AnalyticsSummary(
    val totalCount: Int,
    val completedCount: Int,
    val activeCount: Int,
    val cancelledOrNoShowCount: Int,
    val realizedRevenueInr: Int,
    val projectedRevenueInr: Int,
    val dailyMetrics: List<DailyMetric>,
)

@Composable
private fun MetricTile(
    label: String,
    value: String,
    footnote: String,
    highlight: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (highlight) GgTheme.extras.espresso else GgTheme.extras.creamSurface,
        border = if (highlight) null else BorderStroke(1.dp, GgTheme.extras.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (highlight) Color.White.copy(alpha = 0.78f) else GgTheme.extras.secondaryText,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) Color.White else GgTheme.extras.espresso,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = footnote,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) MaterialTheme.colorScheme.primaryContainer else GgTheme.extras.mutedText,
            )
        }
    }
}

@Composable
private fun CountPill(label: String, count: Int, dotColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GgTheme.extras.espresso,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GgTheme.extras.secondaryText,
        )
    }
}
