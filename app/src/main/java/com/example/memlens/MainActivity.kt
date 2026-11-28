package com.example.memlens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import dev.memlens.dashboard.presentation.screen.MemoryDashboardScreen
import dev.memlens.dashboard.presentation.viewmodel.MemoryDashboardViewModel

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel = ViewModelProvider(this)[
            MemoryDashboardViewModel::class.java
        ]

        setContentView(
            ComposeView(this).apply {
                setContent {
                    MemoryDashboardScreen(viewModel = viewModel)
                }
            }
        )
    }
}