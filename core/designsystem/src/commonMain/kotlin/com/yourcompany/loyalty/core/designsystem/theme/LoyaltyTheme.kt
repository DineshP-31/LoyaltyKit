package com.yourcompany.loyalty.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private fun missing(name: String): Nothing = error("$name not provided. Wrap your UI in LoyaltyTheme(brand).")

val LocalLoyaltyColors = staticCompositionLocalOf<LoyaltyColors> { missing("LoyaltyColors") }
val LocalLoyaltyTypography = staticCompositionLocalOf<LoyaltyTypography> { missing("LoyaltyTypography") }
val LocalLoyaltyShapes = staticCompositionLocalOf<LoyaltyShapes> { missing("LoyaltyShapes") }
val LocalLoyaltySpacing = staticCompositionLocalOf { LoyaltySpacing() }
val LocalLoyaltyAssets = staticCompositionLocalOf<LoyaltyAssets> { missing("LoyaltyAssets") }
val LocalComponentStyles = staticCompositionLocalOf<ComponentStyles> { missing("ComponentStyles") }

/**
 * Provides [brand]'s tokens to the tree and maps them onto [MaterialTheme], so stock Material
 * components (progress indicators, pull-to-refresh, text fields…) are on-brand too.
 */
@Composable
fun LoyaltyTheme(
    brand: Brand,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val tokens = brand.tokens(darkTheme)
    CompositionLocalProvider(
        LocalLoyaltyColors provides tokens.colors,
        LocalLoyaltyTypography provides tokens.typography,
        LocalLoyaltyShapes provides tokens.shapes,
        LocalLoyaltySpacing provides tokens.spacing,
        LocalLoyaltyAssets provides tokens.assets,
        LocalComponentStyles provides tokens.components,
    ) {
        MaterialTheme(
            colorScheme = tokens.colors.toColorScheme(darkTheme),
            typography = tokens.typography.toMaterialTypography(),
            shapes = tokens.shapes.toMaterialShapes(),
            content = content,
        )
    }
}

/** Accessors for the current brand's tokens, mirroring `MaterialTheme.colorScheme` etc. */
object LoyaltyTheme {
    val colors: LoyaltyColors
        @Composable @ReadOnlyComposable get() = LocalLoyaltyColors.current
    val typography: LoyaltyTypography
        @Composable @ReadOnlyComposable get() = LocalLoyaltyTypography.current
    val shapes: LoyaltyShapes
        @Composable @ReadOnlyComposable get() = LocalLoyaltyShapes.current
    val spacing: LoyaltySpacing
        @Composable @ReadOnlyComposable get() = LocalLoyaltySpacing.current
    val assets: LoyaltyAssets
        @Composable @ReadOnlyComposable get() = LocalLoyaltyAssets.current
    val components: ComponentStyles
        @Composable @ReadOnlyComposable get() = LocalComponentStyles.current
}

internal fun LoyaltyColors.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = surfaceVariant,
        onPrimaryContainer = onSurface,
        secondary = accent,
        onSecondary = onPrimary,
        secondaryContainer = surfaceVariant,
        onSecondaryContainer = onSurface,
        tertiary = rewardReady,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceMuted,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceVariant,
        surfaceContainerHighest = surfaceVariant,
        outline = outline,
        outlineVariant = outline,
        error = error,
    )
}

internal fun LoyaltyTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = display,
    displayMedium = display,
    displaySmall = display,
    headlineLarge = headline,
    headlineMedium = headline,
    headlineSmall = headline,
    titleLarge = title,
    titleMedium = title,
    titleSmall = label,
    bodyLarge = body,
    bodyMedium = body,
    bodySmall = caption,
    labelLarge = label,
    labelMedium = label,
    labelSmall = caption,
)

internal fun LoyaltyShapes.toMaterialShapes(): Shapes = Shapes(
    extraSmall = chip,
    small = chip,
    medium = card,
    large = card,
    extraLarge = sheet,
)
