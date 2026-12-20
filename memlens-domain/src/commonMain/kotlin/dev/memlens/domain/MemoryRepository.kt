package dev.memlens.domain

import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.flow.Flow

interface MemoryRepository {
    fun observeSnapshots(): Flow<MemorySnapshot>

    /** Samples memory and emits a bounded, oldest-first history while collected. */
    fun observeHistory(): Flow<List<MemorySnapshot>>
}
