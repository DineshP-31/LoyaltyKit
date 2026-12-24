package com.yourcompany.loyalty.feature.home

import com.yourcompany.loyalty.core.domain.model.LoyaltyCard

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val brandName: String,
        val card: LoyaltyCard,
        /** Only for the Visits rule: days until the current visits expire. */
        val daysUntilVisitsExpire: Int?,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
    ) : HomeUiState {
        val isRewardReady: Boolean get() = card.isRewardReady
    }

    data object Error : HomeUiState
}

sealed interface HomeAction {
    data object Refresh : HomeAction
    data object Retry : HomeAction
    /** Placeholder: the QR screen doesn't exist yet. */
    data object ShowQrCode : HomeAction
}
