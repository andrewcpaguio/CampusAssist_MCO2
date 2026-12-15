package com.example.campusassist.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Shared clock ticker singleton for the entire app (Asia/Manila timezone).
 * Ticks every 60 seconds on the Default dispatcher.
 */
object AppClock {
    val MANILA_ZONE: ZoneId = ZoneId.of("Asia/Manila")

    private val _currentTime = MutableStateFlow(LocalDateTime.now(MANILA_ZONE))
    val currentTime: StateFlow<LocalDateTime> = _currentTime.asStateFlow()

    init {
        CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                delay(60_000L)
                _currentTime.value = LocalDateTime.now(MANILA_ZONE)
            }
        }
    }

    /** Forces an immediate refresh of the current time ticker. */
    fun refresh() {
        _currentTime.value = LocalDateTime.now(MANILA_ZONE)
    }
}

/**
 * Composable utility that shares the app-wide clock ticker (Asia/Manila timezone).
 * Uses [DisposableEffect] with [LifecycleEventObserver] to refresh the clock on [Lifecycle.Event.ON_RESUME].
 */
@Composable
fun rememberCurrentTime(): LocalDateTime {
    val lifecycleOwner = LocalLifecycleOwner.current

    // [LOGIC] DisposableEffect observes lifecycle events, refreshing AppClock on resume and removing observer on dispose.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                AppClock.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val time by AppClock.currentTime.collectAsStateWithLifecycle()
    return time
}
