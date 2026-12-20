package dev.memlens.desktop

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import dev.memlens.recorder.MemorySnapshotRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DesktopUiState(
    val latest: MemorySnapshot? = null,
    val history: List<MemorySnapshot> = emptyList()
)

class DesktopMemoryViewModel(
    private val monitor: DesktopMemoryMonitor = DesktopMemoryMonitor(),
    private val config: MemoryConfig = MemoryConfig()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val recorder = MemorySnapshotRecorder(config)

    private val _state = MutableStateFlow(DesktopUiState())
    val state: StateFlow<DesktopUiState> = _state.asStateFlow()

    fun start() {
        scope.launch {
            while (isActive) {
                val snapshot = monitor.capture()
                recorder.record(snapshot)
                _state.value = DesktopUiState(
                    latest = snapshot,
                    history = recorder.getSnapshots()
                )
                delay(config.samplingIntervalMillis)
            }
        }
    }

    fun stop() {
        scope.cancel()
    }
}
