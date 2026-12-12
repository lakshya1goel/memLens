package dev.memlens

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySession
import dev.memlens.core.MemorySnapshot
import dev.memlens.domain.MemoryRepository
import java.util.UUID
import dev.memlens.monitor.AndroidMemoryMonitor
import dev.memlens.monitor.AndroidMemoryRepository
import dev.memlens.monitor.MemoryMonitor
import dev.memlens.recorder.MemorySnapshotRecorder
import kotlinx.coroutines.flow.Flow

interface MemLens {

    fun observeHistory(): Flow<List<MemorySnapshot>>

    fun observeSnapshots(): Flow<MemorySnapshot>

    fun currentHistory(): List<MemorySnapshot>

    fun captureNow(): MemorySnapshot

    fun snapshotSession(label: String? = null): MemorySession

    fun reset()

    companion object {
        fun create(config: MemoryConfig = MemoryConfig()): MemLens =
            create(config, AndroidMemoryMonitor())

        fun create(config: MemoryConfig, monitor: MemoryMonitor): MemLens {
            val recorder = MemorySnapshotRecorder(config)
            val repository = AndroidMemoryRepository(monitor, recorder, config)
            return DefaultMemLens(monitor, recorder, repository)
        }
    }
}

internal class DefaultMemLens(
    private val monitor: MemoryMonitor,
    private val recorder: MemorySnapshotRecorder,
    private val repository: MemoryRepository
) : MemLens {

    override fun observeHistory(): Flow<List<MemorySnapshot>> = repository.observeHistory()

    override fun observeSnapshots(): Flow<MemorySnapshot> = repository.observeSnapshots()

    override fun currentHistory(): List<MemorySnapshot> = recorder.getSnapshots()

    override fun captureNow(): MemorySnapshot =
        monitor.captureSnapshot().also { recorder.record(it) }

    override fun snapshotSession(label: String?): MemorySession {
        val snapshots = recorder.getSnapshots()
        val now = System.currentTimeMillis()
        return MemorySession(
            id = UUID.randomUUID().toString(),
            label = label,
            startedAtMillis = snapshots.firstOrNull()?.timestampMillis ?: now,
            endedAtMillis = snapshots.lastOrNull()?.timestampMillis ?: now,
            snapshots = snapshots
        )
    }

    override fun reset() = recorder.clear()
}
