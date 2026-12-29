package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "epramuka_session")

data class SavedSession(
    val role: String = ROLE_NONE,
    val studentId: Long = -1L,
    val simulatedOffline: Boolean = false
) {
    companion object {
        const val ROLE_NONE = "NONE"
        const val ROLE_STUDENT = "STUDENT"
        const val ROLE_ADMIN = "ADMIN"
    }
}

class SessionStore(private val context: Context) {
    private object Keys {
        val ROLE = stringPreferencesKey("session_role")
        val STUDENT_ID = longPreferencesKey("session_student_id")
        val SIMULATED_OFFLINE = booleanPreferencesKey("simulated_offline")
    }

    val sessionFlow: Flow<SavedSession> = context.dataStore.data.map { prefs ->
        SavedSession(
            role = prefs[Keys.ROLE] ?: SavedSession.ROLE_NONE,
            studentId = prefs[Keys.STUDENT_ID] ?: -1L,
            simulatedOffline = prefs[Keys.SIMULATED_OFFLINE] ?: false
        )
    }

    suspend fun saveStudentSession(studentId: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ROLE] = SavedSession.ROLE_STUDENT
            prefs[Keys.STUDENT_ID] = studentId
        }
    }

    suspend fun saveAdminSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ROLE] = SavedSession.ROLE_ADMIN
            prefs[Keys.STUDENT_ID] = -1L
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ROLE] = SavedSession.ROLE_NONE
            prefs[Keys.STUDENT_ID] = -1L
        }
    }

    suspend fun setSimulatedOffline(offline: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIMULATED_OFFLINE] = offline
        }
    }
}
