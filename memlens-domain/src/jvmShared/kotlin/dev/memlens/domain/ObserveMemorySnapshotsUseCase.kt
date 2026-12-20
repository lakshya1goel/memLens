package dev.memlens.domain

import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMemorySnapshotsUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<MemorySnapshot> {
        return repository.observeSnapshots()
    }
}