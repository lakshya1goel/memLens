package dev.memlens.protocol

import dev.memlens.core.MemorySnapshot
import kotlinx.serialization.Serializable

@Serializable
data class WireSnapshot(
    val timestampMillis: Long,
    val javaHeapUsedBytes: Long,
    val javaHeapAllocatedBytes: Long,
    val javaHeapMaxBytes: Long,
    val totalPssBytes: Long
)

fun MemorySnapshot.toWire(): WireSnapshot =
    WireSnapshot(
        timestampMillis = timestampMillis,
        javaHeapUsedBytes = javaHeapUsedBytes,
        javaHeapAllocatedBytes = javaHeapAllocatedBytes,
        javaHeapMaxBytes = javaHeapMaxBytes,
        totalPssBytes = totalPssBytes
    )

fun WireSnapshot.toSnapshot(): MemorySnapshot =
    MemorySnapshot(
        timestampMillis = timestampMillis,
        javaHeapUsedBytes = javaHeapUsedBytes,
        javaHeapAllocatedBytes = javaHeapAllocatedBytes,
        javaHeapMaxBytes = javaHeapMaxBytes,
        totalPssBytes = totalPssBytes
    )
