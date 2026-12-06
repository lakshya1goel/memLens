package com.example.memlens

import android.os.SystemClock
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import com.example.memlens.demo.MemoryDemoViewModel
import dev.memlens.dashboard.presentation.viewmodel.MemoryDashboardViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MemoryDashboardTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun allocationReleaseAndPauseControlsWork() {
        lateinit var dashboard: MemoryDashboardViewModel
        lateinit var demo: MemoryDemoViewModel
        compose.runOnUiThread {
            dashboard = ViewModelProvider(compose.activity)[MemoryDashboardViewModel::class.java]
            demo = ViewModelProvider(compose.activity)[MemoryDemoViewModel::class.java]
        }
        compose.waitUntil(10_000) { dashboard.uiState.value.history.size >= 2 }
        compose.onNodeWithText("Memory history").assertIsDisplayed()
        compose.onNodeWithText("Allocate 1 MiB").performScrollTo().performClick()
        compose.waitUntil(5_000) { demo.uiState.value.retainedBytes == 1024L * 1024 }
        compose.onNodeWithText("Release all").performScrollTo().performClick()
        compose.waitUntil(5_000) { demo.uiState.value.retainedBytes == 0L }
        compose.onNodeWithText("Pause").performScrollTo().performClick()
        compose.waitUntil(5_000) { dashboard.uiState.value.isPaused }
        val frozen = dashboard.uiState.value.history
        SystemClock.sleep(1_500) // Longer than a real sampling interval.
        assertEquals(frozen, dashboard.uiState.value.history)
        compose.onNodeWithText("Resume").performClick()
        compose.waitUntil(5_000) { dashboard.uiState.value.history != frozen }
    }

    @Test
    fun backgroundStopsSamplingAndRotationKeepsDemoAndPauseState() {
        lateinit var dashboard: MemoryDashboardViewModel
        lateinit var demo: MemoryDemoViewModel
        compose.runOnUiThread {
            dashboard = ViewModelProvider(compose.activity)[MemoryDashboardViewModel::class.java]
            demo = ViewModelProvider(compose.activity)[MemoryDemoViewModel::class.java]
        }
        compose.waitUntil(10_000) { dashboard.uiState.value.isMonitoring }
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        assertFalse(dashboard.uiState.value.isMonitoring)
        val frozen = dashboard.uiState.value.history
        SystemClock.sleep(1_500)
        assertEquals(frozen, dashboard.uiState.value.history)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitUntil(5_000) { dashboard.uiState.value.history != frozen }
        compose.onNodeWithText("Allocate 1 MiB").performScrollTo().performClick()
        compose.waitUntil(5_000) { demo.uiState.value.retainedBytes > 0L }
        compose.onNodeWithText("Pause").performScrollTo().performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Resume").assertIsDisplayed()
        assertTrue(dashboard.uiState.value.isPaused)
        assertEquals(1024L * 1024, demo.uiState.value.retainedBytes)
        compose.onNodeWithText("Release all").performScrollTo().performClick()
        compose.waitUntil(5_000) { demo.uiState.value.retainedBytes == 0L }
    }
}
