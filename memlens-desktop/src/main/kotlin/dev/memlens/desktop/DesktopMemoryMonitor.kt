package dev.memlens.desktop

import dev.memlens.core.MemorySnapshot
import java.io.File

class DesktopMemoryMonitor {
    fun capture(): MemorySnapshot {
        val runtime = Runtime.getRuntime()
        val total = runtime.totalMemory()
        val free = runtime.freeMemory()
        val max = runtime.maxMemory()
        return MemorySnapshot(
            timestampMillis = System.currentTimeMillis(),
            javaHeapUsedBytes = total - free,
            javaHeapAllocatedBytes = total,
            javaHeapMaxBytes = max,
            totalPssBytes = residentSetBytes() ?: total
        )
    }

    private fun residentSetBytes(): Long? {
        return try {
            val statusLine = File("/proc/self/status")
                .readLines()
                .firstOrNull { it.startsWith("VmRSS:") }
                ?: return null
            val kilobytes = statusLine
                .removePrefix("VmRSS:")
                .trim()
                .substringBefore(' ')
                .toLongOrNull()
                ?: return null
            kilobytes * 1024
        } catch (error: Exception) {
            null
        }
    }
}
