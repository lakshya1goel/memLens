package com.example.memlens

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import dev.memlens.MemLens
import dev.memlens.monitor.MemLensServer

@HiltAndroidApp
class MemLensApplication : Application() {

    private var memLensServer: MemLensServer? = null

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            val memLens = MemLens.create()
            memLensServer = MemLensServer(memLens.observeSnapshots()).also { it.start() }
        }
    }
}
