package com.yourcompany.loyalty.core.domain.model

/** How a brand rewards its customers. Each brand's [BrandConfig] picks exactly one rule. */
sealed interface LoyaltyRule {

    /** Collect [stampsRequired] stamps; the next item is free (e.g. 9 stamps, 10th coffee free). */
    data class Stamps(val stampsRequired: Int) : LoyaltyRule {
        init { require(stampsRequired > 0) }

        /** Slots shown on the card, including the free one. */
        val totalSlots: Int get() = stampsRequired + 1
    }

    /** Earn [pointsPerPound] points per £1 spent and redeem at the given [tiers]. */
    data class Points(val pointsPerPound: Int, val tiers: List<RewardTier>) : LoyaltyRule {
        init { require(tiers.isNotEmpty()) }

        val sortedTiers: List<RewardTier> get() = tiers.sortedBy { it.points }

        /** The first tier the customer hasn't reached yet, or null when every tier is unlocked. */
        fun nextTier(balance: Int): RewardTier? = sortedTiers.firstOrNull { it.points > balance }
    }

    /**
     * Every [visitsPerReward]th visit is free (e.g. 6 visits, 6th haircut free), and visits
     * expire [expiryDays] days after they were recorded.
     */
    data class Visits(val visitsPerReward: Int, val expiryDays: Int) : LoyaltyRule {
        init { require(visitsPerReward > 1 && expiryDays > 0) }

        /** Paid visits needed before the free one. */
        val paidVisitsRequired: Int get() = visitsPerReward - 1
    }
}

data class RewardTier(val points: Int, val name: String)
