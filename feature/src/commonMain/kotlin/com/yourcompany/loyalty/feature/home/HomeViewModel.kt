package com.yourcompany.loyalty.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.usecase.GetLoyaltyCardUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class HomeViewModel(
    private val getLoyaltyCard: GetLoyaltyCardUseCase,
    private val brandConfig: BrandConfig,
    private val clock: Clock = Clock.System,
) : ViewModel() {

    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(forceRefresh = false)
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Retry -> load(forceRefresh = true)
            HomeAction.Refresh -> refresh()
            HomeAction.ShowQrCode -> Unit // TODO: navigate to the QR code screen once it exists.
        }
    }

    private fun load(forceRefresh: Boolean) {
        loadJob?.cancel()
        _state.value = HomeUiState.Loading
        loadJob = viewModelScope.launch {
            _state.value = getLoyaltyCard(forceRefresh).fold(
                onSuccess = ::contentFor,
                onFailure = { HomeUiState.Error },
            )
        }
    }

    private fun refresh() {
        val current = _state.value as? HomeUiState.Content ?: return load(forceRefresh = true)
        if (current.isRefreshing) return
        _state.value = current.copy(isRefreshing = true, refreshFailed = false)
        loadJob = viewModelScope.launch {
            getLoyaltyCard(forceRefresh = true)
                .onSuccess { _state.value = contentFor(it) }
                .onFailure {
                    // Keep showing the card we have; just flag that it may be stale.
                    _state.update { state ->
                        (state as? HomeUiState.Content)?.copy(isRefreshing = false, refreshFailed = true) ?: state
                    }
                }
        }
    }

    private fun contentFor(card: LoyaltyCard) = HomeUiState.Content(
        brandName = brandConfig.displayName,
        card = card,
        daysUntilVisitsExpire = card.daysUntilVisitsExpire(clock.now()),
    )
}
