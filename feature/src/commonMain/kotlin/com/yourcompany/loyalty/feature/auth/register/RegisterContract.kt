package com.yourcompany.loyalty.feature.auth.register

import com.yourcompany.loyalty.core.domain.validation.FieldError
import com.yourcompany.loyalty.feature.auth.AuthError

data class RegisterUiState(
    val brandName: String,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: FieldError? = null,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val confirmPasswordError: FieldError? = null,
    val error: AuthError? = null,
    val isSubmitting: Boolean = false,
) {
    val hasFieldErrors: Boolean
        get() = listOfNotNull(nameError, emailError, passwordError, confirmPasswordError).isNotEmpty()
}

sealed interface RegisterAction {
    data class NameChanged(val value: String) : RegisterAction
    data class EmailChanged(val value: String) : RegisterAction
    data class PasswordChanged(val value: String) : RegisterAction
    data class ConfirmPasswordChanged(val value: String) : RegisterAction
    data object Submit : RegisterAction
    data object BackToLogin : RegisterAction
}

sealed interface RegisterEvent {
    data object NavigateToHome : RegisterEvent
    data object NavigateToLogin : RegisterEvent
}
