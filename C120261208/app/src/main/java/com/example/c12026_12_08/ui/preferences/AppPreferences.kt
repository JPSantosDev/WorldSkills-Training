package com.example.c12026_12_08.ui.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.c12026_12_08.ui.models.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

val Context.dataStore by preferencesDataStore("app_preferences")
class AppPreferences(private val context: Context) {

    object Keys {
        val SPLASHSEEN = booleanPreferencesKey("splash_seen")
    }

    val state = context.dataStore.data.map { preferences ->
        AppState(
            splashSeen = preferences[Keys.SPLASHSEEN] ?: false
        )
    }


    suspend fun splashSeen(seen: Boolean) = withContext(Dispatchers.IO) {
        context.dataStore.edit { preferences ->
            preferences[Keys.SPLASHSEEN] = seen
        }
    }
}