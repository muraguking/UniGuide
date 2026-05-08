package com.jeff.eduguide.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemePreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")
    }

    val darkModeFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid)
                .set(mapOf("darkMode" to enabled), com.google.firebase.firestore.SetOptions.merge())
                .await()
        }
    }

    suspend fun seedFromFirestoreIfAvailable() {
        val uid = auth.currentUser?.uid ?: return
        val doc = firestore.collection("users").document(uid).get().await()
        val cloudDarkMode = doc.getBoolean("darkMode") ?: return
        dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = cloudDarkMode
        }
    }
}
