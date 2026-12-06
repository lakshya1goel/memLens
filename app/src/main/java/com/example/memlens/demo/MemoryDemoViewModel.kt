package com.example.memlens.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MemoryDemoUiState(
    val retainedBytes: Long = 0,
    val limitBytes: Long = 0,
    val isAllocating: Boolean = false,
    val message: String = "Allocate a little memory, then release it and watch the graph."
)

class MemoryDemoViewModel : ViewModel() {
    private val demo = MemoryAllocationDemo()
    private val _uiState = MutableStateFlow(MemoryDemoUiState(limitBytes = demo.limitBytes))
    val uiState = _uiState.asStateFlow()

    fun allocate() {
        if (_uiState.value.isAllocating) return
        _uiState.update { it.copy(isAllocating = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { demo.allocate() }
            _uiState.update {
                it.copy(
                    retainedBytes = demo.retainedBytes,
                    isAllocating = false,
                    message = when (result) {
                        AllocationResult.ALLOCATED -> "Holding another 1 MiB. Watch the next few samples."
                        AllocationResult.LIMIT_REACHED -> "Demo limit reached. Release the arrays to try again."
                        AllocationResult.LOW_MEMORY -> "Not enough heap headroom. Release the demo memory."
                        AllocationResult.CLOSED -> "Demo ended."
                    }
                )
            }
        }
    }

    fun release() {
        if (_uiState.value.isAllocating) return
        demo.release()
        _uiState.update {
            it.copy(retainedBytes = 0, message = "References released. Memory may drop after a later garbage collection.")
        }
    }

    override fun onCleared() {
        demo.close()
        super.onCleared()
    }
}
