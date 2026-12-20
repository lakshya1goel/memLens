package dev.memlens.desktop

sealed interface ConnectionState {
    data object LocalProcess : ConnectionState
    data object ResolvingAdb : ConnectionState
    data object AdbNotFound : ConnectionState
    data object NoDevices : ConnectionState
    data class Connecting(val serial: String) : ConnectionState
    data class Connected(val serial: String) : ConnectionState
    data class Waiting(val serial: String, val reason: String) : ConnectionState
}
