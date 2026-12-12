package dev.memlens.dashboard.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.memlens.core.SessionSummary
import dev.memlens.dashboard.presentation.components.MemoryMetricCard
import dev.memlens.dashboard.presentation.components.MemoryHistoryChart
import dev.memlens.dashboard.presentation.viewmodel.MemoryDashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MemoryDashboardScreen(
    viewModel: MemoryDashboardViewModel,
    onShareText: (String, String) -> Unit = { _, _ -> },
    demoContent: @Composable () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val viewed = uiState.viewedSession
    val displayedHistory = viewed?.snapshots ?: uiState.history
    val snapshot = viewed?.snapshots?.lastOrNull() ?: uiState.latestSnapshot

    var showSaveDialog by remember { mutableStateOf(false) }
    var labelText by remember { mutableStateOf("") }

    LifecycleStartEffect(viewModel) {
        viewModel.onScreenStarted()
        onStopOrDispose { viewModel.onScreenStopped() }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save session") },
            text = {
                OutlinedTextField(
                    value = labelText,
                    onValueChange = { labelText = it },
                    label = { Text("Label (optional)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveCurrentSession(labelText)
                    labelText = ""
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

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

            Text(
                text = when {
                    viewed != null -> "Viewing saved session"
                    uiState.errorMessage != null -> "Monitoring unavailable"
                    uiState.isPaused -> "Paused · showing last readings"
                    uiState.isMonitoring -> "Live · this app's process"
                    else -> "Starting monitoring…"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = viewModel::toggleMonitoring) {
                    Text(if (uiState.isPaused) "Resume" else "Pause")
                }
                OutlinedButton(
                    onClick = { showSaveDialog = true },
                    enabled = uiState.history.isNotEmpty() && !uiState.saveInProgress
                ) {
                    Text("Save")
                }
                if (uiState.errorMessage != null && !uiState.isPaused) {
                    TextButton(onClick = viewModel::retry) { Text("Retry") }
                }
            }

            if (viewed != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = (viewed.label ?: "Session") + " · ${viewed.snapshots.size} samples",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = viewModel::backToLive) { Text("Back to live") }
                }
            }

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (snapshot == null) {
                Text("Waiting for memory data...")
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
                        title = "Total PSS",
                        value = formatBytes(snapshot.totalPssBytes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            MemoryHistoryChart(displayedHistory)
            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.savedSessions.isNotEmpty()) {
                Text(
                    text = "Saved sessions",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                uiState.savedSessions.forEach { summary ->
                    SavedSessionRow(
                        summary = summary,
                        onView = { viewModel.openSession(summary.id) },
                        onDelete = { viewModel.deleteSession(summary.id) },
                        onExportCsv = { viewModel.exportSession(summary.id, asCsv = true, onReady = onShareText) },
                        onExportJson = { viewModel.exportSession(summary.id, asCsv = false, onReady = onShareText) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            demoContent()
        }
    }
}

@Composable
private fun SavedSessionRow(
    summary: SessionSummary,
    onView: () -> Unit,
    onDelete: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = summary.label ?: "Session",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${summary.snapshotCount} samples · ${formatTime(summary.startedAtMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onView) { Text("View") }
                TextButton(onClick = onExportCsv) { Text("CSV") }
                TextButton(onClick = onExportJson) { Text("JSON") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

private val timeFormat = SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault())

private fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

private fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return "%.2f MiB".format(mb)
}
