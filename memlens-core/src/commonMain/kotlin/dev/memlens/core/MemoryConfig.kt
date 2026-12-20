package dev.memlens.core

data class MemoryConfig(
    val samplingIntervalMillis: Long = 1_000L,
    val maxSnapshots: Int = 120
) {
    init {
        require(samplingIntervalMillis > 0) {
            "Sampling interval must be greater than zero."
        }

        require(maxSnapshots > 0) {
            "Maximum snapshots must be greater than zero."
        }
    }
}