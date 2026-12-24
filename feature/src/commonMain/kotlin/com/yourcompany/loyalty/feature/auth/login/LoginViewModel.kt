package com.yourcompany.loyalty.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.usecase.LoginUseCase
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

class LoginViewModel(
    private val login: LoginUseCase,
    brandConfig: BrandConfig,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState(brandName = brandConfig.displayName))
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged ->
                _state.update { it.copy(email = action.value, emailError = null, error = null) }
            is LoginAction.PasswordChanged ->
                _state.update { it.copy(password = action.value, passwordError = null, error = null) }
            LoginAction.Submit -> submit()
            LoginAction.CreateAccount -> _events.trySend(LoginEvent.NavigateToRegister)
        }
    }

    private fun submit() {
        if (_state.value.isSubmitting) return
        val form = _state.value.let {
            it.copy(
                emailError = AuthValidation.email(it.email),
                // Length rules only apply to new passwords; the server decides whether this one is right.
                passwordError = AuthValidation.required(it.password),
                error = null,
            )
        }
        val isValid = form.emailError == null && form.passwordError == null
        _state.value = form.copy(isSubmitting = isValid)
        if (!isValid) return

        viewModelScope.launch {
            login(form.email, form.password)
                .onSuccess { _events.send(LoginEvent.NavigateToHome) } // Stay disabled until we've navigated.
                .onFailure { e -> _state.update { it.copy(isSubmitting = false, error = e.toAuthError()) } }
        }
    }
}
