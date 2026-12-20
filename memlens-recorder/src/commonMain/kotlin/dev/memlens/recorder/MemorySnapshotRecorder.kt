package dev.memlens.recorder

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot

class MemorySnapshotRecorder(
    private val config: MemoryConfig
) {
    private val snapshots = ArrayDeque<MemorySnapshot>()
    private val lock = Lock()

    fun record(snapshot: MemorySnapshot) = lock.withLock {
        snapshots.addLast(snapshot)

        while (snapshots.size > config.maxSnapshots) {
            snapshots.removeFirst()
        }
    }

    fun getSnapshots(): List<MemorySnapshot> = lock.withLock {
        snapshots.toList()
    }

    fun clear() = lock.withLock {
        snapshots.clear()
    }
}
