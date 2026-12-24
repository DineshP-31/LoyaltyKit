package com.yourcompany.loyalty.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yourcompany.loyalty.core.designsystem.component.PointsMilestone
import com.yourcompany.loyalty.core.designsystem.component.PointsProgressCard
import com.yourcompany.loyalty.core.designsystem.component.RewardBanner
import com.yourcompany.loyalty.core.designsystem.component.StampCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.home_free_slot
import com.yourcompany.loyalty.feature.resources.home_points_all_unlocked
import com.yourcompany.loyalty.feature.resources.home_points_earn_rate
import com.yourcompany.loyalty.feature.resources.home_points_label
import com.yourcompany.loyalty.feature.resources.home_points_next_tier
import com.yourcompany.loyalty.feature.resources.home_points_title
import com.yourcompany.loyalty.feature.resources.home_reward_message
import com.yourcompany.loyalty.feature.resources.home_reward_title
import com.yourcompany.loyalty.feature.resources.home_stamps_progress
import com.yourcompany.loyalty.feature.resources.home_stamps_title
import com.yourcompany.loyalty.feature.resources.home_visits_expiry
import com.yourcompany.loyalty.feature.resources.home_visits_progress
import com.yourcompany.loyalty.feature.resources.home_visits_title
import org.jetbrains.compose.resources.stringResource

/*
 * Building blocks of the Home screen. Public so brand-specific Home layouts can reuse them.
 */

/** The right card for the brand's loyalty rule: stamps / visits grid, or points progress. */
@Composable
fun LoyaltyCardSection(content: HomeUiState.Content, modifier: Modifier = Modifier) {
    val card = content.card
    when (val rule = card.rule) {
        is LoyaltyRule.Stamps -> StampCard(
            title = stringResource(Res.string.home_stamps_title),
            subtitle = stringResource(Res.string.home_stamps_progress, card.progress, rule.stampsRequired),
            collected = card.progress,
            totalSlots = rule.totalSlots,
            rewardLabel = stringResource(Res.string.home_free_slot),
            modifier = modifier,
        )

        is LoyaltyRule.Visits -> StampCard(
            title = stringResource(Res.string.home_visits_title),
            subtitle = stringResource(Res.string.home_visits_progress, card.progress, rule.paidVisitsRequired),
            collected = card.progress,
            totalSlots = rule.visitsPerReward,
            rewardLabel = stringResource(Res.string.home_free_slot),
            footnote = content.daysUntilVisitsExpire?.let {
                stringResource(Res.string.home_visits_expiry, rule.expiryDays, it)
            },
            modifier = modifier,
        )

        is LoyaltyRule.Points -> {
            val next = rule.nextTier(card.progress)
            PointsProgressCard(
                title = stringResource(Res.string.home_points_title),
                points = card.progress,
                pointsLabel = stringResource(Res.string.home_points_label),
                milestones = rule.sortedTiers.map { PointsMilestone(it.points, it.name) },
                caption = buildString {
                    append(
                        if (next != null) stringResource(Res.string.home_points_next_tier, next.points - card.progress, next.name)
                        else stringResource(Res.string.home_points_all_unlocked),
                    )
                    append(" ")
                    append(stringResource(Res.string.home_points_earn_rate, rule.pointsPerPound))
                },
                modifier = modifier,
            )
        }
    }
}

@Composable
fun RewardAvailableBanner(modifier: Modifier = Modifier) {
    RewardBanner(
        title = stringResource(Res.string.home_reward_title),
        message = stringResource(Res.string.home_reward_message),
        modifier = modifier,
    )
}
