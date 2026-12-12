package dev.memlens.monitor

import android.os.Debug
import dev.memlens.core.MemorySnapshot

class AndroidMemoryMonitor : MemoryMonitor {

    override fun captureSnapshot(): MemorySnapshot {

        val runtime = Runtime.getRuntime()

        val usedHeap = runtime.totalMemory() - runtime.freeMemory()

        val allocatedHeap = runtime.totalMemory()

        val maxHeap = runtime.maxMemory()

        val memoryInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(memoryInfo)

        val totalPss = memoryInfo.totalPss.toLong() * 1024

        return MemorySnapshot(
            timestampMillis = System.currentTimeMillis(),
            javaHeapUsedBytes = usedHeap,
            javaHeapAllocatedBytes = allocatedHeap,
            javaHeapMaxBytes = maxHeap,
            totalPssBytes = totalPss
        )
    }
}