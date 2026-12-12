package dev.memlens.storage

import dev.memlens.core.MemorySession
import kotlinx.serialization.encodeToString

object SessionExporter {

    const val CSV_HEADER =
        "timestampMillis,javaHeapUsedBytes,javaHeapAllocatedBytes,javaHeapMaxBytes,totalPssBytes"

    fun toJson(session: MemorySession): String =
        sessionJson.encodeToString(session.toDto())

    fun toCsv(session: MemorySession): String = buildString {
        appendLine(CSV_HEADER)
        session.snapshots.forEach { s ->
            append(s.timestampMillis).append(',')
            append(s.javaHeapUsedBytes).append(',')
            append(s.javaHeapAllocatedBytes).append(',')
            append(s.javaHeapMaxBytes).append(',')
            append(s.totalPssBytes).append('\n')
        }
    }
}
