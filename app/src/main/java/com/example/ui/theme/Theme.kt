package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GullyGroomExtras(
    val peachWash: Color,
    val creamSurface: Color,
    val espresso: Color,
    val chocolate: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val errorSoft: Color,
    val softBeige: Color,
    val border: Color,
    val mutedText: Color,
    val secondaryText: Color,
    val orangeSoft: Color,
)

private val LightExtras = GullyGroomExtras(
    peachWash = GgPeachWash,
    creamSurface = GgCreamSurface,
    espresso = GgEspresso,
    chocolate = GgChocolate,
    success = GgSuccess,
    successSoft = GgSuccessSoft,
    warning = GgWarning,
    warningSoft = GgWarningSoft,
    errorSoft = GgErrorSoft,
    softBeige = GgSoftBeige,
    border = GgBorder,
    mutedText = GgMutedText,
    secondaryText = GgSecondaryText,
    orangeSoft = GgOrangeSoft,
)

private val DarkExtras = GullyGroomExtras(
    peachWash = Color(0xFF2B1C14),
    creamSurface = Color(0xFF221611),
    espresso = Color(0xFFF3E4D5),
    chocolate = Color(0xFF170E0A),
    success = Color(0xFF4BB583),
    successSoft = Color(0xFF183024),
    warning = Color(0xFFE8B04A),
    warningSoft = Color(0xFF332712),
    errorSoft = Color(0xFF381A1A),
    softBeige = Color(0xFF2E211B),
    border = Color(0xFF3E2D24),
    mutedText = Color(0xFFA8988C),
    secondaryText = Color(0xFFCBBBAE),
    orangeSoft = Color(0xFF3A1F0E),
)

val LocalGullyGroomExtras = staticCompositionLocalOf { LightExtras }

private val GullyGroomLightScheme = lightColorScheme(
    primary = GgOrange,
    onPrimary = GgWhite,
    primaryContainer = GgPeachAccent,
    onPrimaryContainer = GgEspresso,
    secondary = GgEspresso,
    onSecondary = GgWhite,
    secondaryContainer = GgSoftBeige,
    onSecondaryContainer = GgChocolate,
    tertiary = GgOrangeDark,
    onTertiary = GgWhite,
    background = GgIvory,
    onBackground = GgHeadingBlack,
    surface = GgWhite,
    onSurface = GgHeadingBlack,
    surfaceVariant = GgCreamSurface,
    onSurfaceVariant = GgSecondaryText,
    outline = GgBorder,
    outlineVariant = GgSoftBeige,
    error = GgError,
    onError = GgWhite,
)

private val GullyGroomDarkScheme = darkColorScheme(
    primary = GgOrange,
    onPrimary = GgWhite,
    primaryContainer = Color(0xFF5A2504),
    onPrimaryContainer = GgPeachAccent,
    secondary = GgPeachAccent,
    onSecondary = GgChocolate,
    secondaryContainer = Color(0xFF3C2519),
    onSecondaryContainer = GgPeachAccent,
    tertiary = Color(0xFFF48438),
    onTertiary = GgChocolate,
    background = Color(0xFF160F0B),
    onBackground = GgCreamSurface,
    surface = Color(0xFF1F1510),
    onSurface = GgCreamSurface,
    surfaceVariant = Color(0xFF2A1D16),
    onSurfaceVariant = Color(0xFFCBBBAE),
    outline = Color(0xFF3E2D24),
    outlineVariant = Color(0xFF2E211B),
    error = Color(0xFFEF6A6A),
    onError = GgChocolate,
)

val GullyGroomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GullyGroomTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GullyGroomDarkScheme else GullyGroomLightScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    CompositionLocalProvider(LocalGullyGroomExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GullyGroomTypography,
            shapes = GullyGroomShapes,
            content = content,
        )
    }
}

object GgTheme {
    val extras: GullyGroomExtras
        @Composable get() = LocalGullyGroomExtras.current
}
