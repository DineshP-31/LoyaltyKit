package com.yourcompany.loyalty.core.designsystem.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyColors
import kotlin.math.max
import kotlin.math.min

/** WCAG 2.x contrast ratio between two opaque colours (1.0–21.0). */
fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = foreground.luminance().toDouble()
    val l2 = background.luminance().toDouble()
    return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
}

/** Every text-on-background pairing the shared components actually render. */
fun LoyaltyColors.textContrastPairs(): Map<String, Pair<Color, Color>> = mapOf(
    "onSurface/background" to (onSurface to background),
    "onSurface/surface" to (onSurface to surface),
    "onSurface/surfaceVariant" to (onSurface to surfaceVariant),
    "onSurfaceMuted/background" to (onSurfaceMuted to background),
    "onSurfaceMuted/surface" to (onSurfaceMuted to surface),
    "onPrimary/primary" to (onPrimary to primary),
    "onPrimary/stampFilled" to (onPrimary to stampFilled),
    "error/background" to (error to background),
)

/** Pairs below [minimum] (WCAG AA for body text by default), formatted for test failures. */
fun LoyaltyColors.contrastViolations(minimum: Double = 4.5): List<String> =
    textContrastPairs().mapNotNull { (name, pair) ->
        val ratio = contrastRatio(pair.first, pair.second)
        if (ratio < minimum) "$name = ${(ratio * 100).toInt() / 100.0}:1" else null
    }
