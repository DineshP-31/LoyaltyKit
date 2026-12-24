package com.yourcompany.loyalty.core.domain

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.usecase.GetLoyaltyCardUseCase
import com.yourcompany.loyalty.core.domain.usecase.InitializeAppUseCase
import com.yourcompany.loyalty.core.domain.usecase.LaunchState
import com.yourcompany.loyalty.core.domain.usecase.LoginUseCase
import com.yourcompany.loyalty.core.domain.usecase.RegisterUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

private val rule = LoyaltyRule.Stamps(stampsRequired = 9)
private val config = BrandConfig(tenantId = "coffee", displayName = "Bean House", loyaltyRule = rule)
private val card = LoyaltyCard("Amara", "coffee", rule, progress = 4, rewardsAvailable = 0, lastActivity = Instant.fromEpochSeconds(0))

class GetLoyaltyCardUseCaseTest {

    @Test
    fun returnsTheCardForTheBrandsTenant() = runTest {
        val repository = TestLoyaltyRepository(Result.success(card))

        val result = GetLoyaltyCardUseCase(repository, config)()

        assertEquals(card, result.getOrThrow())
        assertEquals(listOf(TestLoyaltyRepository.Call("coffee", forceRefresh = false)), repository.calls)
    }

    @Test
    fun passesForceRefreshThrough() = runTest {
        val repository = TestLoyaltyRepository(Result.success(card))

        GetLoyaltyCardUseCase(repository, config)(forceRefresh = true)

        assertTrue(repository.calls.single().forceRefresh)
    }

    @Test
    fun propagatesFailures() = runTest {
        val error = IllegalStateException("offline")
        val repository = TestLoyaltyRepository(Result.failure(error))

        val result = GetLoyaltyCardUseCase(repository, config)()

        assertEquals(error, result.exceptionOrNull())
    }
}

class InitializeAppUseCaseTest {

    private val user = User("1", "Amara", "amara@example.com")

    @Test
    fun warmsTheCacheWithAFreshFetchWhenSignedIn() = runTest {
        val repository = TestLoyaltyRepository(Result.success(card))

        val result = InitializeAppUseCase(TestAuthRepository(currentUser = user), repository, config)()

        assertEquals(LaunchState.SignedIn, result.getOrThrow())
        assertEquals(listOf(TestLoyaltyRepository.Call("coffee", forceRefresh = true)), repository.calls)
    }

    @Test
    fun skipsTheCardWhenSignedOut() = runTest {
        val repository = TestLoyaltyRepository(Result.success(card))

        val result = InitializeAppUseCase(TestAuthRepository(currentUser = null), repository, config)()

        assertEquals(LaunchState.SignedOut, result.getOrThrow())
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun failsWhenTheRepositoryFails() = runTest {
        val repository = TestLoyaltyRepository(Result.failure(IllegalStateException("offline")))

        val result = InitializeAppUseCase(TestAuthRepository(currentUser = user), repository, config)()

        assertTrue(result.isFailure)
    }
}

class AuthUseCaseTest {

    @Test
    fun loginTrimsTheEmailButNeverThePassword() = runTest {
        val repository = TestAuthRepository()

        LoginUseCase(repository, config)(" amara@example.com ", " secret pass ")

        assertEquals(listOf("coffee", "amara@example.com", " secret pass "), repository.calls.single())
    }

    @Test
    fun registerTrimsNameAndEmailButNeverThePassword() = runTest {
        val repository = TestAuthRepository()

        RegisterUseCase(repository, config)(" Amara ", " amara@example.com ", " secret pass ")

        assertEquals(listOf("coffee", "Amara", "amara@example.com", " secret pass "), repository.calls.single())
    }
}
