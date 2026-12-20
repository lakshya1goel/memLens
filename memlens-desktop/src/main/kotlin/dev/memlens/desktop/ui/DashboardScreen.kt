package dev.memlens.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MemLensPalette.ScreenGradient)
                .padding(innerPadding)
        ) {
            Sidebar(
                selected = state.mode,
                onSelect = onSetMode,
                modifier = Modifier.fillMaxHeight()
            )
            Content(state, onSelectDevice, onSetPort)
        }
    }
}

@Composable
private fun Content(
    state: DesktopUiState,
    onSelectDevice: (String) -> Unit,
    onSetPort: (Int) -> Unit
) {
    val snapshot = state.latest
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 26.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sourceTitle(state.mode),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MemLensPalette.OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sourceSubtitle(state.mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MemLensPalette.OnSurfaceMuted,
                    letterSpacing = 0.5.sp
                )
            }
            ConnectionRow(state.connection)
        }

        if (state.mode == MonitorMode.Device) {
            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PortField(state.port, onSetPort)
                if (state.devices.size > 1) {
                    state.devices.forEach { serial ->
                        FilterChip(
                            selected = serial == state.selectedSerial,
                            onClick = { onSelectDevice(serial) },
                            label = { Text(serial) },
                            colors = chipColors()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (snapshot == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MemLensPalette.Surface)
                    .padding(28.dp)
            ) {
                Text(
                    text = emptyMessage(state.connection),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MemLensPalette.OnSurfaceMuted
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MemoryMetricCard(
                    title = "Heap Used",
                    value = formatBytes(snapshot.javaHeapUsedBytes),
                    accent = MemLensPalette.Violet,
                    modifier = Modifier.weight(1f)
                )
                MemoryMetricCard(
                    title = "Heap Allocated",
                    value = formatBytes(snapshot.javaHeapAllocatedBytes),
                    accent = MemLensPalette.Indigo,
                    modifier = Modifier.weight(1f)
                )
                MemoryMetricCard(
                    title = "Heap Maximum",
                    value = formatBytes(snapshot.javaHeapMaxBytes),
                    accent = MemLensPalette.Teal,
                    modifier = Modifier.weight(1f)
                )
                MemoryMetricCard(
                    title = "Process RSS",
                    value = formatBytes(snapshot.totalPssBytes),
                    accent = MemLensPalette.Amber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        MemoryHistoryChart(state.history)
    }
}

@Composable
private fun PortField(port: Int, onSetPort: (Int) -> Unit) {
    var portText by remember(port) { mutableStateOf(port.toString()) }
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
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MemLensPalette.Violet,
            unfocusedBorderColor = MemLensPalette.Outline,
            focusedLabelColor = MemLensPalette.Violet,
            unfocusedLabelColor = MemLensPalette.OnSurfaceMuted
        ),
        modifier = Modifier.width(118.dp)
    )
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    containerColor = MemLensPalette.Surface,
    labelColor = MemLensPalette.OnSurfaceMuted,
    selectedContainerColor = MemLensPalette.Violet.copy(alpha = 0.18f),
    selectedLabelColor = MemLensPalette.Violet
)

@Composable
private fun ConnectionRow(connection: ConnectionState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MemLensPalette.Surface.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val color = statusColor(connection)
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = statusText(connection),
            style = MaterialTheme.typography.bodySmall,
            color = MemLensPalette.OnSurface
        )
    }
}

private fun sourceTitle(mode: MonitorMode): String = when (mode) {
    MonitorMode.Device -> "Android device"
    MonitorMode.SelfProcess -> "This process"
}

private fun sourceSubtitle(mode: MonitorMode): String = when (mode) {
    MonitorMode.Device -> "Streaming heap and RSS over adb"
    MonitorMode.SelfProcess -> "Sampling the desktop JVM heap"
}

private fun statusColor(connection: ConnectionState): Color = when (connection) {
    is ConnectionState.Connected, ConnectionState.LocalProcess -> MemLensPalette.Green
    is ConnectionState.Connecting, ConnectionState.ResolvingAdb -> MemLensPalette.Amber
    else -> MemLensPalette.Rose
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
