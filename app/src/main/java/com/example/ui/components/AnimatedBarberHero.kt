package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GgTheme
import com.example.ui.theme.PlayfairDisplay

/**
 * Editorial hero featuring the custom peach-and-charcoal barber illustration
 * (R.drawable.img_hero_barber_editorial), animated sweeping brush arcs,
 * breathing parallax motion, accessible pause/resume control, and search bar.
 */
@Composable
fun AnimatedBarberHero(
    searchQuery: String,
    cityName: String,
    salonCount: Int,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    var revealed by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
    }

    val revealAlpha by animateFloatAsState(
        targetValue = if (revealed || reducedMotion) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 600, easing = FastOutSlowInEasing),
        label = "hero_reveal_alpha",
    )
    val revealOffsetY by animateFloatAsState(
        targetValue = if (revealed || reducedMotion) 0f else 22f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 600, easing = FastOutSlowInEasing),
        label = "hero_reveal_y",
    )

    val motionActive = !reducedMotion && !isPaused
    val infinite = rememberInfiniteTransition(label = "barber_hero_ambient")

    val breathScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = if (motionActive) 1.035f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_breath_scale",
    )

    val brushSweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (motionActive) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_brush_sweep",
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFFFFF4E6),
                    0.58f to GgTheme.extras.peachWash,
                    0.9f to Color(0xFFFFFBF6),
                    1f to MaterialTheme.colorScheme.background,
                ),
            ),
    ) {
        // Subtle sweeping background brush arc behind content
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter),
        ) {
            drawArc(
                color = primaryColor.copy(alpha = 0.08f),
                startAngle = 190f + brushSweep * 8f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.1f, -size.height * 0.25f),
                size = Size(size.width * 1.25f, size.height * 1.6f),
                style = Stroke(width = 34f, cap = StrokeCap.Round),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .graphicsLayer {
                    alpha = revealAlpha
                    translationY = revealOffsetY
                },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFFFFF).copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.2f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "$salonCount verified studios in $cityName",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                            color = GgTheme.extras.espresso,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.hero_headline_prefix))
                    withStyle(
                        SpanStyle(
                            color = primaryColor,
                            fontFamily = PlayfairDisplay,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) {
                        append(stringResource(R.string.hero_headline_accent))
                    }
                },
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 37.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // New user-supplied warm charcoal & peach editorial illustration
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.2f),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFFFF5E8),
                border = BorderStroke(1.dp, Color(0xFFEBD7C2)),
                shadowElevation = 4.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_barber_editorial),
                        contentDescription = stringResource(R.string.cd_hero_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = breathScale
                                scaleY = breathScale
                                translationX = (brushSweep - 0.5f) * 8f
                            },
                    )
                    // Subtle warm bottom vignette for seamless edge framing
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    1f to Color(0x2A351908),
                                ),
                            ),
                    )
                    // Animated burnt-orange craft stroke along bottom edge
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * 0.96f
                        val startX = size.width * (0.04f + 0.08f * brushSweep)
                        val endX = size.width * (0.36f + 0.16f * brushSweep)
                        drawLine(
                            color = primaryColor.copy(alpha = if (motionActive) 0.7f else 0.35f),
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round,
                        )
                    }
                    // Accessible pause/resume pill for decorative motion
                    if (!reducedMotion) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xDDFFF9F2),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                        ) {
                            IconButton(
                                onClick = { isPaused = !isPaused },
                                modifier = Modifier.testTag("hero_motion_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                    contentDescription = if (isPaused) "Resume hero motion" else "Pause hero motion",
                                    tint = GgTheme.extras.espresso,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = GgTheme.extras.secondaryText,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Elevated rounded search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_search_bar"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GgTheme.extras.border),
                shadowElevation = 5.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = GgTheme.extras.mutedText,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(primaryColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag("hero_search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = GgTheme.extras.mutedText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(primaryColor)
                            .clickable(onClick = onSubmitSearch)
                            .testTag("hero_search_submit"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
