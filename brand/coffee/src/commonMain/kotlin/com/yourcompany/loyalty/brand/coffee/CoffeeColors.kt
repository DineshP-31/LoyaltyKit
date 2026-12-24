package com.yourcompany.loyalty.brand.coffee

import androidx.compose.ui.graphics.Color
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyColors

// Brand palette: espresso #3B2418, crema #F6EBDD, caramel #C8823A, foam #FFFBF5.
private val Espresso = Color(0xFF3B2418)
private val Crema = Color(0xFFF6EBDD)
private val Caramel = Color(0xFFC8823A)
private val Foam = Color(0xFFFFFBF5)

internal val CoffeeLightColors = LoyaltyColors(
    background = Crema,
    surface = Foam,
    surfaceVariant = Color(0xFFEFDFCB),
    onSurface = Espresso,
    onSurfaceMuted = Color(0xFF6B5143),
    primary = Espresso,
    onPrimary = Foam,
    accent = Caramel,
    outline = Color(0xFFD8C0A4),
    error = Color(0xFFB3261E),
    stampFilled = Color(0xFF9E5F28), // deep caramel, keeps foam icons legible
    stampEmpty = Foam,
    rewardReady = Caramel,
)

internal val CoffeeDarkColors = LoyaltyColors(
    background = Color(0xFF1C120C),
    surface = Color(0xFF2A1B13),
    surfaceVariant = Color(0xFF3A271C),
    onSurface = Crema,
    onSurfaceMuted = Color(0xFFCDB8A3),
    primary = Caramel,
    onPrimary = Color(0xFF1C120C),
    accent = Color(0xFFE0A867),
    outline = Color(0xFF5E4536),
    error = Color(0xFFF2B8B5),
    stampFilled = Caramel,
    stampEmpty = Color(0xFF2A1B13),
    rewardReady = Color(0xFFE0A867),
)
