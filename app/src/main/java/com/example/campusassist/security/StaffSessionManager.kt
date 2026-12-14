package com.example.campusassist.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object StaffSessionManager {
    private val _isStaffSessionActive = MutableStateFlow(false)
    val isStaffSessionActive: StateFlow<Boolean> = _isStaffSessionActive.asStateFlow()

    private var backgroundTimestamp: Long = 0L
    const val INACTIVITY_TIMEOUT_MS = 2 * 60 * 1000L // 2 minutes

    fun startSession() {
        _isStaffSessionActive.value = true
        backgroundTimestamp = 0L
    }

    fun endSession() {
        _isStaffSessionActive.value = false
        backgroundTimestamp = 0L
    }

    fun onAppBackgrounded() {
        if (_isStaffSessionActive.value) {
            backgroundTimestamp = System.currentTimeMillis()
        }
    }

    fun onAppForegrounded() {
        if (_isStaffSessionActive.value && backgroundTimestamp > 0L) {
            val elapsed = System.currentTimeMillis() - backgroundTimestamp
            if (elapsed > INACTIVITY_TIMEOUT_MS) {
                endSession()
            } else {
                backgroundTimestamp = 0L
            }
        }
    }
}
