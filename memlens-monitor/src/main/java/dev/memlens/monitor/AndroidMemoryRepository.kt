package dev.memlens.monitor

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import dev.memlens.domain.MemoryRepository
import dev.memlens.recorder.MemorySnapshotRecorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class AndroidMemoryRepository(
    private val monitor: AndroidMemoryMonitor,
    private val recorder: MemorySnapshotRecorder,
    private val config: MemoryConfig
) : MemoryRepository {

    override fun observeSnapshots(): Flow<MemorySnapshot> = flow {
        while (true) {
            val snapshot = monitor.captureSnapshot()

            recorder.record(snapshot)
            emit(snapshot)

            delay(config.samplingIntervalMillis)
        }
    }.flowOn(Dispatchers.Default)

    // Reuse the recorder rather than maintaining a second, unbounded UI history.
    override fun observeHistory(): Flow<List<MemorySnapshot>> =
        observeSnapshots().map { recorder.getSnapshots() }
}
