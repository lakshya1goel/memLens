package com.example.memlens

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.example.memlens.demo.MemoryDemoCard
import com.example.memlens.demo.MemoryDemoViewModel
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
        val demoViewModel = ViewModelProvider(this)[MemoryDemoViewModel::class.java]

        setContentView(
            ComposeView(this).apply {
                setContent {
                    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                        MemoryDashboardScreen(
                            viewModel = viewModel,
                            onShareText = { name, text -> shareText(name, text) }
                        ) {
                            MemoryDemoCard(demoViewModel)
                        }
                    }
                }
            }
        )
    }

    private fun shareText(name: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, name)
            putExtra(Intent.EXTRA_SUBJECT, name)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Export $name"))
    }
}
