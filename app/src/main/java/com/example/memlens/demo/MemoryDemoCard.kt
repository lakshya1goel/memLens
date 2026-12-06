package com.example.memlens.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MemoryDemoCard(viewModel: MemoryDemoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Allocation lab", style = MaterialTheme.typography.titleMedium)
            Text(
                "Holding ${state.retainedBytes / (1024 * 1024)} / ${state.limitBytes / (1024 * 1024)} MiB",
                style = MaterialTheme.typography.bodyLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::allocate,
                    enabled = !state.isAllocating && state.retainedBytes < state.limitBytes
                ) { Text(if (state.isAllocating) "Allocating…" else "Allocate 1 MiB") }
                OutlinedButton(
                    onClick = viewModel::release,
                    enabled = !state.isAllocating && state.retainedBytes > 0
                ) { Text("Release all") }
            }
            Text(state.message, style = MaterialTheme.typography.bodySmall)
            Text(
                "Release removes references; it doesn't force GC. Heap and PSS may change at different times. Resume monitoring to see new readings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
