package dev.memlens.dashboard.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.memlens.dashboard.presentation.components.MemoryMetricCard
import dev.memlens.dashboard.presentation.viewmodel.MemoryDashboardViewModel

@Composable
fun MemoryDashboardScreen(
    viewModel: MemoryDashboardViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val snapshot = uiState.latestSnapshot

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "MemLens",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = if (uiState.isMonitoring) {
                    "Monitoring active"
                } else {
                    "Monitoring inactive"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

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
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return "%.2f MB".format(mb)
}