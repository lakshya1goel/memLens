package dev.memlens.storage

import dev.memlens.core.MemorySession
import dev.memlens.core.MemorySnapshot
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionExporterTest {

    private val session = MemorySession(
        id = "a",
        label = "run",
        startedAtMillis = 10,
        endedAtMillis = 20,
        snapshots = listOf(
            MemorySnapshot(10, 1, 2, 100, 3),
            MemorySnapshot(20, 4, 5, 100, 6)
        )
    )

    @Test
    fun `csv has a header and one row per snapshot`() {
        val lines = SessionExporter.toCsv(session).trim().lines()

        assertEquals(3, lines.size)
        assertEquals(SessionExporter.CSV_HEADER, lines[0])
        assertEquals("10,1,2,100,3", lines[1])
        assertEquals("20,4,5,100,6", lines[2])
    }

    @Test
    fun `csv of an empty session is the header only`() {
        val lines = SessionExporter.toCsv(session.copy(snapshots = emptyList())).trim().lines()

        assertEquals(1, lines.size)
        assertEquals(SessionExporter.CSV_HEADER, lines[0])
    }

    @Test
    fun `json round-trips back to the same session`() {
        val restored = sessionJson.decodeFromString<SessionDto>(SessionExporter.toJson(session)).toModel()

        assertEquals(session, restored)
    }
}
