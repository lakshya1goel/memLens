package dev.memlens.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.memlens.domain.ObserveMemorySnapshotsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryDashboardViewModel @Inject constructor(
    private val observeMemorySnapshots: ObserveMemorySnapshotsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryDashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        viewModelScope.launch {
            observeMemorySnapshots()
                .onStart {
                    _uiState.value = _uiState.value.copy(
                        isMonitoring = true
                    )
                }
                .catch {
                    _uiState.value = _uiState.value.copy(
                        isMonitoring = false
                    )
                }
                .collect { snapshot ->
                    _uiState.value = _uiState.value.copy(
                        latestSnapshot = snapshot,
                        isMonitoring = true
                    )
                }
        }
    }
}