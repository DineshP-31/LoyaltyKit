package com.yourcompany.loyalty.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    contentDescription: String? = null,
) {
    Image(
        painter = LoyaltyTheme.assets.logo,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
    )
}
