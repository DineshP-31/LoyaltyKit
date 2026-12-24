package com.yourcompany.loyalty.brand.barber

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.brand.barber.resources.Res
import com.yourcompany.loyalty.brand.barber.resources.barber_error
import com.yourcompany.loyalty.brand.barber.resources.barber_next_free
import com.yourcompany.loyalty.brand.barber.resources.barber_retry
import com.yourcompany.loyalty.brand.barber.resources.barber_show_qr
import com.yourcompany.loyalty.brand.barber.resources.barber_to_go
import com.yourcompany.loyalty.brand.barber.resources.barber_visits_label
import com.yourcompany.loyalty.brand.barber.resources.barber_welcome
import com.yourcompany.loyalty.core.designsystem.component.BrandLogo
import com.yourcompany.loyalty.core.designsystem.component.ErrorState
import com.yourcompany.loyalty.core.designsystem.component.LoadingState
import com.yourcompany.loyalty.core.designsystem.component.LoyaltyButton
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.feature.home.HomeAction
import com.yourcompany.loyalty.feature.home.HomeUiState
import com.yourcompany.loyalty.feature.home.LoyaltyCardSection
import com.yourcompany.loyalty.feature.home.RewardAvailableBanner
import org.jetbrains.compose.resources.stringResource

/**
 * Sharp Cuts' own Home layout: no app bar, a poster-style header and a big visit counter.
 * Same state and actions as the default HomeScreen; only the layout differs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BarberHomeScreen(state: HomeUiState, onAction: (HomeAction) -> Unit) {
    val colors = LoyaltyTheme.colors
    val modifier = Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()
    when (state) {
        HomeUiState.Loading -> LoadingState(modifier)
        HomeUiState.Error -> ErrorState(
            message = stringResource(Res.string.barber_error).uppercase(),
            retryLabel = stringResource(Res.string.barber_retry),
            onRetry = { onAction(HomeAction.Retry) },
            modifier = modifier,
        )
        is HomeUiState.Content -> PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(HomeAction.Refresh) },
            modifier = modifier,
        ) {
            BarberHomeContent(state, onAction)
        }
    }
}

@Composable
private fun BarberHomeContent(state: HomeUiState.Content, onAction: (HomeAction) -> Unit) {
    val colors = LoyaltyTheme.colors
    val spacing = LoyaltyTheme.spacing
    val rule = state.card.rule as? LoyaltyRule.Visits

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        // Header: logo block + stacked uppercase name.
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandLogo(size = 56.dp, contentDescription = state.brandName)
            Spacer(Modifier.width(spacing.md))
            Column {
                Text(
                    stringResource(Res.string.barber_welcome).uppercase(),
                    style = LoyaltyTheme.typography.caption,
                    color = colors.onSurfaceMuted,
                )
                Text(
                    state.card.customerName.uppercase(),
                    style = LoyaltyTheme.typography.headline,
                    color = colors.onSurface,
                )
            }
        }

        // Big counter strip.
        if (rule != null) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth().background(colors.surfaceVariant).padding(spacing.md),
            ) {
                Text(
                    "${state.card.progress}/${rule.paidVisitsRequired}",
                    style = LoyaltyTheme.typography.display,
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(spacing.md))
                Column(Modifier.padding(bottom = spacing.sm)) {
                    Text(
                        stringResource(Res.string.barber_visits_label).uppercase(),
                        style = LoyaltyTheme.typography.label,
                        color = colors.onSurface,
                    )
                    val toGo = (rule.paidVisitsRequired - state.card.progress).coerceAtLeast(0)
                    Text(
                        (if (toGo == 0) stringResource(Res.string.barber_next_free)
                        else stringResource(Res.string.barber_to_go, toGo)).uppercase(),
                        style = LoyaltyTheme.typography.caption,
                        color = colors.onSurfaceMuted,
                    )
                }
            }
        }

        LoyaltyCardSection(state, Modifier.fillMaxWidth())
        if (state.isRewardReady) RewardAvailableBanner()
        Spacer(Modifier.height(spacing.xs))
        LoyaltyButton(
            text = stringResource(Res.string.barber_show_qr),
            onClick = { onAction(HomeAction.ShowQrCode) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
