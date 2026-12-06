package dev.memlens.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import dev.memlens.core.MemorySnapshot
import dev.memlens.domain.MemoryRepository
import dev.memlens.domain.ObserveMemoryHistoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryDashboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val repository = FakeRepository()
    private lateinit var viewModel: MemoryDashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = ViewModelProvider(store, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MemoryDashboardViewModel(ObserveMemoryHistoryUseCase(repository)) as T
        })[MemoryDashboardViewModel::class.java]
    }

    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun startsOnlyWhenVisibleAndDoesNotCreateDuplicateCollectors() = dashboardTest {
        runCurrent()
        assertEquals(0, repository.starts)
        viewModel.onScreenStarted()
        viewModel.onScreenStarted()
        runCurrent()
        assertEquals(1, repository.starts)
        assertTrue(viewModel.uiState.value.isMonitoring)
        assertEquals(viewModel.uiState.value.history.last(), viewModel.uiState.value.latestSnapshot)
    }

    @Test
    fun stopsInBackgroundAndRestartsOnReturn() = dashboardTest {
        viewModel.onScreenStarted()
        runCurrent()
        val last = viewModel.uiState.value.latestSnapshot
        viewModel.onScreenStopped()
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(0, repository.activeCollectors)
        assertEquals(last, viewModel.uiState.value.latestSnapshot)
        assertFalse(viewModel.uiState.value.isMonitoring)
        assertNull(viewModel.uiState.value.errorMessage)
        viewModel.onScreenStarted()
        runCurrent()
        assertEquals(2, repository.starts)
        assertNotEquals(last, viewModel.uiState.value.latestSnapshot)
    }

    @Test
    fun manualPauseSurvivesBackgroundingUntilExplicitResume() = dashboardTest {
        viewModel.onScreenStarted()
        runCurrent()
        viewModel.toggleMonitoring()
        viewModel.onScreenStopped()
        viewModel.onScreenStarted()
        advanceTimeBy(3_000)
        runCurrent()
        assertEquals(1, repository.starts)
        assertTrue(viewModel.uiState.value.isPaused)
        viewModel.toggleMonitoring()
        runCurrent()
        assertEquals(2, repository.starts)
        assertFalse(viewModel.uiState.value.isPaused)
        assertTrue(viewModel.uiState.value.isMonitoring)
    }

    @Test
    fun errorCanBeRetriedWithoutLosingLastReadings() = dashboardTest {
        viewModel.onScreenStarted()
        runCurrent()
        repository.fail = true
        advanceTimeBy(1_000)
        runCurrent()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertNotNull(viewModel.uiState.value.latestSnapshot)
        assertFalse(viewModel.uiState.value.isMonitoring)
        repository.fail = false
        viewModel.retry()
        runCurrent()
        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.isMonitoring)
        assertEquals(1, repository.activeCollectors)
    }

    @Test
    fun clearingViewModelCancelsSampling() = dashboardTest {
        viewModel.onScreenStarted()
        runCurrent()
        store.clear()
        runCurrent()
        assertEquals(0, repository.activeCollectors)
    }

    private fun dashboardTest(block: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        try {
            block()
        } finally {
            // Cancel the infinite fake sampler before runTest drains its scheduler.
            store.clear()
            runCurrent()
        }
    }

    private class FakeRepository : MemoryRepository {
        var starts = 0
        var activeCollectors = 0
        var fail = false
        private var sequence = 0L
        override fun observeSnapshots(): Flow<MemorySnapshot> = error("Dashboard must consume history")
        override fun observeHistory(): Flow<List<MemorySnapshot>> = flow {
            starts++
            activeCollectors++
            try {
                while (true) {
                    check(!fail) { "Capture failed" }
                    emit(listOf(MemorySnapshot(++sequence, 1, 2, 3, 4)))
                    delay(1_000)
                }
            } finally {
                activeCollectors--
            }
        }
    }
}
