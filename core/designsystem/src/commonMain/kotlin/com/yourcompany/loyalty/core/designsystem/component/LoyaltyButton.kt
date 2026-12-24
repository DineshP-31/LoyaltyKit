package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

/** The brand's primary call to action. Shape, casing and size come from the brand's tokens. */
@Composable
fun LoyaltyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val style = LoyaltyTheme.components.primaryButton
    val colors = LoyaltyTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = style.height),
        shape = LoyaltyTheme.shapes.button,
        contentPadding = style.contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceVariant,
            disabledContentColor = colors.onSurfaceMuted,
        ),
    ) {
        Text(
            text = if (style.uppercase) text.uppercase() else text,
            style = LoyaltyTheme.typography.label.copy(letterSpacing = style.letterSpacing),
        )
    }
}
