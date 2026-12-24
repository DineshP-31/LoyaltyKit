package com.yourcompany.loyalty.feature.auth

import com.yourcompany.loyalty.core.domain.model.AuthException
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.usecase.LoginUseCase
import com.yourcompany.loyalty.core.domain.usecase.RegisterUseCase
import com.yourcompany.loyalty.core.domain.validation.FieldError
import com.yourcompany.loyalty.feature.TestAuthRepository
import com.yourcompany.loyalty.feature.auth.login.LoginAction
import com.yourcompany.loyalty.feature.auth.login.LoginEvent
import com.yourcompany.loyalty.feature.auth.login.LoginViewModel
import com.yourcompany.loyalty.feature.auth.register.RegisterAction
import com.yourcompany.loyalty.feature.auth.register.RegisterEvent
import com.yourcompany.loyalty.feature.auth.register.RegisterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val config = BrandConfig("coffee", "Bean House", LoyaltyRule.Stamps(9))
    private val repository = TestAuthRepository()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun loginViewModel() = LoginViewModel(LoginUseCase(repository, config), config)
    private fun registerViewModel() = RegisterViewModel(RegisterUseCase(repository, config), config)

    private fun LoginViewModel.fillIn() {
        onAction(LoginAction.EmailChanged("amara@example.com"))
        onAction(LoginAction.PasswordChanged("password"))
    }

    private fun RegisterViewModel.fillIn(confirmation: String = "password") {
        onAction(RegisterAction.NameChanged("Amara"))
        onAction(RegisterAction.EmailChanged("amara@example.com"))
        onAction(RegisterAction.PasswordChanged("password"))
        onAction(RegisterAction.ConfirmPasswordChanged(confirmation))
    }

    @Test
    fun loginSubmitsOnceThenNavigatesHome() = runTest(dispatcher) {
        val vm = loginViewModel()
        vm.fillIn()
        vm.onAction(LoginAction.Submit)
        vm.onAction(LoginAction.Submit)
        assertTrue(vm.state.value.isSubmitting)

        advanceUntilIdle()

        assertEquals(LoginEvent.NavigateToHome, vm.events.first())
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun loginValidatesBeforeCallingTheServer() = runTest(dispatcher) {
        val vm = loginViewModel()
        vm.onAction(LoginAction.EmailChanged("amara"))
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        assertEquals(FieldError.InvalidEmail, vm.state.value.emailError)
        assertEquals(FieldError.Required, vm.state.value.passwordError)
        assertFalse(vm.state.value.isSubmitting)
        assertTrue(repository.calls.isEmpty())

        vm.onAction(LoginAction.EmailChanged("amara@"))
        assertNull(vm.state.value.emailError, "typing clears the error")
    }

    @Test
    fun loginFailureShowsTheReasonAndAllowsRetry() = runTest(dispatcher) {
        repository.result = Result.failure(AuthException.InvalidCredentials())
        val vm = loginViewModel()
        vm.fillIn()
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        assertEquals(AuthError.InvalidCredentials, vm.state.value.error)
        assertFalse(vm.state.value.isSubmitting)
        assertEquals("amara@example.com", vm.state.value.email)
    }

    @Test
    fun registerNavigatesHome() = runTest(dispatcher) {
        val vm = registerViewModel()
        vm.fillIn()
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()

        assertEquals(RegisterEvent.NavigateToHome, vm.events.first())
        assertEquals(listOf("coffee", "Amara", "amara@example.com", "password"), repository.calls.single())
    }

    @Test
    fun registerRejectsMismatchedPasswords() = runTest(dispatcher) {
        val vm = registerViewModel()
        vm.fillIn(confirmation = "passw0rd")
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()

        assertEquals(FieldError.PasswordsDoNotMatch, vm.state.value.confirmPasswordError)
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun registerReportsATakenEmail() = runTest(dispatcher) {
        repository.result = Result.failure(AuthException.EmailAlreadyRegistered())
        val vm = registerViewModel()
        vm.fillIn()
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()

        assertEquals(AuthError.EmailAlreadyRegistered, vm.state.value.error)
        assertFalse(vm.state.value.isSubmitting)
    }
}
