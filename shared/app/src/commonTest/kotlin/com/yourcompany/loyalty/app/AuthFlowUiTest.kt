package com.yourcompany.loyalty.app

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.yourcompany.loyalty.app.di.appModules
import com.yourcompany.loyalty.app.navigation.LoyaltyNavHost
import com.yourcompany.loyalty.core.data.local.SecureStore
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.data.remote.MockAuthApi
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import org.koin.compose.KoinApplication
import org.koin.core.context.stopKoin
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Drives the real navigation, ViewModels, use cases and repositories; only the server and device storage are fake. */
@OptIn(ExperimentalTestApi::class)
class AuthFlowUiTest : UiTest() {
    private val store = InMemorySecureStore()

    /** KoinApplication reuses a running Koin, which would leak one test's session into the next. */
    @AfterTest
    fun tearDown() = stopKoin()

    private fun ComposeUiTest.launchApp() {
        val configuration = koinConfiguration {
            modules(appModules(TestBrand, ApiEnvironment.Debug) + module { single<SecureStore> { store } })
        }
        setContent {
            KoinApplication(configuration = configuration) {
                LoyaltyTheme(TestBrand) { LoyaltyNavHost(TestBrand.screens) }
            }
        }
    }

    @Test
    fun signingInOpensHomeAndSavesTheSession() = runComposeUiTest {
        launchApp()
        waitForText("Welcome back")

        type("Email", MockAuthApi.DEMO_EMAIL)
        type("Password", MockAuthApi.DEMO_PASSWORD)
        click("Sign in")

        waitForText("Your stamp card")
        assertNotNull(store.value)
    }

    @Test
    fun wrongPasswordStaysOnLoginWithAnError() = runComposeUiTest {
        launchApp()
        waitForText("Welcome back")

        type("Email", MockAuthApi.DEMO_EMAIL)
        type("Password", "wrong-password")
        click("Sign in")

        waitForText("That email or password isn't right.")
        onNodeWithText("Welcome back").assertExists()
        assertNull(store.value)
    }

    @Test
    fun registeringOpensHomeAndSavesTheSession() = runComposeUiTest {
        launchApp()
        waitForText("Welcome back")
        click("New here? Create an account")
        waitForText("Create your account")

        type("Name", "Amara")
        type("Email", "amara@example.com")
        type("Password", "password1")
        type("Confirm password", "password1")
        click("Create account")

        waitForText("Your stamp card")
        assertNotNull(store.value)
    }

    @Test
    fun registerCanGoBackToLogin() = runComposeUiTest {
        launchApp()
        waitForText("Welcome back")
        click("New here? Create an account")
        waitForText("Create your account")

        click("Already have an account? Sign in")

        waitForText("Welcome back")
        onNodeWithText("Create your account").assertDoesNotExist()
    }

    @Test
    fun savedSessionSkipsLogin() = runComposeUiTest {
        store.value = """{"accessToken":"abc","user":{"id":"1","name":"Amara","email":"amara@example.com"}}"""
        launchApp()

        waitForText("Your stamp card")
        onNodeWithText("Your stamp card").assertIsDisplayed()
        onNodeWithText("Email").assertDoesNotExist()
    }
}
