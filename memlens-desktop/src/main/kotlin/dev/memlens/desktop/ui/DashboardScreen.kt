package dev.memlens.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.memlens.desktop.ConnectionState
import dev.memlens.desktop.DesktopUiState
import dev.memlens.desktop.MonitorMode

@Composable
fun DashboardScreen(
    state: DesktopUiState,
    onSelectDevice: (String) -> Unit = {},
    onSetMode: (MonitorMode) -> Unit = {},
    onSetPort: (Int) -> Unit = {}
) {
    val snapshot = state.latest
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "MemLens",
                style = MaterialTheme.typography.headlineLarge
            )

            ConnectionRow(state.connection)

            Spacer(modifier = Modifier.height(12.dp))
            SettingsRow(state, onSetMode, onSetPort)

            if (state.mode == MonitorMode.Device && state.devices.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.devices.forEach { serial ->
                        FilterChip(
                            selected = serial == state.selectedSerial,
                            onClick = { onSelectDevice(serial) },
                            label = { Text(serial) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (snapshot == null) {
                Text(
                    text = emptyMessage(state.connection),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemoryMetricCard(
                        title = "Heap Used",
                        value = formatBytes(snapshot.javaHeapUsedBytes),
                        modifier = Modifier.weight(1f)
                    )
                    MemoryMetricCard(
                        title = "Heap Allocated",
                        value = formatBytes(snapshot.javaHeapAllocatedBytes),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemoryMetricCard(
                        title = "Heap Maximum",
                        value = formatBytes(snapshot.javaHeapMaxBytes),
                        modifier = Modifier.weight(1f)
                    )
                    MemoryMetricCard(
                        title = "Process RSS",
                        value = formatBytes(snapshot.totalPssBytes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            MemoryHistoryChart(state.history)
        }
    }
}

@Composable
private fun SettingsRow(
    state: DesktopUiState,
    onSetMode: (MonitorMode) -> Unit,
    onSetPort: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = state.mode == MonitorMode.Device,
            onClick = { onSetMode(MonitorMode.Device) },
            label = { Text("Android device") }
        )
        FilterChip(
            selected = state.mode == MonitorMode.SelfProcess,
            onClick = { onSetMode(MonitorMode.SelfProcess) },
            label = { Text("This process") }
        )

        if (state.mode == MonitorMode.Device) {
            var portText by remember(state.port) { mutableStateOf(state.port.toString()) }
            OutlinedTextField(
                value = portText,
                onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                singleLine = true,
                label = { Text("Port") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { portText.toIntOrNull()?.let(onSetPort) }
                ),
                modifier = Modifier.width(120.dp)
            )
        }
    }
}

@Composable
private fun ConnectionRow(connection: ConnectionState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(statusColor(connection))
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = statusText(connection),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun statusColor(connection: ConnectionState): Color = when (connection) {
    is ConnectionState.Connected, ConnectionState.LocalProcess -> Color(0xFF4CAF50)
    is ConnectionState.Connecting, ConnectionState.ResolvingAdb -> Color(0xFFFFB300)
    else -> Color(0xFFE57373)
}

private fun statusText(connection: ConnectionState): String = when (connection) {
    ConnectionState.LocalProcess -> "Live · this desktop process"
    ConnectionState.ResolvingAdb -> "Locating adb…"
    ConnectionState.AdbNotFound -> "adb not found — set ANDROID_HOME or add it to PATH"
    ConnectionState.NoDevices -> "No device — connect over USB and open MemLens"
    is ConnectionState.Connecting -> "Connecting to ${connection.serial}…"
    is ConnectionState.Connected -> "Live · ${connection.serial} over USB"
    is ConnectionState.Waiting -> "${connection.serial} · ${connection.reason}…"
}

private fun emptyMessage(connection: ConnectionState): String = when (connection) {
    is ConnectionState.Connected, ConnectionState.LocalProcess -> "Waiting for the first reading…"
    else -> "Open the MemLens app on the connected device to stream its memory here."
}

private fun formatBytes(bytes: Long): String {
    val mib = bytes / (1024.0 * 1024.0)
    return "%.2f MiB".format(mib)
}
