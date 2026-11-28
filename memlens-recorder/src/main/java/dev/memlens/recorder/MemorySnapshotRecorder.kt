package dev.memlens.recorder

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import java.util.ArrayDeque

class MemorySnapshotRecorder(
    private val config: MemoryConfig
) {
    private val snapshots = ArrayDeque<MemorySnapshot>()

    @Synchronized
    fun record(snapshot: MemorySnapshot) {
        snapshots.addLast(snapshot)

        while (snapshots.size > config.maxSnapshots) {
            snapshots.removeFirst()
        }
    }

    @Synchronized
    fun getSnapshots(): List<MemorySnapshot> {
        return snapshots.toList()
    }

    @Synchronized
    fun clear() {
        snapshots.clear()
    }
}