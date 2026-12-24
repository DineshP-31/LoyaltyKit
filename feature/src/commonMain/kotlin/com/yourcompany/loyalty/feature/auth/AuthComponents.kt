package com.yourcompany.loyalty.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.component.BrandLogo
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyTextField
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import com.yourcompany.loyalty.core.domain.validation.AuthValidation
import com.yourcompany.loyalty.core.domain.validation.FieldError
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.auth_email
import com.yourcompany.loyalty.feature.resources.auth_error_email_registered
import com.yourcompany.loyalty.feature.resources.auth_error_invalid_credentials
import com.yourcompany.loyalty.feature.resources.auth_error_network
import com.yourcompany.loyalty.feature.resources.auth_error_unexpected
import com.yourcompany.loyalty.feature.resources.auth_field_invalid_email
import com.yourcompany.loyalty.feature.resources.auth_field_password_too_short
import com.yourcompany.loyalty.feature.resources.auth_field_passwords_do_not_match
import com.yourcompany.loyalty.feature.resources.auth_field_required
import com.yourcompany.loyalty.feature.resources.auth_hide_password
import com.yourcompany.loyalty.feature.resources.auth_show_password
import org.jetbrains.compose.resources.stringResource

/*
 * Building blocks of the Login and Register screens. Public so brand-specific layouts can reuse them.
 */

/** Logo, heading and a scrolling form that stays clear of the keyboard. */
@Composable
fun AuthScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LoyaltyTheme.spacing
    Box(
        modifier = modifier.fillMaxSize().background(LoyaltyTheme.colors.background).safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandLogo(size = 80.dp)
            Text(
                title,
                style = LoyaltyTheme.typography.headline,
                color = LoyaltyTheme.colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                subtitle,
                style = LoyaltyTheme.typography.body,
                color = LoyaltyTheme.colors.onSurfaceMuted,
                textAlign = TextAlign.Center,
            )
            content()
        }
    }
}

@Composable
fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    error: FieldError?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    LoyaltyTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.auth_email),
        contentType = ContentType.EmailAddress,
        error = error?.message(),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Next,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Password field with a show/hide toggle. Pass [onDone] when it's the last field in the form. */
@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    contentType: ContentType,
    error: FieldError?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onDone: (() -> Unit)? = null,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LoyaltyTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        contentType = contentType,
        error = error?.message(),
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(onDone = onDone?.let { { it() } }),
        trailingIcon = {
            TextButton(
                onClick = { visible = !visible },
                // Otherwise the keyboard's Next action lands here instead of on the next field.
                modifier = Modifier.focusProperties { canFocus = false },
            ) {
                Text(stringResource(if (visible) Res.string.auth_hide_password else Res.string.auth_show_password))
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun AuthErrorMessage(error: AuthError, modifier: Modifier = Modifier) {
    Text(
        stringResource(
            when (error) {
                AuthError.InvalidCredentials -> Res.string.auth_error_invalid_credentials
                AuthError.EmailAlreadyRegistered -> Res.string.auth_error_email_registered
                AuthError.Network -> Res.string.auth_error_network
                AuthError.Unexpected -> Res.string.auth_error_unexpected
            },
        ),
        style = LoyaltyTheme.typography.body,
        color = LoyaltyTheme.colors.error,
        textAlign = TextAlign.Center,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun FieldError.message(): String = when (this) {
    FieldError.Required -> stringResource(Res.string.auth_field_required)
    FieldError.InvalidEmail -> stringResource(Res.string.auth_field_invalid_email)
    FieldError.PasswordTooShort ->
        stringResource(Res.string.auth_field_password_too_short, AuthValidation.MIN_PASSWORD_LENGTH)
    FieldError.PasswordsDoNotMatch -> stringResource(Res.string.auth_field_passwords_do_not_match)
}
