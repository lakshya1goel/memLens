package dev.memlens.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.memlens.domain.ObserveMemoryHistoryUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryDashboardViewModel @Inject constructor(
    private val observeMemoryHistory: ObserveMemoryHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryDashboardUiState())
    val uiState = _uiState.asStateFlow()

    private var monitoringJob: Job? = null
    private var isScreenStarted = false

    fun onScreenStarted() {
        isScreenStarted = true
        startMonitoring()
    }

    fun onScreenStopped() {
        isScreenStarted = false
        stopMonitoring()
    }

    fun toggleMonitoring() {
        val paused = !_uiState.value.isPaused
        _uiState.update { it.copy(isPaused = paused) }
        if (paused) stopMonitoring() else startMonitoring()
    }

    fun retry() {
        startMonitoring()
    }

    private fun startMonitoring() {
        if (!isScreenStarted || _uiState.value.isPaused || monitoringJob?.isActive == true) return
        _uiState.update { it.copy(errorMessage = null) }
        monitoringJob = viewModelScope.launch {
            try {
                observeMemoryHistory().collect { history ->
                    _uiState.update {
                        it.copy(
                            latestSnapshot = history.lastOrNull(),
                            history = history,
                            isMonitoring = true,
                            errorMessage = null
                        )
                    }
                }
                _uiState.update { it.copy(isMonitoring = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isMonitoring = false, errorMessage = "Couldn't read memory data. Try again.")
                }
            }
        }
    }

    private fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
        _uiState.update { it.copy(isMonitoring = false) }
    }
}
