package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GiftStage {
    CLOSED,
    OPENING,
    REVEALED,
}

data class BirthdayUiState(
    val stage: GiftStage = GiftStage.CLOSED,
    val confettiBurstId: Int = 0,
    val isMusicPlaying: Boolean = true,
)

class BirthdayViewModel(
    private val revealDelayMs: Long = 950L,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BirthdayUiState())
    val uiState: StateFlow<BirthdayUiState> = _uiState.asStateFlow()

    private var revealJob: Job? = null

    fun onBoxTapped() {
        if (_uiState.value.stage != GiftStage.CLOSED) return

        revealJob?.cancel()
        _uiState.update { current ->
            current.copy(
                stage = GiftStage.OPENING,
                confettiBurstId = current.confettiBurstId + 1,
            )
        }

        revealJob = viewModelScope.launch {
            delay(revealDelayMs)
            _uiState.update { current ->
                if (current.stage == GiftStage.OPENING) {
                    current.copy(stage = GiftStage.REVEALED)
                } else {
                    current
                }
            }
        }
    }

    fun onMoreConfetti() {
        _uiState.update { current ->
            current.copy(confettiBurstId = current.confettiBurstId + 1)
        }
    }

    fun onReplay() {
        revealJob?.cancel()
        _uiState.update { current ->
            current.copy(stage = GiftStage.CLOSED)
        }
    }

    fun onToggleMusic() {
        _uiState.update { current ->
            current.copy(isMusicPlaying = !current.isMusicPlaying)
        }
    }
}
