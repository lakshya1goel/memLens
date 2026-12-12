package dev.memlens.storage

import dev.memlens.core.MemorySession
import dev.memlens.core.MemorySnapshot
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal val sessionJson = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Serializable
internal data class SnapshotDto(
    val timestampMillis: Long,
    val javaHeapUsedBytes: Long,
    val javaHeapAllocatedBytes: Long,
    val javaHeapMaxBytes: Long,
    val totalPssBytes: Long
)

@Serializable
internal data class SessionDto(
    val id: String,
    val label: String? = null,
    val startedAtMillis: Long,
    val endedAtMillis: Long? = null,
    val snapshots: List<SnapshotDto> = emptyList()
)

internal fun MemorySnapshot.toDto() = SnapshotDto(
    timestampMillis = timestampMillis,
    javaHeapUsedBytes = javaHeapUsedBytes,
    javaHeapAllocatedBytes = javaHeapAllocatedBytes,
    javaHeapMaxBytes = javaHeapMaxBytes,
    totalPssBytes = totalPssBytes
)

internal fun SnapshotDto.toModel() = MemorySnapshot(
    timestampMillis = timestampMillis,
    javaHeapUsedBytes = javaHeapUsedBytes,
    javaHeapAllocatedBytes = javaHeapAllocatedBytes,
    javaHeapMaxBytes = javaHeapMaxBytes,
    totalPssBytes = totalPssBytes
)

internal fun MemorySession.toDto() = SessionDto(
    id = id,
    label = label,
    startedAtMillis = startedAtMillis,
    endedAtMillis = endedAtMillis,
    snapshots = snapshots.map { it.toDto() }
)

internal fun SessionDto.toModel() = MemorySession(
    id = id,
    label = label,
    startedAtMillis = startedAtMillis,
    endedAtMillis = endedAtMillis,
    snapshots = snapshots.map { it.toModel() }
)
