package com.yourcompany.loyalty.core.domain.validation

enum class FieldError { Required, InvalidEmail, PasswordTooShort, PasswordsDoNotMatch }

/** Form rules for signing in and registering. Each function returns null when the value is valid. */
object AuthValidation {
    const val MIN_PASSWORD_LENGTH = 8

    // Deliberately loose: only the server can tell whether an address really exists.
    private val emailPattern = Regex("""[^\s@]+@[^\s@.]+(\.[^\s@.]+)+""")

    fun required(value: String): FieldError? = if (value.isBlank()) FieldError.Required else null

    fun email(value: String): FieldError? = required(value)
        ?: if (emailPattern.matches(value.trim())) null else FieldError.InvalidEmail

    fun newPassword(value: String): FieldError? = required(value)
        ?: if (value.length < MIN_PASSWORD_LENGTH) FieldError.PasswordTooShort else null

    fun passwordConfirmation(password: String, confirmation: String): FieldError? = required(confirmation)
        ?: if (confirmation != password) FieldError.PasswordsDoNotMatch else null
}
