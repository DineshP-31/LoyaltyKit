package com.yourcompany.loyalty.brand.barber

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

/** Square, high-contrast slot: a numbered box when empty, scissors on a solid block when filled. */
@Composable
internal fun BarberStamp(filled: Boolean, index: Int) {
    val colors = LoyaltyTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(if (filled) colors.stampFilled else colors.stampEmpty)
            .border(2.dp, if (filled) colors.stampFilled else colors.outline),
    ) {
        if (filled) {
            Image(
                painter = LoyaltyTheme.assets.stampIcon,
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.onPrimary),
                modifier = Modifier.fillMaxSize(0.5f),
            )
        } else {
            Text(
                (index + 1).toString().padStart(2, '0'),
                style = LoyaltyTheme.typography.title,
                color = colors.onSurfaceMuted,
            )
        }
    }
}
