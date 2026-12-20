package dev.memlens.recorder

internal expect class Lock() {
    fun lock()
    fun unlock()
}

internal inline fun <T> Lock.withLock(action: () -> T): T {
    lock()
    try {
        return action()
    } finally {
        unlock()
    }
}
