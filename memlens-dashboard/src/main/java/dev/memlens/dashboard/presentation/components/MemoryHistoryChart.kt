package dev.memlens.dashboard.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.memlens.core.MemorySnapshot
import kotlin.math.ceil

@Composable
fun MemoryHistoryChart(history: List<MemorySnapshot>, modifier: Modifier = Modifier) {
    val heapColor = MaterialTheme.colorScheme.primary
    val pssColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val mib = 1024.0 * 1024.0
    val highest = history.maxOfOrNull { maxOf(it.javaHeapUsedBytes, it.totalPssBytes) } ?: 0L
    // Round upward in 10 MiB steps, with a non-zero scale for empty/zero samples.
    val ceilingMiB = (ceil(highest / mib / 10.0) * 10.0).coerceAtLeast(10.0)
    val start = history.firstOrNull()?.timestampMillis ?: 0L
    val end = history.lastOrNull()?.timestampMillis ?: start
    val span = (end - start).coerceAtLeast(1L)
    val latest = history.lastOrNull()

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Memory history", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Heap used — solid", color = heapColor, style = MaterialTheme.typography.labelMedium)
                Text("Total PSS · dashed", color = pssColor, style = MaterialTheme.typography.labelMedium)
            }
            Text("0–${ceilingMiB.toInt()} MiB · shared scale", style = MaterialTheme.typography.labelSmall)
            if (history.isEmpty()) {
                Text("Waiting for the first sample…", style = MaterialTheme.typography.bodySmall)
            }
            Canvas(
                Modifier.fillMaxWidth().height(150.dp).semantics {
                    contentDescription = "Memory history, ${history.size} samples. " +
                        (latest?.let {
                            "Latest heap %.1f MiB, total PSS %.1f MiB.".format(
                                it.javaHeapUsedBytes / mib, it.totalPssBytes / mib
                            )
                        } ?: "Waiting for data.")
                }
            ) {
                val inset = 4.dp.toPx()
                val chartWidth = (size.width - 2 * inset).coerceAtLeast(0f)
                val chartHeight = (size.height - 2 * inset).coerceAtLeast(0f)
                for (step in 0..4) {
                    val y = inset + chartHeight * step / 4f
                    drawLine(gridColor, Offset(inset, y), Offset(inset + chartWidth, y), 1.dp.toPx())
                }
                fun drawSeries(color: Color, dashed: Boolean, value: (MemorySnapshot) -> Long) {
                    val path = Path()
                    history.forEachIndexed { index, snapshot ->
                        val x = inset + if (history.size == 1) chartWidth else
                            ((snapshot.timestampMillis - start).toDouble() / span).coerceIn(0.0, 1.0).toFloat() * chartWidth
                        val y = inset + chartHeight * (1 - (value(snapshot) / mib / ceilingMiB).coerceIn(0.0, 1.0)).toFloat()
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        if (index == history.lastIndex) drawCircle(color, 3.dp.toPx(), Offset(x, y))
                    }
                    drawPath(path, color, style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 4.dp.toPx())) else null
                    ))
                }
                drawSeries(pssColor, true) { it.totalPssBytes }
                drawSeries(heapColor, false) { it.javaHeapUsedBytes }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${(end - start).coerceAtLeast(0L) / 1000}s ago", style = MaterialTheme.typography.labelSmall)
                Text("Latest sample", style = MaterialTheme.typography.labelSmall)
            }
            Text(
                "${history.size} samples · gaps include time paused · scale adjusts to readings",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
