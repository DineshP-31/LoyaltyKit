package com.yourcompany.loyalty.core.domain

import com.yourcompany.loyalty.core.domain.validation.AuthValidation
import com.yourcompany.loyalty.core.domain.validation.FieldError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthValidationTest {

    @Test
    fun email() {
        assertEquals(FieldError.Required, AuthValidation.email("  "))
        listOf("amara", "amara@", "@example.com", "a b@example.com", "amara@example", "a@b@example.com", "a@example..com")
            .forEach { assertEquals(FieldError.InvalidEmail, AuthValidation.email(it), it) }
        listOf("amara@example.com", " amara@example.com ", "a.b+tag@mail.example.co.uk")
            .forEach { assertNull(AuthValidation.email(it), it) }
    }

    @Test
    fun newPassword() {
        assertEquals(FieldError.Required, AuthValidation.newPassword(""))
        assertEquals(FieldError.PasswordTooShort, AuthValidation.newPassword("1234567"))
        assertNull(AuthValidation.newPassword("12345678"))
    }

    @Test
    fun passwordConfirmation() {
        assertEquals(FieldError.Required, AuthValidation.passwordConfirmation("12345678", ""))
        assertEquals(FieldError.PasswordsDoNotMatch, AuthValidation.passwordConfirmation("12345678", "12345679"))
        assertNull(AuthValidation.passwordConfirmation("12345678", "12345678"))
    }
}
