package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

/** Highlights that a reward can be claimed. */
@Composable
fun RewardBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = LoyaltyTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = LoyaltyTheme.shapes.card,
        color = colors.surfaceVariant,
        contentColor = colors.onSurface,
        border = BorderStroke(2.dp, colors.rewardReady),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoyaltyTheme.spacing.md),
            modifier = Modifier.padding(LoyaltyTheme.spacing.md),
        ) {
            Box(Modifier.size(32.dp).background(colors.rewardReady, LoyaltyTheme.shapes.chip))
            Column {
                Text(title, style = LoyaltyTheme.typography.title)
                Text(message, style = LoyaltyTheme.typography.body)
            }
        }
    }
}
