package dev.memlens.desktop

import dev.memlens.core.MemoryConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopMemoryViewModelTest {

    @Test
    fun selfModeProducesLiveSnapshots() = runBlocking {
        val viewModel = DesktopMemoryViewModel(
            config = MemoryConfig(samplingIntervalMillis = 10L),
            initialMode = MonitorMode.SelfProcess
        )
        viewModel.start()

        val state = withTimeoutOrNull(3000) {
            viewModel.state.first { it.latest != null }
        }
        viewModel.stop()

        assertNotNull(state)
        assertEquals(ConnectionState.LocalProcess, state!!.connection)
        assertTrue(state.latest!!.javaHeapMaxBytes > 0)
        assertTrue(state.history.isNotEmpty())
    }

    @Test
    fun setPortRejectsOutOfRangeValues() {
        val viewModel = DesktopMemoryViewModel(
            initialMode = MonitorMode.SelfProcess,
            initialPort = 6842
        )

        viewModel.setPort(70000)
        assertEquals(6842, viewModel.state.value.port)

        viewModel.setPort(7000)
        assertEquals(7000, viewModel.state.value.port)

        viewModel.stop()
    }
}
