package com.yourcompany.loyalty.core.domain

import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.model.RewardTier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class LoyaltyCardTest {
    private val now = Instant.fromEpochSeconds(1_800_000_000)

    private fun card(rule: LoyaltyRule, progress: Int, rewards: Int = 0, lastActivity: Instant = now) =
        LoyaltyCard("Test", "t", rule, progress, rewards, lastActivity)

    @Test
    fun stampsRewardIsReadyAfterTheRequiredStamps() {
        val rule = LoyaltyRule.Stamps(stampsRequired = 9)
        assertEquals(10, rule.totalSlots)
        assertFalse(card(rule, progress = 8).isRewardReady)
        assertTrue(card(rule, progress = 9).isRewardReady)
    }

    @Test
    fun sixthVisitIsFree() {
        val rule = LoyaltyRule.Visits(visitsPerReward = 6, expiryDays = 365)
        assertEquals(5, rule.paidVisitsRequired)
        assertFalse(card(rule, progress = 4).isRewardReady)
        assertTrue(card(rule, progress = 5).isRewardReady)
    }

    @Test
    fun pointsNextTier() {
        val rule = LoyaltyRule.Points(10, listOf(RewardTier(1000, "Dinner"), RewardTier(500, "Dessert")))
        assertEquals("Dessert", rule.nextTier(120)?.name)
        assertEquals("Dinner", rule.nextTier(640)?.name)
        assertNull(rule.nextTier(1000))
        assertTrue(card(rule, progress = 640).isRewardReady)
    }

    @Test
    fun visitsExpiryCountsDownFromLastActivity() {
        val rule = LoyaltyRule.Visits(visitsPerReward = 6, expiryDays = 365)
        assertEquals(325, card(rule, 3, lastActivity = now - 40.days).daysUntilVisitsExpire(now))
        assertEquals(0, card(rule, 3, lastActivity = now - 400.days).daysUntilVisitsExpire(now))
        assertNull(card(LoyaltyRule.Stamps(9), 3).daysUntilVisitsExpire(now))
    }
}
