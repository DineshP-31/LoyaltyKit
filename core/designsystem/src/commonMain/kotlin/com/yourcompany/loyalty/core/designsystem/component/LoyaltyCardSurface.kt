package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

/** Card container shared by the loyalty cards: brand surface, shape and outline. */
@Composable
fun LoyaltyCardSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = LoyaltyTheme.shapes.card,
        color = LoyaltyTheme.colors.surface,
        contentColor = LoyaltyTheme.colors.onSurface,
        border = BorderStroke(1.dp, LoyaltyTheme.colors.outline),
    ) {
        Column(Modifier.padding(LoyaltyTheme.spacing.lg), content = content)
    }
}
