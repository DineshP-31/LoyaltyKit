package com.yourcompany.loyalty.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcompany.loyalty.core.designsystem.component.BrandLogo
import com.yourcompany.loyalty.core.designsystem.component.ErrorState
import com.yourcompany.loyalty.core.designsystem.component.LoadingState
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyButton
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import com.yourcompany.loyalty.feature.resources.Res
import com.yourcompany.loyalty.feature.resources.home_error
import com.yourcompany.loyalty.feature.resources.home_greeting
import com.yourcompany.loyalty.feature.resources.home_logo_description
import com.yourcompany.loyalty.feature.resources.home_refresh_error
import com.yourcompany.loyalty.feature.resources.home_retry
import com.yourcompany.loyalty.feature.resources.home_show_qr
import com.yourcompany.loyalty.feature.resources.home_welcome
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Connects [HomeViewModel] to a stateless home [screen]. Brands can swap [screen] for their own.
 */
@Composable
fun HomeRoute(
    screen: @Composable (state: HomeUiState, onAction: (HomeAction) -> Unit) -> Unit =
        { state, onAction -> HomeScreen(state, onAction) },
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    screen(state, viewModel::onAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = LoyaltyTheme.colors.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    BrandLogo(
                        contentDescription = (state as? HomeUiState.Content)
                            ?.let { stringResource(Res.string.home_logo_description, it.brandName) },
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LoyaltyTheme.colors.background),
            )
        },
    ) { padding ->
        val contentModifier = Modifier.fillMaxSize().padding(padding)
        when (state) {
            HomeUiState.Loading -> LoadingState(contentModifier)
            HomeUiState.Error -> ErrorState(
                message = stringResource(Res.string.home_error),
                retryLabel = stringResource(Res.string.home_retry),
                onRetry = { onAction(HomeAction.Retry) },
                modifier = contentModifier,
            )
            is HomeUiState.Content -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onAction(HomeAction.Refresh) },
                modifier = contentModifier,
            ) {
                HomeContent(state, onAction)
            }
        }
    }
}

@Composable
private fun HomeContent(state: HomeUiState.Content, onAction: (HomeAction) -> Unit) {
    val spacing = LoyaltyTheme.spacing
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.sm),
    ) {
        Column {
            Text(
                stringResource(Res.string.home_greeting, state.card.customerName),
                style = LoyaltyTheme.typography.headline,
                color = LoyaltyTheme.colors.onSurface,
            )
            Text(
                stringResource(Res.string.home_welcome, state.brandName),
                style = LoyaltyTheme.typography.body,
                color = LoyaltyTheme.colors.onSurfaceMuted,
            )
        }
        if (state.refreshFailed) {
            Text(
                stringResource(Res.string.home_refresh_error),
                style = LoyaltyTheme.typography.caption,
                color = LoyaltyTheme.colors.error,
            )
        }
        LoyaltyCardSection(state, Modifier.fillMaxWidth())
        if (state.isRewardReady) RewardAvailableBanner()
        LoyaltyButton(
            text = stringResource(Res.string.home_show_qr),
            onClick = { onAction(HomeAction.ShowQrCode) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
