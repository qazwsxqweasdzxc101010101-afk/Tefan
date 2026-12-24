package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ChalkboardTeal,
    onPrimary = Color.White,
    primaryContainer = MintChalkContainer,
    onPrimaryContainer = OnMintChalkContainer,
    secondary = MangoMarigold,
    onSecondary = Color.White,
    secondaryContainer = MangoContainer,
    onSecondaryContainer = OnMangoContainer,
    tertiary = CoralHibiscus,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = OnCoralContainer,
    background = WarmCreamBg,
    onBackground = InkDark,
    surface = WarmPaperSurface,
    onSurface = InkDark,
    surfaceVariant = WarmSandVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    outlineVariant = Color(0xFFE7DFCF),
)

private val DarkColorScheme = darkColorScheme(
    primary = MintChalkLight,
    onPrimary = OnMintChalkDark,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = MintChalkContainer,
    secondary = MangoMarigoldBright,
    onSecondary = OnMangoContainer,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = MangoContainer,
    tertiary = CoralSoft,
    onTertiary = OnCoralContainer,
    tertiaryContainer = DarkCoralContainer,
    onTertiaryContainer = CoralContainer,
    background = DarkStudyBg,
    onBackground = ChalkTextLight,
    surface = DarkStudySurface,
    onSurface = ChalkTextLight,
    surfaceVariant = DarkStudyVariant,
    onSurfaceVariant = ChalkTextMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2B3B36),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Use our intentional warm storybook palette consistently instead of overriding with wallpaper colors.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
