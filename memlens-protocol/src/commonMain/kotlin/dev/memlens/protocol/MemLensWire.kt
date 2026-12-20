package dev.memlens.protocol

import dev.memlens.core.MemorySnapshot
import kotlinx.serialization.json.Json

object MemLensWire {

    const val PROTOCOL_VERSION = 1
    const val DEFAULT_PORT = 6842

    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeLine(snapshot: MemorySnapshot): String =
        json.encodeToString(WireSnapshot.serializer(), snapshot.toWire())

    fun decodeLine(line: String): MemorySnapshot =
        json.decodeFromString(WireSnapshot.serializer(), line).toSnapshot()
}
