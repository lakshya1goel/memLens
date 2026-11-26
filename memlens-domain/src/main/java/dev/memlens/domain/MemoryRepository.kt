package dev.memlens.domain

import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.flow.Flow

interface MemoryRepository {
    fun observeSnapshots(): Flow<MemorySnapshot>
}