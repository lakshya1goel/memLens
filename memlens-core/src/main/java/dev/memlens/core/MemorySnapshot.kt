package dev.memlens.core

data class MemorySnapshot(
    val timestampMillis: Long,
    val javaHeapUsedBytes: Long,
    val javaHeapAllocatedBytes: Long,
    val javaHeapMaxBytes: Long,
    val totalPssBytes: Long
)