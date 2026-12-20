package dev.memlens.monitor

import dev.memlens.core.MemorySnapshot
import dev.memlens.protocol.MemLensWire
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

class MemLensServer(
    private val snapshots: Flow<MemorySnapshot>,
    private val port: Int = MemLensWire.DEFAULT_PORT,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {

    private var serverSocket: ServerSocket? = null

    fun start() {
        if (serverSocket != null) return
        val socket = ServerSocket()
        socket.reuseAddress = true
        socket.bind(InetSocketAddress(InetAddress.getLoopbackAddress(), port))
        serverSocket = socket
        scope.launch {
            while (isActive) {
                val client = try {
                    socket.accept()
                } catch (e: IOException) {
                    break
                }
                serveClient(client)
            }
        }
    }

    fun stop() {
        runCatching { serverSocket?.close() }
        serverSocket = null
        scope.cancel()
    }

    private fun serveClient(client: Socket) {
        scope.launch {
            try {
                client.getOutputStream().bufferedWriter().use { writer ->
                    snapshots.collect { snapshot ->
                        writer.write(MemLensWire.encodeLine(snapshot))
                        writer.write("\n")
                        writer.flush()
                    }
                }
            } catch (e: IOException) {
                runCatching { client.close() }
            } finally {
                runCatching { client.close() }
            }
        }
    }
}
