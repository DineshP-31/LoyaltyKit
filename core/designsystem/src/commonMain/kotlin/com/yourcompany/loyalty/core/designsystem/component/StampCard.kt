package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

/**
 * A grid of [totalSlots] stamps (used by the Stamps and Visits rules). The last slot is the free
 * reward and is captioned with [rewardLabel]. Each slot is drawn by the brand's
 * [com.yourcompany.loyalty.core.designsystem.theme.StampCardStyle.stamp].
 *
 * @param collected stamps earned so far (filled slots, counted from the start).
 */
@Composable
fun StampCard(
    title: String,
    collected: Int,
    totalSlots: Int,
    rewardLabel: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    footnote: String? = null,
) {
    val style = LoyaltyTheme.components.stampCard
    val spacing = LoyaltyTheme.spacing
    val rewardReady = collected >= totalSlots - 1

    LoyaltyCardSurface(modifier.semantics(mergeDescendants = true) {}) {
        Text(title, style = LoyaltyTheme.typography.title)
        subtitle?.let {
            Text(it, style = LoyaltyTheme.typography.body, color = LoyaltyTheme.colors.onSurfaceMuted)
        }
        Spacer(Modifier.height(spacing.md))

        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = "$collected of ${totalSlots - 1}"
            },
        ) {
            (0 until totalSlots).chunked(style.columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { index ->
                        val isRewardSlot = index == totalSlots - 1
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                Modifier
                                    .widthIn(max = style.maxStampSize)
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                            ) {
                                style.stamp(if (isRewardSlot) rewardReady else index < collected, index)
                            }
                            if (isRewardSlot) {
                                Text(
                                    rewardLabel,
                                    style = LoyaltyTheme.typography.caption,
                                    color = if (rewardReady) LoyaltyTheme.colors.onSurface else LoyaltyTheme.colors.onSurfaceMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = spacing.xs),
                                )
                            }
                        }
                    }
                    // Keep the last row aligned to the grid.
                    repeat(style.columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        footnote?.let {
            Spacer(Modifier.height(spacing.md))
            Text(it, style = LoyaltyTheme.typography.caption, color = LoyaltyTheme.colors.onSurfaceMuted)
        }
    }
}

/**
 * A ready-made stamp brands can plug into their [com.yourcompany.loyalty.core.designsystem.theme.StampCardStyle]:
 * the brand's stamp icon on a filled [shape], or an outlined empty slot.
 */
@Composable
fun DefaultStamp(filled: Boolean, shape: Shape = CircleShape) {
    val colors = LoyaltyTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(if (filled) colors.stampFilled else colors.stampEmpty)
            .border(if (filled) 0.dp else 1.5.dp, colors.outline, shape),
    ) {
        Image(
            painter = LoyaltyTheme.assets.stampIcon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (filled) colors.onPrimary else colors.outline),
            alpha = if (filled) 1f else 0.6f,
            modifier = Modifier.fillMaxSize(0.55f),
        )
    }
}
