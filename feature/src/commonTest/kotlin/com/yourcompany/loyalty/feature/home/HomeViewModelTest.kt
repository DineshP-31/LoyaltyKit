package com.yourcompany.loyalty.feature.home

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.usecase.GetLoyaltyCardUseCase
import com.yourcompany.loyalty.feature.TestLoyaltyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000)
    private val fixedClock = object : Clock { override fun now() = now }

    private val visits = LoyaltyRule.Visits(visitsPerReward = 6, expiryDays = 365)
    private val config = BrandConfig("barber", "Sharp Cuts", visits)
    private val card = LoyaltyCard("Marcus", "barber", visits, progress = 3, rewardsAvailable = 0, lastActivity = now - 40.days)

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repository: TestLoyaltyRepository) =
        HomeViewModel(GetLoyaltyCardUseCase(repository, config), config, fixedClock)

    @Test
    fun loadingThenContent() = runTest(dispatcher) {
        val repository = TestLoyaltyRepository(Result.success(card), latency = 800.milliseconds)
        val vm = viewModel(repository)
        assertEquals(HomeUiState.Loading, vm.state.value)

        advanceUntilIdle()

        val content = assertIs<HomeUiState.Content>(vm.state.value)
        assertEquals("Sharp Cuts", content.brandName)
        assertEquals(card, content.card)
        assertEquals(325, content.daysUntilVisitsExpire)
        // First load may use the cache warmed by the splash screen.
        assertEquals(false, repository.calls.single().forceRefresh)
    }

    @Test
    fun errorThenRetryRecovers() = runTest(dispatcher) {
        val repository = TestLoyaltyRepository(Result.failure(IllegalStateException("offline")))
        val vm = viewModel(repository)

        advanceUntilIdle()
        assertEquals(HomeUiState.Error, vm.state.value)

        repository.result = Result.success(card)
        vm.onAction(HomeAction.Retry)
        assertEquals(HomeUiState.Loading, vm.state.value)
        advanceUntilIdle()

        assertIs<HomeUiState.Content>(vm.state.value)
        assertTrue(repository.calls.last().forceRefresh)
    }

    @Test
    fun refreshShowsIndicatorAndUpdatesCard() = runTest(dispatcher) {
        val repository = TestLoyaltyRepository(Result.success(card))
        val vm = viewModel(repository)
        advanceUntilIdle()

        repository.result = Result.success(card.copy(progress = 4))
        vm.onAction(HomeAction.Refresh)
        assertTrue(assertIs<HomeUiState.Content>(vm.state.value).isRefreshing)

        advanceUntilIdle()
        val content = assertIs<HomeUiState.Content>(vm.state.value)
        assertEquals(4, content.card.progress)
        assertEquals(false, content.isRefreshing)
    }

    @Test
    fun failedRefreshKeepsTheExistingCard() = runTest(dispatcher) {
        val repository = TestLoyaltyRepository(Result.success(card))
        val vm = viewModel(repository)
        advanceUntilIdle()

        repository.result = Result.failure(IllegalStateException("offline"))
        vm.onAction(HomeAction.Refresh)
        advanceUntilIdle()

        val content = assertIs<HomeUiState.Content>(vm.state.value)
        assertEquals(card, content.card)
        assertTrue(content.refreshFailed)
        assertEquals(false, content.isRefreshing)
    }
}
