package dev.memlens.monitor

import dev.memlens.core.MemorySnapshot

interface MemoryMonitor {
    fun captureSnapshot(): MemorySnapshot
}
