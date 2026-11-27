package com.dndcompanion.app

import android.app.Application

class DndCompanionApplication : Application() {
    lateinit var container: DndAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DndAppContainer(this)
    }
}
