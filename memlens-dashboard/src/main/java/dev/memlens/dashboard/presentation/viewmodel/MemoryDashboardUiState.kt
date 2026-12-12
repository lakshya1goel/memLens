package dev.memlens.dashboard.presentation.viewmodel

import dev.memlens.core.MemorySession
import dev.memlens.core.MemorySnapshot
import dev.memlens.core.SessionSummary

data class MemoryDashboardUiState(
    val latestSnapshot: MemorySnapshot? = null,
    val isMonitoring: Boolean = false,
    val isPaused: Boolean = false,
    val history: List<MemorySnapshot> = emptyList(),
    val errorMessage: String? = null,
    val savedSessions: List<SessionSummary> = emptyList(),
    val viewedSession: MemorySession? = null,
    val saveInProgress: Boolean = false
)
