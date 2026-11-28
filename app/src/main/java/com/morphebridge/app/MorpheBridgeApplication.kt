package com.morphebridge.app

import android.app.Application
import com.morphebridge.app.playback.BridgeCommandRepository

class MorpheBridgeApplication : Application() {

    lateinit var bridgeCommandRepository: BridgeCommandRepository
        private set

    override fun onCreate() {
        super.onCreate()
        bridgeCommandRepository = BridgeCommandRepository(applicationContext)
    }
}
