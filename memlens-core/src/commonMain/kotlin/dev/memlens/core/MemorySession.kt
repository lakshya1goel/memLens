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

    companion object {
        fun of(
            snapshots: List<MemorySnapshot>,
            label: String? = null,
            id: String = newSessionId(),
            nowMillis: Long = currentTimeMillis()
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
