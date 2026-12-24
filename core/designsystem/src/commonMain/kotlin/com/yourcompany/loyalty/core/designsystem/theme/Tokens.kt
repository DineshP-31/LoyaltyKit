package com.yourcompany.loyalty.core.designsystem.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Semantic design tokens. Shared code only ever reads these; raw colours, font files and
 * images live in the brand modules.
 */

@Immutable
data class LoyaltyColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val outline: Color,
    val error: Color,
    val stampFilled: Color,
    val stampEmpty: Color,
    val rewardReady: Color,
)

@Immutable
data class LoyaltyTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
)

@Immutable
data class LoyaltyShapes(
    val card: CornerBasedShape,
    val button: CornerBasedShape,
    val chip: CornerBasedShape,
    val sheet: CornerBasedShape,
)

@Immutable
data class LoyaltySpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 40.dp,
)

@Immutable
data class LoyaltyAssets(
    val logo: Painter,
    val stampIcon: Painter,
)

@Immutable
data class ButtonStyle(
    val height: Dp = 52.dp,
    val uppercase: Boolean = false,
    val letterSpacing: TextUnit = 0.sp,
    val contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp),
)

/**
 * @property columns stamps per row.
 * @property stamp draws one slot. `index` is 0-based; the card adds the "free" caption itself.
 */
@Immutable
class StampCardStyle(
    val columns: Int,
    val maxStampSize: Dp = 56.dp,
    val stamp: @Composable (filled: Boolean, index: Int) -> Unit,
)

@Immutable
data class ComponentStyles(
    val stampCard: StampCardStyle,
    val primaryButton: ButtonStyle,
)

@Immutable
data class BrandTokens(
    val colors: LoyaltyColors,
    val typography: LoyaltyTypography,
    val shapes: LoyaltyShapes,
    val spacing: LoyaltySpacing,
    val assets: LoyaltyAssets,
    val components: ComponentStyles,
)

/** A visual identity. Implementations must supply both light and dark tokens. */
interface Brand {
    @Composable
    fun tokens(darkTheme: Boolean): BrandTokens
}
