package dev.memlens.recorder

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorySnapshotRecorderTest {
    @Test
    fun historyEvictsOldestSamplesAndPreviouslyReturnedListsStayUnchanged() {
        val recorder = MemorySnapshotRecorder(MemoryConfig(maxSnapshots = 3))
        recorder.record(snapshot(1))
        val firstHistory = recorder.getSnapshots()
        (2L..5L).forEach { recorder.record(snapshot(it)) }
        assertEquals(listOf(3L, 4L, 5L), recorder.getSnapshots().map { it.timestampMillis })
        assertEquals(listOf(1L), firstHistory.map { it.timestampMillis })
        recorder.clear()
        assertTrue(recorder.getSnapshots().isEmpty())
        assertEquals(1, firstHistory.size)
    }

    private fun snapshot(time: Long) = MemorySnapshot(time, 1, 2, 3, 4)
}
