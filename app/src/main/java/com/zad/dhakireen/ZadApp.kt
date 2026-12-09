package com.zad.dhakireen

import android.app.Application
import com.zad.dhakireen.core.AppContainer

class ZadApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
