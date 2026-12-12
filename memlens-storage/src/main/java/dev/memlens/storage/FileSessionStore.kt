package dev.memlens.storage

import dev.memlens.core.MemorySession
import dev.memlens.core.SessionSummary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File

class FileSessionStore(
    private val directory: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SessionStore {

    override suspend fun save(session: MemorySession): Unit = withContext(ioDispatcher) {
        if (!directory.exists()) directory.mkdirs()
        fileFor(session.id).writeText(sessionJson.encodeToString(session.toDto()))
    }

    override suspend fun list(): List<SessionSummary> = withContext(ioDispatcher) {
        val files = directory.listFiles { file -> file.isFile && file.extension == "json" }
            ?: return@withContext emptyList()
        files.mapNotNull { file -> runCatching { decode(file).summary }.getOrNull() }
            .sortedByDescending { it.startedAtMillis }
    }

    override suspend fun load(id: String): MemorySession? = withContext(ioDispatcher) {
        val file = fileFor(id)
        if (!file.isFile) return@withContext null
        runCatching { decode(file) }.getOrNull()
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        fileFor(id).delete()
        Unit
    }

    private fun decode(file: File): MemorySession =
        sessionJson.decodeFromString<SessionDto>(file.readText()).toModel()

    private fun fileFor(id: String): File = File(directory, "$id.json")
}
