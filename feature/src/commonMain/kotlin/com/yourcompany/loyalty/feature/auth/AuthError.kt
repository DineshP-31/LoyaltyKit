package com.yourcompany.loyalty.feature.auth

import com.yourcompany.loyalty.core.domain.model.AuthException

/** Failures shown above the submit button, as opposed to next to a field. */
enum class AuthError { InvalidCredentials, EmailAlreadyRegistered, Network, Unexpected }

internal fun Throwable.toAuthError(): AuthError = when (this) {
    is AuthException.InvalidCredentials -> AuthError.InvalidCredentials
    is AuthException.EmailAlreadyRegistered -> AuthError.EmailAlreadyRegistered
    is AuthException.Network -> AuthError.Network
    else -> AuthError.Unexpected
}
