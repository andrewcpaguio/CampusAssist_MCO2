package com.example.campusassist

import android.app.Application
import com.example.campusassist.data.AppContainer

/**
 * Application class initializing the manual dependency container on app start.
 */
class CampusAssistApplication : Application() {
    // [LOGIC] Holds app-wide dependencies for manual dependency injection without third-party frameworks.
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // [LOGIC] Initialize app container once when application process starts.
        container = AppContainer(this)
    }
}
