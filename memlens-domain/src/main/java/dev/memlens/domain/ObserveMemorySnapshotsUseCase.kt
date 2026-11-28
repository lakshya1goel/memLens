package dev.memlens.domain

import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.flow.Flow

class ObserveMemorySnapshotsUseCase(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<MemorySnapshot> {
        return repository.observeSnapshots()
    }
}