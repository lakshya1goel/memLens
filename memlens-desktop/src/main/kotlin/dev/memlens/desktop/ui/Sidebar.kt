package dev.memlens.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.memlens.desktop.MonitorMode

data class SourceItem(
    val label: String,
    val caption: String,
    val accent: Color,
    val mode: MonitorMode?,
    val available: Boolean
)

val sidebarSources = listOf(
    SourceItem("Android device", "USB via adb", MemLensPalette.Teal, MonitorMode.Device, true),
    SourceItem("This process", "Desktop JVM heap", MemLensPalette.Violet, MonitorMode.SelfProcess, true),
    SourceItem("Flutter", "Dart VM", MemLensPalette.Indigo, null, false),
    SourceItem("iOS", "Instruments", MemLensPalette.Amber, null, false)
)

@Composable
fun Sidebar(
    selected: MonitorMode,
    onSelect: (MonitorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(236.dp)
            .background(MemLensPalette.BackgroundElevated)
            .padding(18.dp)
    ) {
        BrandHeader()

        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "SOURCES",
            style = MaterialTheme.typography.labelSmall,
            color = MemLensPalette.OnSurfaceMuted,
            letterSpacing = 1.4.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        sidebarSources.forEach { item ->
            SourceRow(item, selected == item.mode, onSelect)
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.linearGradient(listOf(MemLensPalette.Violet, MemLensPalette.Teal))),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(MemLensPalette.Background.copy(alpha = 0.55f))
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "MemLens",
                style = MaterialTheme.typography.titleLarge,
                color = MemLensPalette.OnSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Memory profiler",
                style = MaterialTheme.typography.labelSmall,
                color = MemLensPalette.OnSurfaceMuted
            )
        }
    }
}

@Composable
private fun SourceRow(
    item: SourceItem,
    isSelected: Boolean,
    onSelect: (MonitorMode) -> Unit
) {
    val rowBackground = if (isSelected) item.accent.copy(alpha = 0.16f) else Color.Transparent
    val clickModifier = if (item.available && item.mode != null) {
        Modifier.clickable { onSelect(item.mode) }
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBackground)
            .then(clickModifier)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(item.accent.copy(alpha = if (isSelected) 0.9f else 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MemLensPalette.Background else item.accent)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (item.available) MemLensPalette.OnSurface else MemLensPalette.OnSurfaceMuted,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = item.caption,
                style = MaterialTheme.typography.labelSmall,
                color = MemLensPalette.OnSurfaceMuted
            )
        }
        if (!item.available) {
            SoonPill()
        }
    }
}

@Composable
private fun SoonPill() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MemLensPalette.SurfaceVariant)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SOON",
            style = MaterialTheme.typography.labelSmall,
            color = MemLensPalette.OnSurfaceMuted,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp
        )
    }
}
