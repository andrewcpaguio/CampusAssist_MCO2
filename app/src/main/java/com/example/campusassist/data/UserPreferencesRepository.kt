package com.example.campusassist.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val SELECTED_PERSONA = stringPreferencesKey("selected_persona")

    private val STAFF_SALT = stringPreferencesKey("staff_salt")
    private val STAFF_PIN_HASH = stringPreferencesKey("staff_pin_hash")
    private val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
    private val LOCKOUT_TIMESTAMP = longPreferencesKey("lockout_timestamp")

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    val selectedPersona: Flow<Persona?> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_PERSONA]?.let { name ->
            Persona.entries.firstOrNull { it.name == name }
        }
    }

    val isStaffPinSet: Flow<Boolean> = context.dataStore.data.map { prefs ->
        !prefs[STAFF_PIN_HASH].isNullOrBlank() && !prefs[STAFF_SALT].isNullOrBlank()
    }

    val staffSalt: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[STAFF_SALT]
    }

    val staffPinHash: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[STAFF_PIN_HASH]
    }

    val failedAttempts: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[FAILED_ATTEMPTS] ?: 0
    }

    val lockoutTimestamp: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[LOCKOUT_TIMESTAMP] ?: 0L
    }

    suspend fun setOnboardingCompleted(persona: Persona? = null) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
            if (persona != null) {
                prefs[SELECTED_PERSONA] = persona.name
            }
        }
    }

    suspend fun saveStaffPin(saltBase64: String, hashBase64: String) {
        context.dataStore.edit { prefs ->
            prefs[STAFF_SALT] = saltBase64
            prefs[STAFF_PIN_HASH] = hashBase64
            prefs[FAILED_ATTEMPTS] = 0
            prefs[LOCKOUT_TIMESTAMP] = 0L
        }
    }

    suspend fun recordFailedAttempt(currentAttempts: Int, lockoutDurationMs: Long) {
        val nextAttempts = currentAttempts + 1
        context.dataStore.edit { prefs ->
            prefs[FAILED_ATTEMPTS] = nextAttempts
            if (nextAttempts >= 5) {
                prefs[LOCKOUT_TIMESTAMP] = System.currentTimeMillis() + lockoutDurationMs
            }
        }
    }

    suspend fun resetFailedAttempts() {
        context.dataStore.edit { prefs ->
            prefs[FAILED_ATTEMPTS] = 0
            prefs[LOCKOUT_TIMESTAMP] = 0L
        }
    }

    suspend fun clearStaffPin() {
        context.dataStore.edit { prefs ->
            prefs.remove(STAFF_SALT)
            prefs.remove(STAFF_PIN_HASH)
            prefs.remove(FAILED_ATTEMPTS)
            prefs.remove(LOCKOUT_TIMESTAMP)
        }
    }
}
