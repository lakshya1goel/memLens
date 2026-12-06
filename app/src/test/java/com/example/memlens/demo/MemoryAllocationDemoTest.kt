package com.example.memlens.demo

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryAllocationDemoTest {
    private val mib = 1024L * 1024

    @Test
    fun allocationsAreCappedAndReleasingAllowsAnotherExperiment() {
        val demo = MemoryAllocationDemo(maxHeapBytes = 32 * mib, availableBytes = { 32 * mib })
        assertEquals(2 * mib, demo.limitBytes)
        repeat(2) { assertEquals(AllocationResult.ALLOCATED, demo.allocate()) }
        assertEquals(AllocationResult.LIMIT_REACHED, demo.allocate())
        assertEquals(2 * mib, demo.retainedBytes)
        demo.release()
        assertEquals(0L, demo.retainedBytes)
        assertEquals(AllocationResult.ALLOCATED, demo.allocate())
    }

    @Test
    fun lowHeadroomDoesNotRetainAnArray() {
        val demo = MemoryAllocationDemo(maxHeapBytes = 128 * mib, availableBytes = { 2 * mib })
        assertEquals(AllocationResult.LOW_MEMORY, demo.allocate())
        assertEquals(0L, demo.retainedBytes)
    }

    @Test
    fun largeHeapsStillHaveASixteenMiBLimit() {
        val demo = MemoryAllocationDemo(maxHeapBytes = 1024 * mib)
        assertEquals(16 * mib, demo.limitBytes)
    }

    @Test
    fun closingReleasesMemoryAndPreventsLateBackgroundAllocations() {
        val demo = MemoryAllocationDemo(maxHeapBytes = 64 * mib, availableBytes = { 64 * mib })
        demo.allocate()
        demo.close()
        assertEquals(0L, demo.retainedBytes)
        assertEquals(AllocationResult.CLOSED, demo.allocate())
    }
}
