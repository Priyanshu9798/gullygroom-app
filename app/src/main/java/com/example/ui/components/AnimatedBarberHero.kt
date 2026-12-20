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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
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
 * Editorial hero matching the GullyGroom homepage screenshot.
 * Includes a subtle layered breathing/parallax motion with pause/resume & reduced-motion support.
 */
@Composable
fun AnimatedBarberHero(
    searchQuery: String,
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
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "hero_reveal_alpha",
    )
    val revealOffsetY by animateFloatAsState(
        targetValue = if (revealed || reducedMotion) 0f else 18f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "hero_reveal_y",
    )

    val motionActive = !reducedMotion && !isPaused
    val infinite = rememberInfiniteTransition(label = "barber_hero_ambient")

    val breathScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = if (motionActive) 1.028f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_breath_scale",
    )

    val brushDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (motionActive) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_brush_drift",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to GgTheme.extras.peachWash,
                    0.82f to GgTheme.extras.peachWash,
                    1f to MaterialTheme.colorScheme.background,
                ),
            )
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = revealAlpha
                    translationY = revealOffsetY
                },
        ) {
            Text(
                text = stringResource(R.string.hero_eyebrow),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.hero_headline_prefix))
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = PlayfairDisplay,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) {
                        append(stringResource(R.string.hero_headline_accent))
                    }
                },
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 31.sp,
                    lineHeight = 36.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Framed engraving artwork with ambient orange brushstroke motion
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.8f),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF6EB),
                border = BorderStroke(1.dp, GgTheme.extras.border),
                shadowElevation = 2.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_barber_1797772104249),
                        contentDescription = stringResource(R.string.cd_hero_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = breathScale
                                scaleY = breathScale
                                translationX = (brushDrift - 0.5f) * 6f
                            },
                    )
                    // Subtle animated burnt-orange accent shimmer stroke
                    val accentColor = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * 0.96f
                        val startX = size.width * (0.04f + 0.06f * brushDrift)
                        val endX = size.width * (0.34f + 0.14f * brushDrift)
                        drawLine(
                            color = accentColor.copy(alpha = if (motionActive) 0.55f else 0.35f),
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                        )
                    }
                    // Accessible pause/resume pill for decorative motion
                    if (!reducedMotion) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCCFFF9F2),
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

            // Elevated rounded search bar matching screenshot
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GgTheme.extras.border),
                shadowElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = GgTheme.extras.mutedText,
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
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary)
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
