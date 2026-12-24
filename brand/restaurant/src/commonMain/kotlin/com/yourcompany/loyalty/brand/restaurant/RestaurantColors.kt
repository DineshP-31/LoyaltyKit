package com.yourcompany.loyalty.brand.restaurant

import androidx.compose.ui.graphics.Color
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyColors

// Brand palette: charcoal #1E1E1C, ivory #F5F1E8, gold #C9A24A, olive #6B7A3A.
private val Charcoal = Color(0xFF1E1E1C)
private val Ivory = Color(0xFFF5F1E8)
private val Gold = Color(0xFFC9A24A)
private val Olive = Color(0xFF6B7A3A)

internal val RestaurantLightColors = LoyaltyColors(
    background = Ivory,
    surface = Color(0xFFFBF9F4),
    surfaceVariant = Color(0xFFECE5D6),
    onSurface = Charcoal,
    onSurfaceMuted = Color(0xFF5A584F),
    primary = Charcoal,
    onPrimary = Ivory,
    accent = Gold,
    outline = Color(0xFFD6CCB5),
    error = Color(0xFFA3261E),
    stampFilled = Color(0xFF55612D), // deeper olive, keeps ivory icons legible
    stampEmpty = Color(0xFFFBF9F4),
    rewardReady = Olive,
)

/** The signature look: dark with gold. */
internal val RestaurantDarkColors = LoyaltyColors(
    background = Charcoal,
    surface = Color(0xFF282826),
    surfaceVariant = Color(0xFF34332F),
    onSurface = Ivory,
    onSurfaceMuted = Color(0xFFB9B3A5),
    primary = Gold,
    onPrimary = Charcoal,
    accent = Gold,
    outline = Color(0xFF4A4840),
    error = Color(0xFFF2B8B5),
    stampFilled = Gold,
    stampEmpty = Color(0xFF282826),
    rewardReady = Color(0xFFA3B464),
)
