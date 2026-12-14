package com.example.campusassist.data

import android.content.Context
import com.example.campusassist.data.local.CampusDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Manual dependency container, created once by [com.example.campusassist.CampusAssistApplication]. */
class AppContainer(context: Context) {
    private val database: CampusDatabase by lazy { CampusDatabase.getDatabase(context) }
    val userPreferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(context) }
    val repository: CampusRepository by lazy {
        CampusRepository(database.campusDao()).also { repo ->
            CoroutineScope(Dispatchers.IO).launch {
                repo.cleanStaleRows()
            }
        }
    }
}
