package com.yourcompany.loyalty.feature.auth.login

import com.yourcompany.loyalty.core.domain.validation.FieldError
import com.yourcompany.loyalty.feature.auth.AuthError

data class LoginUiState(
    val brandName: String,
    val email: String = "",
    val password: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val error: AuthError? = null,
    val isSubmitting: Boolean = false,
)

sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object Submit : LoginAction
    data object CreateAccount : LoginAction
}

sealed interface LoginEvent {
    data object NavigateToHome : LoginEvent
    data object NavigateToRegister : LoginEvent
}
