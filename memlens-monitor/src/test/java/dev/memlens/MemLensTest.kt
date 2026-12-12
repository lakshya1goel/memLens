package dev.memlens

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import dev.memlens.monitor.MemoryMonitor
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicLong

private class FakeMemoryMonitor : MemoryMonitor {
    private val counter = AtomicLong(0)

    override fun captureSnapshot(): MemorySnapshot {
        val n = counter.getAndIncrement()
        return MemorySnapshot(
            timestampMillis = n,
            javaHeapUsedBytes = n,
            javaHeapAllocatedBytes = n,
            javaHeapMaxBytes = 100,
            totalPssBytes = n
        )
    }
}

class MemLensTest {

    @Test
    fun `captureNow returns a snapshot and records it in history`() {
        val memLens = MemLens.create(MemoryConfig(), FakeMemoryMonitor())

        assertTrue(memLens.currentHistory().isEmpty())

        val snapshot = memLens.captureNow()

        assertEquals(0L, snapshot.timestampMillis)
        assertEquals(listOf(snapshot), memLens.currentHistory())
    }

    @Test
    fun `reset clears recorded history`() {
        val memLens = MemLens.create(MemoryConfig(), FakeMemoryMonitor())
        memLens.captureNow()
        memLens.captureNow()
        assertEquals(2, memLens.currentHistory().size)

        memLens.reset()

        assertTrue(memLens.currentHistory().isEmpty())
    }

    @Test
    fun `observeHistory emits bounded oldest-first history as samples arrive`() = runTest {
        val config = MemoryConfig(samplingIntervalMillis = 1, maxSnapshots = 3)
        val memLens = MemLens.create(config, FakeMemoryMonitor())

        val emissions = memLens.observeHistory().take(5).toList()

        assertEquals(listOf(1, 2, 3, 3, 3), emissions.map { it.size })

        val last = emissions.last()
        assertEquals(listOf(2L, 3L, 4L), last.map { it.timestampMillis })
    }

    @Test
    fun `snapshotSession captures current history with derived bounds`() {
        val memLens = MemLens.create(MemoryConfig(), FakeMemoryMonitor())
        memLens.captureNow()
        memLens.captureNow()
        memLens.captureNow()

        val session = memLens.snapshotSession("run")

        assertEquals("run", session.label)
        assertEquals(3, session.snapshots.size)
        assertEquals(0L, session.startedAtMillis)
        assertEquals(2L, session.endedAtMillis)
        assertTrue(session.id.isNotBlank())
    }

    @Test
    fun `observeSnapshots emits each reading in order`() = runTest {
        val config = MemoryConfig(samplingIntervalMillis = 1, maxSnapshots = 10)
        val memLens = MemLens.create(config, FakeMemoryMonitor())

        val snapshots = memLens.observeSnapshots().take(3).toList()

        assertEquals(listOf(0L, 1L, 2L), snapshots.map { it.timestampMillis })
    }
}
