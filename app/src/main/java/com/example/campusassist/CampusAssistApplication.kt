package com.example.campusassist

import android.app.Application
import com.example.campusassist.data.AppContainer

class CampusAssistApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
