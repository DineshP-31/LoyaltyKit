package com.yourcompany.loyalty.core.data

import com.yourcompany.loyalty.core.data.repository.FakeLoyaltyRepository
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FakeLoyaltyRepositoryTest {

    @Test
    fun everyBrandHasSampleDataMatchingItsRule() = runTest {
        val repository = FakeLoyaltyRepository()
        assertIs<LoyaltyRule.Stamps>(repository.getCard("coffee").getOrThrow().rule)
        assertIs<LoyaltyRule.Points>(repository.getCard("restaurant").getOrThrow().rule)
        assertIs<LoyaltyRule.Visits>(repository.getCard("barber").getOrThrow().rule)
    }

    @Test
    fun simulatesLatencyThenServesFromCache() = runTest {
        val repository = FakeLoyaltyRepository()

        repository.getCard("coffee")
        assertEquals(800, currentTime)

        repository.getCard("coffee")
        assertEquals(800, currentTime, "cached read should not hit the network")

        repository.getCard("coffee", forceRefresh = true)
        assertEquals(1600, currentTime)
    }

    @Test
    fun unknownTenantFails() = runTest {
        assertTrue(FakeLoyaltyRepository().getCard("nope").isFailure)
    }
}
