package com.example.memlens.demo

/** Only the sample app owns these arrays. No Activity or Context is retained. */
internal class MemoryAllocationDemo(
    maxHeapBytes: Long = Runtime.getRuntime().maxMemory(),
    private val availableBytes: () -> Long = {
        val runtime = Runtime.getRuntime()
        runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory())
    }
) {
    val chunkBytes = 1024 * 1024
    // At most 1/16 of the heap, capped at 16 MiB, rounded down to whole chunks.
    val limitBytes = (minOf(16L * chunkBytes, maxHeapBytes / 16) / chunkBytes * chunkBytes)
    private val reserveBytes = maxHeapBytes / 8
    private val chunks = mutableListOf<ByteArray>()
    private var closed = false

    val retainedBytes: Long
        @Synchronized get() = chunks.size.toLong() * chunkBytes

    @Synchronized
    fun allocate(): AllocationResult {
        if (closed) return AllocationResult.CLOSED
        if (retainedBytes + chunkBytes > limitBytes) return AllocationResult.LIMIT_REACHED
        if (availableBytes() < chunkBytes + reserveBytes) return AllocationResult.LOW_MEMORY
        return try {
            // Touch the pages so the demo does real work, not just a virtual reservation.
            chunks.add(ByteArray(chunkBytes).apply { fill(1) })
            AllocationResult.ALLOCATED
        } catch (_: OutOfMemoryError) {
            // Headroom can change after checking it. Keep the demo from deliberately
            // retrying an allocation under pressure; the UI exposes a release action.
            AllocationResult.LOW_MEMORY
        }
    }

    @Synchronized
    fun release() {
        chunks.clear() // Drop strong references. GC decides when to reclaim the arrays.
    }

    @Synchronized
    fun close() {
        closed = true
        release()
    }
}

internal enum class AllocationResult { ALLOCATED, LIMIT_REACHED, LOW_MEMORY, CLOSED }
