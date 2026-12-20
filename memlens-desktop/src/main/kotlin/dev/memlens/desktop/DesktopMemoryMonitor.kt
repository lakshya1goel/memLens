package dev.memlens.desktop

import dev.memlens.core.MemorySnapshot
import java.io.File
import java.io.IOException

class DesktopMemoryMonitor {

    fun capture(): MemorySnapshot {
        val runtime = Runtime.getRuntime()
        val max = runtime.maxMemory()
        val allocated = runtime.totalMemory()
        val used = allocated - runtime.freeMemory()
        val rss = residentSetBytes() ?: allocated
        return MemorySnapshot(
            timestampMillis = System.currentTimeMillis(),
            javaHeapUsedBytes = used,
            javaHeapAllocatedBytes = allocated,
            javaHeapMaxBytes = max,
            totalPssBytes = rss
        )
    }

    private fun residentSetBytes(): Long? = try {
        File("/proc/self/status").useLines { lines ->
            lines.firstOrNull { it.startsWith("VmRSS:") }
                ?.let { Regex("(\\d+)").find(it)?.value?.toLong()?.times(1024) }
        }
    } catch (e: IOException) {
        null
    }
}
