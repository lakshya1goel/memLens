package dev.memlens.domain

import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMemoryHistoryUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<List<MemorySnapshot>> = repository.observeHistory()
}
