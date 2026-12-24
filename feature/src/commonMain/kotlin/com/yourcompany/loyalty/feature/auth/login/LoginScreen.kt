package com.yourcompany.loyalty.feature.auth.login

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyButton
import com.yourcompany.loyalty.core.designsystem.util.ObserveAsEvents
import com.yourcompany.loyalty.feature.auth.AuthErrorMessage
import com.yourcompany.loyalty.feature.auth.AuthScaffold
import com.yourcompany.loyalty.feature.auth.EmailField
import com.yourcompany.loyalty.feature.auth.PasswordField
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.auth_password
import com.yourcompany.loyalty.feature.resources.login_create_account
import com.yourcompany.loyalty.feature.resources.login_submit
import com.yourcompany.loyalty.feature.resources.login_submitting
import com.yourcompany.loyalty.feature.resources.login_subtitle
import com.yourcompany.loyalty.feature.resources.login_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Connects [LoginViewModel] to a stateless login [screen]. Brands can swap [screen] for their own.
 */
@Composable
fun LoginRoute(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    screen: @Composable (state: LoginUiState, onAction: (LoginAction) -> Unit) -> Unit =
        { state, onAction -> LoginScreen(state, onAction) },
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            LoginEvent.NavigateToHome -> onNavigateToHome()
            LoginEvent.NavigateToRegister -> onNavigateToRegister()
        }
    }
    screen(state, viewModel::onAction)
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScaffold(
        title = stringResource(Res.string.login_title),
        subtitle = stringResource(Res.string.login_subtitle, state.brandName),
        modifier = modifier,
    ) {
        EmailField(
            value = state.email,
            onValueChange = { onAction(LoginAction.EmailChanged(it)) },
            error = state.emailError,
            enabled = !state.isSubmitting,
        )
        PasswordField(
            value = state.password,
            onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
            label = stringResource(Res.string.auth_password),
            contentType = ContentType.Password,
            error = state.passwordError,
            enabled = !state.isSubmitting,
            onDone = { onAction(LoginAction.Submit) },
        )
        state.error?.let { AuthErrorMessage(it) }
        LoyaltyButton(
            text = stringResource(if (state.isSubmitting) Res.string.login_submitting else Res.string.login_submit),
            onClick = { onAction(LoginAction.Submit) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = { onAction(LoginAction.CreateAccount) }, enabled = !state.isSubmitting) {
            Text(stringResource(Res.string.login_create_account))
        }
    }
}
