package dev.memlens.dashboard.presentation.viewmodel

import dev.memlens.core.MemorySnapshot

data class MemoryDashboardUiState(
    val latestSnapshot: MemorySnapshot? = null,
    val isMonitoring: Boolean = false
)