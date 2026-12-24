package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

@Immutable
data class PointsMilestone(val points: Int, val label: String)

/**
 * Points balance with a progress bar marked at each reward tier (used by the Points rule).
 *
 * @param caption e.g. "360 points to Dinner for two".
 */
@Composable
fun PointsProgressCard(
    title: String,
    points: Int,
    pointsLabel: String,
    milestones: List<PointsMilestone>,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val colors = LoyaltyTheme.colors
    val spacing = LoyaltyTheme.spacing
    val max = (milestones.maxOfOrNull { it.points } ?: points).coerceAtLeast(1)
    val fraction = (points.toFloat() / max).coerceIn(0f, 1f)

    LoyaltyCardSurface(modifier.semantics(mergeDescendants = true) {}) {
        Text(title, style = LoyaltyTheme.typography.title)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = spacing.sm)) {
            Text(points.toString(), style = LoyaltyTheme.typography.display, color = colors.onSurface)
            Text(
                pointsLabel,
                style = LoyaltyTheme.typography.body,
                color = colors.onSurfaceMuted,
                modifier = Modifier.padding(start = spacing.sm, bottom = spacing.sm),
            )
        }
        Spacer(Modifier.height(spacing.md))

        val trackColor = colors.surfaceVariant
        val fillColor = colors.accent
        val reachedColor = colors.rewardReady
        val markerColor = colors.outline
        Canvas(Modifier.fillMaxWidth().height(12.dp)) {
            val radius = CornerRadius(size.height / 2)
            drawRoundRect(trackColor, cornerRadius = radius)
            drawRoundRect(fillColor, size = Size(size.width * fraction, size.height), cornerRadius = radius)
            milestones.forEach { milestone ->
                val x = size.width * milestone.points / max
                val reached = points >= milestone.points
                drawCircle(
                    color = if (reached) reachedColor else markerColor,
                    radius = size.height * 0.75f,
                    center = Offset(x.coerceIn(size.height, size.width - size.height), size.height / 2),
                )
            }
        }

        // Milestone labels, positioned under their markers.
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = spacing.xs)) {
            val width = maxWidth
            val labelWidth = 96.dp
            milestones.forEach { milestone ->
                val x = width * (milestone.points.toFloat() / max)
                val offset = (x - labelWidth / 2).coerceIn(0.dp, width - labelWidth)
                Box(Modifier.offset(x = offset).width(labelWidth)) {
                    Text(
                        "${milestone.points}\n${milestone.label}",
                        style = LoyaltyTheme.typography.caption,
                        color = colors.onSurfaceMuted,
                        textAlign = if (offset + labelWidth >= width) TextAlign.End else TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.lg))
        Text(caption, style = LoyaltyTheme.typography.body)
    }
}
