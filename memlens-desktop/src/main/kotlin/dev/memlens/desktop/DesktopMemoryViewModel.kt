package dev.memlens.desktop

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import dev.memlens.protocol.MemLensWire
import dev.memlens.recorder.MemorySnapshotRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException

enum class MonitorMode { Device, SelfProcess }

data class DesktopUiState(
    val mode: MonitorMode = MonitorMode.Device,
    val port: Int = MemLensWire.DEFAULT_PORT,
    val connection: ConnectionState = ConnectionState.ResolvingAdb,
    val devices: List<String> = emptyList(),
    val selectedSerial: String? = null,
    val latest: MemorySnapshot? = null,
    val history: List<MemorySnapshot> = emptyList()
)

class DesktopMemoryViewModel(
    private val adb: AdbBridge = AdbBridge(),
    private val selfMonitor: DesktopMemoryMonitor = DesktopMemoryMonitor(),
    private val config: MemoryConfig = MemoryConfig(),
    initialMode: MonitorMode = MonitorMode.Device,
    initialPort: Int = MemLensWire.DEFAULT_PORT
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val recorder = MemorySnapshotRecorder(config)

    private val _state = MutableStateFlow(DesktopUiState(mode = initialMode, port = initialPort))
    val state: StateFlow<DesktopUiState> = _state.asStateFlow()

    @Volatile
    private var mode = initialMode

    @Volatile
    private var port = initialPort

    @Volatile
    private var selectedSerial: String? = null

    private var runnerJob: Job? = null
    private var streamJob: Job? = null

    fun start() {
        restart()
    }

    fun stop() {
        scope.cancel()
    }

    fun setMode(newMode: MonitorMode) {
        if (newMode == mode) return
        mode = newMode
        recorder.clear()
        update { it.copy(mode = newMode, latest = null, history = emptyList(), devices = emptyList()) }
        restart()
    }

    fun setPort(newPort: Int) {
        if (newPort == port || newPort !in 1..65535) return
        port = newPort
        update { it.copy(port = newPort) }
        if (mode == MonitorMode.Device) restart()
    }

    fun selectDevice(serial: String) {
        if (serial == selectedSerial) return
        selectedSerial = serial
        update { it.copy(selectedSerial = serial) }
        streamJob?.cancel()
    }

    private fun restart() {
        runnerJob?.cancel()
        runnerJob = scope.launch {
            when (mode) {
                MonitorMode.SelfProcess -> selfLoop()
                MonitorMode.Device -> deviceLoop()
            }
        }
    }

    private suspend fun selfLoop() {
        while (currentCoroutineContext().isActive) {
            val snapshot = selfMonitor.capture()
            recorder.record(snapshot)
            update {
                it.copy(
                    connection = ConnectionState.LocalProcess,
                    latest = snapshot,
                    history = recorder.getSnapshots()
                )
            }
            delay(config.samplingIntervalMillis)
        }
    }

    private suspend fun deviceLoop() {
        while (currentCoroutineContext().isActive) {
            update { it.copy(connection = ConnectionState.ResolvingAdb) }
            val adbPath = adb.resolveAdb()
            if (adbPath == null) {
                update { it.copy(connection = ConnectionState.AdbNotFound) }
                delay(RETRY_MILLIS)
                continue
            }

            val devices = adb.listDevices(adbPath)
            update { it.copy(devices = devices) }
            if (devices.isEmpty()) {
                selectedSerial = null
                update { it.copy(connection = ConnectionState.NoDevices, selectedSerial = null) }
                delay(RETRY_MILLIS)
                continue
            }

            val serial = selectedSerial?.takeIf { it in devices } ?: devices.first()
            selectedSerial = serial
            update { it.copy(selectedSerial = serial, connection = ConnectionState.Connecting(serial)) }

            if (!adb.forward(adbPath, serial, port, port)) {
                update { it.copy(connection = ConnectionState.Waiting(serial, "adb forward failed")) }
                delay(RETRY_MILLIS)
                continue
            }

            streamOnce(serial)
            delay(RETRY_MILLIS)
        }
    }

    private suspend fun streamOnce(serial: String) {
        val job = scope.launch {
            try {
                SocketSnapshotSource(port = port).snapshots().collect { snapshot ->
                    recorder.record(snapshot)
                    update {
                        it.copy(
                            connection = ConnectionState.Connected(serial),
                            latest = snapshot,
                            history = recorder.getSnapshots()
                        )
                    }
                }
                update { it.copy(connection = ConnectionState.Waiting(serial, "waiting for app")) }
            } catch (e: IOException) {
                update { it.copy(connection = ConnectionState.Waiting(serial, "waiting for app")) }
            }
        }
        streamJob = job
        job.join()
    }

    private inline fun update(block: (DesktopUiState) -> DesktopUiState) {
        _state.value = block(_state.value)
    }

    private companion object {
        const val RETRY_MILLIS = 1500L
    }
}
