package com.yourcompany.loyalty.brand.barber

import androidx.compose.ui.graphics.Color
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyColors

// Brand palette: black #111111, white #FAFAFA, red #C62828, steel #9AA0A6.
private val Black = Color(0xFF111111)
private val White = Color(0xFFFAFAFA)
private val Red = Color(0xFFC62828)
private val Steel = Color(0xFF9AA0A6)

internal val BarberLightColors = LoyaltyColors(
    background = White,
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDEDED),
    onSurface = Black,
    onSurfaceMuted = Color(0xFF5B6066), // steel is too light for text on white
    primary = Red,
    onPrimary = White,
    accent = Red,
    outline = Steel,
    error = Color(0xFFB00020),
    stampFilled = Black,
    stampEmpty = Color(0xFFFFFFFF),
    rewardReady = Red,
)

internal val BarberDarkColors = LoyaltyColors(
    background = Black,
    surface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFF262626),
    onSurface = White,
    onSurfaceMuted = Steel,
    primary = Red,
    onPrimary = White,
    accent = Color(0xFFE53935),
    outline = Color(0xFF6B7075),
    error = Color(0xFFFF8A80),
    stampFilled = Red,
    stampEmpty = Color(0xFF1A1A1A),
    rewardReady = Color(0xFFFF5252),
)
