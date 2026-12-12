package dev.memlens.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.memlens.core.MemorySession
import dev.memlens.domain.ObserveMemoryHistoryUseCase
import dev.memlens.storage.SessionExporter
import dev.memlens.storage.SessionStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryDashboardViewModel @Inject constructor(
    private val observeMemoryHistory: ObserveMemoryHistoryUseCase,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryDashboardUiState())
    val uiState = _uiState.asStateFlow()

    private var monitoringJob: Job? = null
    private var isScreenStarted = false

    init {
        refreshSessions()
    }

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

    fun saveCurrentSession(label: String?) {
        val snapshots = _uiState.value.history
        if (snapshots.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(saveInProgress = true) }
            runCatching {
                sessionStore.save(MemorySession.of(snapshots, label?.takeIf { l -> l.isNotBlank() }))
            }
            _uiState.update { it.copy(saveInProgress = false) }
            refreshSessions()
        }
    }

    fun refreshSessions() {
        viewModelScope.launch {
            val sessions = runCatching { sessionStore.list() }.getOrDefault(emptyList())
            _uiState.update { it.copy(savedSessions = sessions) }
        }
    }

    fun openSession(id: String) {
        viewModelScope.launch {
            val session = runCatching { sessionStore.load(id) }.getOrNull()
            _uiState.update { it.copy(viewedSession = session) }
        }
    }

    fun backToLive() {
        _uiState.update { it.copy(viewedSession = null) }
    }

    fun deleteSession(id: String) {
        viewModelScope.launch {
            runCatching { sessionStore.delete(id) }
            _uiState.update {
                if (it.viewedSession?.id == id) it.copy(viewedSession = null) else it
            }
            refreshSessions()
        }
    }

    fun exportSession(id: String, asCsv: Boolean, onReady: (String, String) -> Unit) {
        viewModelScope.launch {
            val session = runCatching { sessionStore.load(id) }.getOrNull() ?: return@launch
            val text = if (asCsv) SessionExporter.toCsv(session) else SessionExporter.toJson(session)
            val extension = if (asCsv) "csv" else "json"
            val base = (session.label ?: "session").replace(Regex("[^A-Za-z0-9-_]"), "_")
            onReady("$base-${session.id.take(8)}.$extension", text)
        }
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
