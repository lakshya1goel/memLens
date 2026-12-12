package dev.memlens.core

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
}

data class SessionSummary(
    val id: String,
    val label: String?,
    val startedAtMillis: Long,
    val endedAtMillis: Long?,
    val snapshotCount: Int
)
