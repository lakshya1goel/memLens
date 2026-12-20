package dev.memlens.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.memlens.core.MemorySnapshot
import kotlin.math.ceil

@Composable
fun MemoryHistoryChart(history: List<MemorySnapshot>, modifier: Modifier = Modifier) {
    val heapColor = MemLensPalette.Violet
    val rssColor = MemLensPalette.Teal
    val gridColor = MemLensPalette.Outline
    val mib = 1024.0 * 1024.0
    val highest = history.maxOfOrNull { maxOf(it.javaHeapUsedBytes, it.totalPssBytes) } ?: 0L
    val ceilingMiB = (ceil(highest / mib / 10.0) * 10.0).coerceAtLeast(10.0)
    val start = history.firstOrNull()?.timestampMillis ?: 0L
    val end = history.lastOrNull()?.timestampMillis ?: start
    val span = (end - start).coerceAtLeast(1L)

    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MemLensPalette.Surface),
        border = BorderStroke(1.dp, MemLensPalette.Outline)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Memory history",
                    style = MaterialTheme.typography.titleMedium,
                    color = MemLensPalette.OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "0–${ceilingMiB.toInt()} MiB",
                    style = MaterialTheme.typography.labelSmall,
                    color = MemLensPalette.OnSurfaceMuted
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(heapColor, "Heap used")
                LegendDot(rssColor, "Process RSS")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MemLensPalette.BackgroundElevated)
                    .padding(8.dp)
            ) {
                if (history.isEmpty()) {
                    Text(
                        "Waiting for the first sample…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MemLensPalette.OnSurfaceMuted,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Canvas(Modifier.fillMaxWidth().height(144.dp)) {
                    val inset = 4.dp.toPx()
                    val chartWidth = (size.width - 2 * inset).coerceAtLeast(0f)
                    val chartHeight = (size.height - 2 * inset).coerceAtLeast(0f)
                    for (step in 0..4) {
                        val y = inset + chartHeight * step / 4f
                        drawLine(gridColor, Offset(inset, y), Offset(inset + chartWidth, y), 1.dp.toPx())
                    }

                    fun xAt(snapshot: MemorySnapshot): Float =
                        inset + if (history.size == 1) chartWidth else
                            ((snapshot.timestampMillis - start).toDouble() / span)
                                .coerceIn(0.0, 1.0).toFloat() * chartWidth

                    fun yAt(raw: Long): Float =
                        inset + chartHeight * (1 - (raw / mib / ceilingMiB).coerceIn(0.0, 1.0)).toFloat()

                    if (history.isNotEmpty()) {
                        val fill = Path()
                        history.forEachIndexed { index, snapshot ->
                            val x = xAt(snapshot)
                            val y = yAt(snapshot.javaHeapUsedBytes)
                            if (index == 0) {
                                fill.moveTo(x, inset + chartHeight)
                                fill.lineTo(x, y)
                            } else {
                                fill.lineTo(x, y)
                            }
                            if (index == history.lastIndex) fill.lineTo(x, inset + chartHeight)
                        }
                        fill.close()
                        drawPath(
                            fill,
                            Brush.verticalGradient(
                                listOf(heapColor.copy(alpha = 0.16f), heapColor.copy(alpha = 0f)),
                                startY = inset,
                                endY = inset + chartHeight
                            )
                        )
                    }

                    fun drawSeries(color: Color, dashed: Boolean, value: (MemorySnapshot) -> Long) {
                        val path = Path()
                        history.forEachIndexed { index, snapshot ->
                            val x = xAt(snapshot)
                            val y = yAt(value(snapshot))
                            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            if (index == history.lastIndex) {
                                drawCircle(color.copy(alpha = 0.25f), 6.dp.toPx(), Offset(x, y))
                                drawCircle(color, 3.5.dp.toPx(), Offset(x, y))
                            }
                        }
                        drawPath(path, color, style = Stroke(
                            width = 2.5.dp.toPx(),
                            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 4.dp.toPx())) else null
                        ))
                    }
                    drawSeries(rssColor, true) { it.totalPssBytes }
                    drawSeries(heapColor, false) { it.javaHeapUsedBytes }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${(end - start).coerceAtLeast(0L) / 1000}s ago",
                    style = MaterialTheme.typography.labelSmall,
                    color = MemLensPalette.OnSurfaceMuted
                )
                Text(
                    "${history.size} samples · now",
                    style = MaterialTheme.typography.labelSmall,
                    color = MemLensPalette.OnSurfaceMuted
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            label,
            color = MemLensPalette.OnSurfaceMuted,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
