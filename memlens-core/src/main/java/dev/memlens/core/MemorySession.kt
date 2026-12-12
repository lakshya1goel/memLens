package dev.memlens.core

import java.util.UUID

data class MemorySession(
    val id: String,
    val label: String?,
    val startedAtMillis: Long,
    val endedAtMillis: Long?,
    val snapshots: List<MemorySnapshot>
) {
    val summary: SessionSummary
        get() = SessionSummary(
            id = id,
            label = label,
            startedAtMillis = startedAtMillis,
            endedAtMillis = endedAtMillis,
            snapshotCount = snapshots.size
        )

    companion object {
        fun of(
            snapshots: List<MemorySnapshot>,
            label: String? = null,
            id: String = UUID.randomUUID().toString(),
            nowMillis: Long = System.currentTimeMillis()
        ): MemorySession = MemorySession(
            id = id,
            label = label,
            startedAtMillis = snapshots.firstOrNull()?.timestampMillis ?: nowMillis,
            endedAtMillis = snapshots.lastOrNull()?.timestampMillis ?: nowMillis,
            snapshots = snapshots
        )
    }
}

data class SessionSummary(
    val id: String,
    val label: String?,
    val startedAtMillis: Long,
    val endedAtMillis: Long?,
    val snapshotCount: Int
)
