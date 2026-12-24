package com.yourcompany.loyalty.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import com.yourcompany.loyalty.core.domain.validation.FieldError
import com.yourcompany.loyalty.feature.auth.AuthError
import com.yourcompany.loyalty.feature.auth.login.LoginAction
import com.yourcompany.loyalty.feature.auth.login.LoginScreen
import com.yourcompany.loyalty.feature.auth.login.LoginUiState
import com.yourcompany.loyalty.feature.auth.register.RegisterAction
import com.yourcompany.loyalty.feature.auth.register.RegisterScreen
import com.yourcompany.loyalty.feature.auth.register.RegisterUiState
import kotlin.test.Test
import kotlin.test.assertEquals

/** The stateless screens on their own: what each state shows and which actions they send. */
@OptIn(ExperimentalTestApi::class)
class AuthScreensUiTest : UiTest() {

    @Test
    fun loginSendsAnActionForEveryInput() = runComposeUiTest {
        val actions = mutableListOf<LoginAction>()
        var state by mutableStateOf(LoginUiState("Test Brand"))
        setContent {
            LoyaltyTheme(TestBrand) {
                LoginScreen(state, onAction = { action ->
                    actions += action
                    // Text fields need their value back, as the ViewModel would do.
                    if (action is LoginAction.EmailChanged) state = state.copy(email = action.value)
                    if (action is LoginAction.PasswordChanged) state = state.copy(password = action.value)
                })
            }
        }

        type("Email", "a")
        type("Password", "b")
        onNodeWithText("Password").performImeAction()
        click("Sign in")
        click("New here? Create an account")

        assertEquals(
            listOf(
                LoginAction.EmailChanged("a"),
                LoginAction.PasswordChanged("b"),
                LoginAction.Submit,
                LoginAction.Submit,
                LoginAction.CreateAccount,
            ),
            actions,
        )
    }

    @Test
    fun loginIsDisabledWhileSubmitting() = runComposeUiTest {
        setContent {
            LoyaltyTheme(TestBrand) { LoginScreen(LoginUiState("Test Brand", isSubmitting = true), onAction = {}) }
        }

        listOf("Signing in…", "Email", "Password", "New here? Create an account")
            .forEach { onNodeWithText(it).assertIsNotEnabled() }
    }

    @Test
    fun loginExplainsEveryFailure() = runComposeUiTest {
        val messages = mapOf(
            AuthError.InvalidCredentials to "That email or password isn't right.",
            AuthError.EmailAlreadyRegistered to "That email already has an account. Sign in instead.",
            AuthError.Network to "We couldn't connect. Check your connection and try again.",
            AuthError.Unexpected to "Something went wrong. Please try again.",
        )
        assertEquals(AuthError.entries.toSet(), messages.keys)
        var state by mutableStateOf(LoginUiState("Test Brand"))
        setContent { LoyaltyTheme(TestBrand) { LoginScreen(state, onAction = {}) } }

        messages.forEach { (error, message) ->
            state = state.copy(error = error)
            waitForIdle()
            onNodeWithText(message).assertExists()
        }
    }

    @Test
    fun registerShowsEachFieldsError() = runComposeUiTest {
        val state = RegisterUiState(
            brandName = "Test Brand",
            nameError = FieldError.Required,
            emailError = FieldError.InvalidEmail,
            passwordError = FieldError.PasswordTooShort,
            confirmPasswordError = FieldError.PasswordsDoNotMatch,
        )
        setContent { LoyaltyTheme(TestBrand) { RegisterScreen(state, onAction = {}) } }

        onNodeWithText("Name").assertTextContains("This field is required.")
        onNodeWithText("Email").assertTextContains("Enter a valid email address.")
        onNodeWithText("Password").assertTextContains("Use at least 8 characters.")
        onNodeWithText("Confirm password").assertTextContains("Passwords don't match.")
    }

    /** Regression test: Next on Password used to focus the Show button. */
    @Test
    fun keyboardNextMovesThroughTheRegisterFields() = runComposeUiTest {
        val actions = mutableListOf<RegisterAction>()
        setContent { LoyaltyTheme(TestBrand) { RegisterScreen(RegisterUiState("Test Brand"), actions::add) } }

        listOf("Name", "Email", "Password", "Confirm password").zipWithNext { current, next ->
            onNodeWithText(current).performScrollTo().performImeAction()
            waitForIdle()
            onNodeWithText(next).assertIsFocused()
        }
        onNodeWithText("Confirm password").performImeAction()

        assertEquals(listOf<RegisterAction>(RegisterAction.Submit), actions)
    }

    @Test
    fun showTogglesPasswordVisibility() = runComposeUiTest {
        setContent {
            LoyaltyTheme(TestBrand) { LoginScreen(LoginUiState("Test Brand", password = "secret"), onAction = {}) }
        }
        // What's drawn, as opposed to the field's real value, which is always in the semantics tree.
        fun assertDisplays(text: String) = onNodeWithText("Password")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text)))
        assertDisplays("••••••")

        click("Show")
        assertDisplays("secret")

        click("Hide")
        assertDisplays("••••••")
    }
}
