package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Salon
import com.example.data.model.SalonStatus
import com.example.data.model.ServiceCategory
import com.example.ui.theme.GgTheme

@Composable
fun BrandLogoMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentCut,
            contentDescription = stringResource(R.string.cd_brand_logo),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(size * 0.54f),
        )
    }
}

@Composable
fun SectionEyebrowHeading(
    eyebrow: String?,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!eyebrow.isNullOrBlank()) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null && onActionClick != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onActionClick)
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .testTag("section_action_${title.lowercase().replace(" ", "_")}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = GgTheme.extras.secondaryText,
            )
        }
    }
}

fun categoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "scissors" -> Icons.Outlined.ContentCut
    "face" -> Icons.Outlined.Face
    "sparkle" -> Icons.Outlined.AutoAwesome
    "air" -> Icons.Rounded.Air
    "spa" -> Icons.Outlined.Spa
    else -> Icons.Outlined.GridView
}

@Composable
fun ServiceCategoryCard(
    category: ServiceCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "category_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else GgTheme.extras.border,
        label = "category_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) GgTheme.extras.orangeSoft else GgTheme.extras.creamSurface,
        label = "category_bg",
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .testTag("category_${category.id}"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 3.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = categoryIcon(category.iconKey),
                contentDescription = category.name,
                tint = if (selected) MaterialTheme.colorScheme.primary else GgTheme.extras.espresso,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = category.shortLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SalonCard(
    salon: Salon,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onViewDetails: () -> Unit,
    onBookNow: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDetails)
            .testTag("salon_card_${salon.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GgTheme.extras.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.2f),
            ) {
                val heroRes = salon.imageResIds.firstOrNull() ?: R.drawable.img_salon_papermind_1797772104247
                Image(
                    painter = painterResource(id = heroRes),
                    contentDescription = "${salon.name} salon interior",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.65f to Color.Transparent,
                                1f to Color(0x5517120F),
                            ),
                        ),
                )
                // Save heart button with spring bounce & 48.dp touch target
                val heartScale by animateFloatAsState(
                    targetValue = if (isSaved) 1.18f else 1.0f,
                    animationSpec = spring(dampingRatio = 0.4f, stiffness = 420f),
                    label = "save_heart_scale",
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xEBFFFFFF),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleSave()
                        },
                        modifier = Modifier.testTag("save_salon_${salon.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) {
                                stringResource(R.string.cd_unsave_salon)
                            } else {
                                stringResource(R.string.cd_save_salon)
                            },
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else GgTheme.extras.espresso,
                            modifier = Modifier
                                .size(21.dp)
                                .scale(heartScale),
                        )
                    }
                }
                if (salon.status == SalonStatus.ACTIVE) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xEBFFFFFF),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = GgTheme.extras.success,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                                color = GgTheme.extras.espresso,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = salon.categoryLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = GgTheme.extras.mutedText,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = salon.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = GgTheme.extras.secondaryText,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${salon.area}, ${salon.city}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GgTheme.extras.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = GgTheme.extras.mutedText,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = salon.openingHours ?: stringResource(R.string.hours_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = GgTheme.extras.mutedText,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val startingPrice = salon.services.filter { it.isActive && it.priceInr != null }.minOfOrNull { it.priceInr!! }
                    if (startingPrice != null) {
                        PolicyMiniPill(text = "From ₹$startingPrice", highlighted = true)
                    }
                    if (salon.policy.payAtSalonAccepted) {
                        PolicyMiniPill(text = "Pay at salon")
                    }
                    PolicyMiniPill(text = "${salon.policy.freeCancellationHours}h free cancel")
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (onBookNow != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GgTheme.extras.creamSurface,
                            border = BorderStroke(1.dp, GgTheme.extras.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onViewDetails)
                                .testTag("view_details_${salon.id}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.view_details),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = GgTheme.extras.espresso,
                                )
                            }
                        }
                        Button(
                            onClick = onBookNow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("book_now_${salon.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Text(
                                text = "Book now",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    } else {
                        Button(
                            onClick = onViewDetails,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("view_details_${salon.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.view_details),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrustIndicatorRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GgTheme.extras.creamSurface)
            .border(1.dp, GgTheme.extras.border, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrustItem(icon = Icons.Outlined.VerifiedUser, label = "Verified\nSalons")
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(GgTheme.extras.border),
        )
        TrustItem(icon = Icons.Outlined.Search, label = "Simple\nDiscovery")
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(GgTheme.extras.border),
        )
        TrustItem(icon = Icons.Outlined.SupportAgent, label = "Local\nSupport")
    }
}

@Composable
private fun TrustItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, lineHeight = 14.sp),
            color = GgTheme.extras.espresso,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun HowItWorksSection(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = GgTheme.extras.creamSurface,
        border = BorderStroke(1.dp, GgTheme.extras.border),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.how_it_works_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(14.dp))
            StepRow("01", "Discover", "Find verified salons right around your neighbourhood.")
            Spacer(modifier = Modifier.height(10.dp))
            StepRow("02", "Explore", "Compare service menus, stylists, timings, and verified reviews.")
            Spacer(modifier = Modifier.height(10.dp))
            StepRow("03", "Book", "Pick a date and time slot and confirm your visit in seconds.")
        }
    }
}

@Composable
private fun StepRow(number: String, title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(GgTheme.extras.orangeSoft)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = GgTheme.extras.secondaryText,
            )
        }
    }
}

@Composable
fun OwnerPromoBanner(
    onListSalonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("owner_promo_banner"),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_owner_banner_1797772104141),
                contentDescription = stringResource(R.string.cd_owner_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color(0xF5211008),
                            0.62f to Color(0xCC2B160D),
                            1f to Color(0x402B160D),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                    Text(
                        text = "FOR SALON OWNERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF9B27A),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.owner_banner_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.owner_banner_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEBDCD0),
                        maxLines = 3,
                    )
                }

                Button(
                    onClick = onListSalonClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("list_your_salon_button"),
                ) {
                    Text(
                        text = stringResource(R.string.owner_banner_cta),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SalonStatusBadge(status: SalonStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        SalonStatus.ACTIVE -> GgTheme.extras.successSoft to GgTheme.extras.success
        SalonStatus.PENDING, SalonStatus.DRAFT -> GgTheme.extras.warningSoft to Color(0xFF9E6B12)
        SalonStatus.PAUSED -> GgTheme.extras.softBeige to GgTheme.extras.espresso
        SalonStatus.SUSPENDED, SalonStatus.REJECTED, SalonStatus.ARCHIVED -> GgTheme.extras.errorSoft to MaterialTheme.colorScheme.error
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
fun PolicyMiniPill(
    text: String,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (highlighted) GgTheme.extras.orangeSoft else GgTheme.extras.creamSurface,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else GgTheme.extras.border,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.1.sp, fontSize = 10.5.sp),
            color = if (highlighted) MaterialTheme.colorScheme.primary else GgTheme.extras.secondaryText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}
