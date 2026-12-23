package com.example.c12026_12_22.ui.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.c12026_12_22.ui.models.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext


val Context.dataStore by preferencesDataStore("app_preferences")

class AppPreferences(private val context: Context) {

    object Keys{
        val SPLASH_SEEN = booleanPreferencesKey("splash_seen")
    }


    val state: Flow<AppState> = context.dataStore.data.map { preferences ->
        AppState(
            splashSeen = preferences[Keys.SPLASH_SEEN] ?: false
        )
    }


    suspend fun seeSplash(value: Boolean) = withContext(Dispatchers.IO){
        context.dataStore.edit { preferences ->
            preferences[Keys.SPLASH_SEEN] = value
        }
    }
}