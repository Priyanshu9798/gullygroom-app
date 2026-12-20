package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.CityOption
import com.example.data.model.Salon
import com.example.ui.theme.GgTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlin.math.roundToInt

fun isGoogleMapsKeyConfigured(): Boolean {
    val key = BuildConfig.MAPS_API_KEY
    return key.isNotBlank() && !key.contains("YOUR_GOOGLE_MAPS_API_KEY", ignoreCase = true)
}

fun launchGoogleMapsDirections(context: android.content.Context, salon: Salon) {
    val uri = Uri.parse(
        "geo:${salon.latitude},${salon.longitude}?q=${salon.latitude},${salon.longitude}(${Uri.encode(salon.name)})",
    )
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    val fallback = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://www.google.com/maps/search/?api=1&query=${salon.latitude},${salon.longitude}"),
    )
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        context.startActivity(fallback)
    }
}

/**
 * Interactive salon map powered by Google Maps Compose when MAPS_API_KEY is configured,
 * with a clean warm-ivory interactive neighbourhood map fallback when running without a key.
 */
@Composable
fun SalonMapView(
    city: CityOption,
    salons: List<Salon>,
    hasLocationPermission: Boolean,
    onOpenSalon: (Salon) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedSalon by remember(salons) { mutableStateOf(salons.firstOrNull()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, GgTheme.extras.border, RoundedCornerShape(22.dp))
            .background(GgTheme.extras.softBeige),
    ) {
        if (isGoogleMapsKeyConfigured()) {
            val cityLatLng = remember(city.id) { LatLng(city.latitude, city.longitude) }
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(cityLatLng, 13.0f)
            }
            LaunchedEffect(city.id) {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(LatLng(city.latitude, city.longitude), 13.0f),
                )
            }
            GoogleMap(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("google_map_canvas"),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = hasLocationPermission,
                    mapToolbarEnabled = true,
                ),
            ) {
                salons.forEach { salon ->
                    Marker(
                        state = MarkerState(position = LatLng(salon.latitude, salon.longitude)),
                        title = salon.name,
                        snippet = "${salon.area} · ${salon.openingHours ?: "Hours unavailable"}",
                        onClick = {
                            selectedSalon = salon
                            false
                        },
                        onInfoWindowClick = { onOpenSalon(salon) },
                    )
                }
            }
        } else {
            // Editorial warm-ivory vector preview map with real normalized coordinates
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Warm parchment base
                    drawRect(color = Color(0xFFF3E9DC))
                    // Subtle park green patches
                    drawCircle(
                        color = Color(0xFFDDE7D3),
                        radius = size.minDimension * 0.22f,
                        center = Offset(size.width * 0.18f, size.height * 0.26f),
                    )
                    drawCircle(
                        color = Color(0xFFDDE7D3),
                        radius = size.minDimension * 0.16f,
                        center = Offset(size.width * 0.84f, size.height * 0.56f),
                    )
                    // Subtle arterial road grid
                    val roadMain = Color(0xFFFFFBF5)
                    val roadMinor = Color(0xFFE7DACB)
                    drawLine(roadMinor, Offset(0f, size.height * 0.22f), Offset(size.width, size.height * 0.18f), 10f)
                    drawLine(roadMinor, Offset(0f, size.height * 0.64f), Offset(size.width, size.height * 0.69f), 10f)
                    drawLine(roadMinor, Offset(size.width * 0.28f, 0f), Offset(size.width * 0.22f, size.height), 10f)
                    drawLine(roadMinor, Offset(size.width * 0.72f, 0f), Offset(size.width * 0.78f, size.height), 10f)
                    // Curved primary avenue
                    val mainPath = Path().apply {
                        moveTo(0f, size.height * 0.44f)
                        cubicTo(
                            size.width * 0.35f, size.height * 0.36f,
                            size.width * 0.62f, size.height * 0.54f,
                            size.width, size.height * 0.38f,
                        )
                    }
                    drawPath(mainPath, roadMain, style = Stroke(width = 22f, cap = StrokeCap.Round))
                    drawLine(roadMain, Offset(size.width * 0.48f, 0f), Offset(size.width * 0.52f, size.height), 16f)
                }

                // Compute normalized pin positions
                val minLat = salons.minOfOrNull { it.latitude } ?: (city.latitude - 0.02)
                val maxLat = salons.maxOfOrNull { it.latitude } ?: (city.latitude + 0.02)
                val minLng = salons.minOfOrNull { it.longitude } ?: (city.longitude - 0.02)
                val maxLng = salons.maxOfOrNull { it.longitude } ?: (city.longitude + 0.02)
                val latSpan = (maxLat - minLat).takeIf { it > 0.002 } ?: 0.02
                val lngSpan = (maxLng - minLng).takeIf { it > 0.002 } ?: 0.02

                salons.forEach { salon ->
                    val normX = ((salon.longitude - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                    val normY = (1f - ((salon.latitude - minLat) / latSpan).toFloat()).coerceIn(0f, 1f)
                    val isSelected = selectedSalon?.id == salon.id
                    val px = (widthPx * (0.16f + normX * 0.68f)).roundToInt() - 60
                    val py = (heightPx * (0.20f + normY * 0.42f)).roundToInt() - 60

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(px.coerceAtLeast(12), py.coerceAtLeast(80)) }
                            .clickable { selectedSalon = salon }
                            .testTag("map_pin_${salon.id}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                shadowElevation = if (isSelected) 5.dp else 2.dp,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else GgTheme.extras.border,
                                ),
                            ) {
                                Text(
                                    text = salon.name,
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                                    color = if (isSelected) Color.White else GgTheme.extras.espresso,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 34.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else GgTheme.extras.espresso)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCut,
                                    contentDescription = stringResource(R.string.cd_map_pin),
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isSelected) 17.dp else 14.dp),
                                )
                            }
                        }
                    }
                }

                // Clear info badge explaining how to activate live Google Maps tiles
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xECFFF9F2),
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.maps_key_missing_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = GgTheme.extras.espresso,
                            )
                            Text(
                                text = stringResource(R.string.maps_key_missing_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = GgTheme.extras.secondaryText,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
        }

        // Bottom floating selected salon card
        selectedSalon?.let { salon ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("map_selected_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GgTheme.extras.border),
                shadowElevation = 6.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = salon.categoryLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = GgTheme.extras.mutedText,
                            )
                            Text(
                                text = salon.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = GgTheme.extras.secondaryText,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${salon.area}, ${salon.city}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GgTheme.extras.secondaryText,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = GgTheme.extras.orangeSoft,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { launchGoogleMapsDirections(context, salon) }
                                .testTag("map_directions_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Directions,
                                    contentDescription = "Open directions in Google Maps",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onOpenSalon(salon) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text(
                            text = "View details",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}
