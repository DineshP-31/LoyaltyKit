package com.yourcompany.loyalty.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.usecase.RegisterUseCase
import com.yourcompany.loyalty.core.domain.validation.AuthValidation
import com.yourcompany.loyalty.feature.auth.toAuthError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val register: RegisterUseCase,
    brandConfig: BrandConfig,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState(brandName = brandConfig.displayName))
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events: Flow<RegisterEvent> = _events.receiveAsFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.NameChanged ->
                _state.update { it.copy(name = action.value, nameError = null, error = null) }
            is RegisterAction.EmailChanged ->
                _state.update { it.copy(email = action.value, emailError = null, error = null) }
            is RegisterAction.PasswordChanged ->
                _state.update { it.copy(password = action.value, passwordError = null, confirmPasswordError = null, error = null) }
            is RegisterAction.ConfirmPasswordChanged ->
                _state.update { it.copy(confirmPassword = action.value, confirmPasswordError = null, error = null) }
            RegisterAction.Submit -> submit()
            RegisterAction.BackToLogin -> _events.trySend(RegisterEvent.NavigateToLogin)
        }
    }

    private fun submit() {
        if (_state.value.isSubmitting) return
        val form = _state.value.let {
            it.copy(
                nameError = AuthValidation.required(it.name),
                emailError = AuthValidation.email(it.email),
                passwordError = AuthValidation.newPassword(it.password),
                confirmPasswordError = AuthValidation.passwordConfirmation(it.password, it.confirmPassword),
                error = null,
            )
        }
        _state.value = form.copy(isSubmitting = !form.hasFieldErrors)
        if (form.hasFieldErrors) return

        viewModelScope.launch {
            register(form.name, form.email, form.password)
                .onSuccess { _events.send(RegisterEvent.NavigateToHome) } // Stay disabled until we've navigated.
                .onFailure { e -> _state.update { it.copy(isSubmitting = false, error = e.toAuthError()) } }
        }
    }
}
