package com.yourcompany.loyalty.feature.splash

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.usecase.InitializeAppUseCase
import com.yourcompany.loyalty.feature.TestAuthRepository
import com.yourcompany.loyalty.feature.TestLoyaltyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val rule = LoyaltyRule.Stamps(9)
    private val config = BrandConfig("coffee", "Bean House", rule)
    private val card = LoyaltyCard("Amara", "coffee", rule, 1, 0, Instant.fromEpochSeconds(0))

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private val user = User("1", "Amara", "amara@example.com")

    private fun viewModel(repository: TestLoyaltyRepository, signedInUser: User? = user) =
        SplashViewModel(InitializeAppUseCase(TestAuthRepository(signedInUser), repository, config))

    @Test
    fun navigatesToLoginWhenSignedOut() = runTest(dispatcher) {
        val vm = viewModel(TestLoyaltyRepository(Result.success(card)), signedInUser = null)

        advanceUntilIdle()

        assertEquals(SplashEvent.NavigateToLogin, vm.events.first())
    }

    @Test
    fun navigatesToHomeAfterInitialisation() = runTest(dispatcher) {
        val vm = viewModel(TestLoyaltyRepository(Result.success(card), latency = 300.milliseconds))
        assertEquals(SplashUiState.Loading, vm.state.value)

        advanceUntilIdle()

        assertEquals(SplashUiState.Content, vm.state.value)
        assertEquals(SplashEvent.NavigateToHome, vm.events.first())
    }

    @Test
    fun staysVisibleForAtLeastOneSecondEvenIfInitIsFast() = runTest(dispatcher) {
        val vm = viewModel(TestLoyaltyRepository(Result.success(card), latency = 100.milliseconds))

        advanceTimeBy(999.milliseconds)
        runCurrent()
        assertEquals(SplashUiState.Loading, vm.state.value)

        advanceTimeBy(2.milliseconds)
        runCurrent()
        assertEquals(SplashUiState.Content, vm.state.value)
    }

    @Test
    fun waitsForSlowInitialisationBeyondTheMinimum() = runTest(dispatcher) {
        val vm = viewModel(TestLoyaltyRepository(Result.success(card), latency = 2_500.milliseconds))

        advanceTimeBy(2_000.milliseconds)
        runCurrent()
        assertEquals(SplashUiState.Loading, vm.state.value)

        advanceUntilIdle()
        assertEquals(SplashUiState.Content, vm.state.value)
    }

    @Test
    fun showsErrorAndRetryRecovers() = runTest(dispatcher) {
        val repository = TestLoyaltyRepository(Result.failure(IllegalStateException("offline")))
        val vm = viewModel(repository)

        advanceUntilIdle()
        assertEquals(SplashUiState.Error, vm.state.value)

        repository.result = Result.success(card)
        vm.onAction(SplashAction.Retry)
        assertEquals(SplashUiState.Loading, vm.state.value)

        advanceUntilIdle()
        assertEquals(SplashUiState.Content, vm.state.value)
        assertEquals(SplashEvent.NavigateToHome, vm.events.first())
        assertEquals(2, repository.calls.size)
    }
}
