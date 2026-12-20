package dev.memlens.desktop

import dev.memlens.core.MemorySnapshot
import dev.memlens.protocol.MemLensWire
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.InetSocketAddress
import java.net.Socket

class SocketSnapshotSource(
    private val host: String = "127.0.0.1",
    private val port: Int = MemLensWire.DEFAULT_PORT
) {

    fun snapshots(): Flow<MemorySnapshot> = flow {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
            val reader = socket.getInputStream().bufferedReader()
            while (true) {
                val line = reader.readLine() ?: break
                if (line.isNotBlank()) {
                    emit(MemLensWire.decodeLine(line))
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private companion object {
        const val CONNECT_TIMEOUT_MS = 2000
    }
}
