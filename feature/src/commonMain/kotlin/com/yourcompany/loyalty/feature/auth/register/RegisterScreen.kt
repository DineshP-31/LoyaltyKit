package com.yourcompany.loyalty.feature.auth.register

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyButton
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyTextField
import com.yourcompany.loyalty.core.designsystem.util.ObserveAsEvents
import com.yourcompany.loyalty.feature.auth.AuthErrorMessage
import com.yourcompany.loyalty.feature.auth.AuthScaffold
import com.yourcompany.loyalty.feature.auth.EmailField
import com.yourcompany.loyalty.feature.auth.PasswordField
import com.yourcompany.loyalty.feature.auth.message
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.auth_password
import com.yourcompany.loyalty.feature.resources.register_back_to_login
import com.yourcompany.loyalty.feature.resources.register_confirm_password
import com.yourcompany.loyalty.feature.resources.register_name
import com.yourcompany.loyalty.feature.resources.register_submit
import com.yourcompany.loyalty.feature.resources.register_submitting
import com.yourcompany.loyalty.feature.resources.register_subtitle
import com.yourcompany.loyalty.feature.resources.register_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Connects [RegisterViewModel] to a stateless register [screen]. Brands can swap [screen] for their own.
 */
@Composable
fun RegisterRoute(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    screen: @Composable (state: RegisterUiState, onAction: (RegisterAction) -> Unit) -> Unit =
        { state, onAction -> RegisterScreen(state, onAction) },
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            RegisterEvent.NavigateToHome -> onNavigateToHome()
            RegisterEvent.NavigateToLogin -> onNavigateToLogin()
        }
    }
    screen(state, viewModel::onAction)
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onAction: (RegisterAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !state.isSubmitting
    AuthScaffold(
        title = stringResource(Res.string.register_title),
        subtitle = stringResource(Res.string.register_subtitle, state.brandName),
        modifier = modifier,
    ) {
        LoyaltyTextField(
            value = state.name,
            onValueChange = { onAction(RegisterAction.NameChanged(it)) },
            label = stringResource(Res.string.register_name),
            contentType = ContentType.PersonFullName,
            error = state.nameError?.message(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        EmailField(
            value = state.email,
            onValueChange = { onAction(RegisterAction.EmailChanged(it)) },
            error = state.emailError,
            enabled = enabled,
        )
        PasswordField(
            value = state.password,
            onValueChange = { onAction(RegisterAction.PasswordChanged(it)) },
            label = stringResource(Res.string.auth_password),
            contentType = ContentType.NewPassword,
            error = state.passwordError,
            enabled = enabled,
        )
        PasswordField(
            value = state.confirmPassword,
            onValueChange = { onAction(RegisterAction.ConfirmPasswordChanged(it)) },
            label = stringResource(Res.string.register_confirm_password),
            contentType = ContentType.NewPassword,
            error = state.confirmPasswordError,
            enabled = enabled,
            onDone = { onAction(RegisterAction.Submit) },
        )
        state.error?.let { AuthErrorMessage(it) }
        LoyaltyButton(
            text = stringResource(if (enabled) Res.string.register_submit else Res.string.register_submitting),
            onClick = { onAction(RegisterAction.Submit) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = { onAction(RegisterAction.BackToLogin) }, enabled = enabled) {
            Text(stringResource(Res.string.register_back_to_login))
        }
    }
}
