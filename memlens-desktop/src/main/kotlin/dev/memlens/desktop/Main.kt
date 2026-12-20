package dev.memlens.desktop

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.memlens.desktop.ui.DashboardScreen
import dev.memlens.desktop.ui.MemLensTheme

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MemLens",
        state = rememberWindowState(width = 1100.dp, height = 680.dp)
    ) {
        val viewModel = remember { DesktopMemoryViewModel() }
        DisposableEffect(viewModel) {
            viewModel.start()
            onDispose { viewModel.stop() }
        }
        val state by viewModel.state.collectAsState()
        MemLensTheme {
            DashboardScreen(
                state = state,
                onSelectDevice = viewModel::selectDevice,
                onSetMode = viewModel::setMode,
                onSetPort = viewModel::setPort
            )
        }
    }
}
