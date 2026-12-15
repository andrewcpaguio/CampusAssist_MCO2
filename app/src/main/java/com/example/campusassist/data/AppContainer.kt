package com.example.campusassist.data

import android.content.Context
import com.example.campusassist.data.local.CampusDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Manual dependency container, created once by [com.example.campusassist.CampusAssistApplication].
 * Acts as a lightweight dependency injection provider without third-party frameworks.
 */
class AppContainer(context: Context) {
    // [LOGIC] Lazy initialization of Room database singleton.
    private val database: CampusDatabase by lazy { CampusDatabase.getDatabase(context) }
    // [LOGIC] Lazy initialization of DataStore preferences repository.
    val userPreferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(context) }
    // [LOGIC] Lazy initialization of CampusRepository wrapping Room DAO and running startup cleanup.
    val repository: CampusRepository by lazy {
        CampusRepository(database.campusDao()).also { repo ->
            // [LOGIC] Run stale row cleanup off main thread on IO dispatcher during app startup.
            CoroutineScope(Dispatchers.IO).launch {
                repo.cleanStaleRows()
            }
        }
    }
}
