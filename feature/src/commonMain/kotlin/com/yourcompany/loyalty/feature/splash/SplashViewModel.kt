package com.yourcompany.loyalty.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.loyalty.core.domain.usecase.InitializeAppUseCase
import com.yourcompany.loyalty.core.domain.usecase.LaunchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class SplashViewModel(
    private val initializeApp: InitializeAppUseCase,
    private val minimumDisplayTime: Duration = 1.seconds,
) : ViewModel() {

    private val _state = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    private val _events = Channel<SplashEvent>(Channel.BUFFERED)
    val events: Flow<SplashEvent> = _events.receiveAsFlow()

    private var initJob: Job? = null

    init {
        initialize()
    }

    fun onAction(action: SplashAction) {
        when (action) {
            SplashAction.Retry -> initialize()
        }
    }

    private fun initialize() {
        if (initJob?.isActive == true) return
        _state.value = SplashUiState.Loading
        initJob = viewModelScope.launch {
            // Run the work and the minimum display time in parallel; finish when both are done.
            val result = coroutineScope {
                val minimumTime = launch { delay(minimumDisplayTime) }
                initializeApp().also { minimumTime.join() }
            }
            result
                .onSuccess { launchState ->
                    _state.value = SplashUiState.Content
                    _events.send(
                        when (launchState) {
                            LaunchState.SignedIn -> SplashEvent.NavigateToHome
                            LaunchState.SignedOut -> SplashEvent.NavigateToLogin
                        },
                    )
                }
                .onFailure { _state.value = SplashUiState.Error }
        }
    }
}
