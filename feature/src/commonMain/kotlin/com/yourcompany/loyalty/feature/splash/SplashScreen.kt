package com.yourcompany.loyalty.feature.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.designsystem.component.BrandLogo
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyButton
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import com.yourcompany.loyalty.core.designsystem.util.ObserveAsEvents
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.splash_error
import com.yourcompany.loyalty.feature.resources.splash_logo_description
import com.yourcompany.loyalty.feature.resources.splash_retry
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Connects [SplashViewModel] to a stateless splash [screen]. Brands can swap [screen] for their own.
 */
@Composable
fun SplashRoute(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    screen: @Composable (state: SplashUiState, onAction: (SplashAction) -> Unit) -> Unit =
        { state, onAction -> SplashScreen(state, onAction) },
    viewModel: SplashViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SplashEvent.NavigateToHome -> onNavigateToHome()
            SplashEvent.NavigateToLogin -> onNavigateToLogin()
        }
    }
    screen(state, viewModel::onAction)
}

@Composable
fun SplashScreen(
    state: SplashUiState,
    onAction: (SplashAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Entrance: fade + gentle scale up. Then a slow "breathing" pulse while we wait.
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing)) }
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (state is SplashUiState.Loading) 1.04f else 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseScale",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoyaltyTheme.colors.background)
            .safeDrawingPadding()
            .padding(LoyaltyTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(LoyaltyTheme.spacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandLogo(
            size = 128.dp,
            contentDescription = stringResource(Res.string.splash_logo_description),
            modifier = Modifier.graphicsLayer {
                alpha = entrance.value
                val scale = (0.85f + 0.15f * entrance.value) * pulse
                scaleX = scale
                scaleY = scale
            },
        )
        AnimatedVisibility(visible = state is SplashUiState.Error, enter = fadeIn(), exit = fadeOut()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(LoyaltyTheme.spacing.md),
            ) {
                Text(
                    stringResource(Res.string.splash_error),
                    style = LoyaltyTheme.typography.body,
                    color = LoyaltyTheme.colors.onSurface,
                    textAlign = TextAlign.Center,
                )
                LoyaltyButton(
                    text = stringResource(Res.string.splash_retry),
                    onClick = { onAction(SplashAction.Retry) },
                )
            }
        }
    }
}
