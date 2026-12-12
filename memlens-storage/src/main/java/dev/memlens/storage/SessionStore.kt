package dev.memlens.storage

import dev.memlens.core.MemorySession
import dev.memlens.core.SessionSummary

interface SessionStore {
    suspend fun save(session: MemorySession)

    suspend fun list(): List<SessionSummary>

    suspend fun load(id: String): MemorySession?

    suspend fun delete(id: String)
}
