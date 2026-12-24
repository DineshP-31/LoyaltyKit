package com.yourcompany.loyalty.core.domain.model

/** Every way signing in or registering can fail, independent of how the backend reports it. */
sealed class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class InvalidCredentials : AuthException("Email or password is incorrect")
    class EmailAlreadyRegistered : AuthException("Email is already registered")
    class Network(cause: Throwable) : AuthException("Couldn't reach the server", cause)
    class Unexpected(cause: Throwable) : AuthException("Unexpected authentication failure", cause)
}
