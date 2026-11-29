package com.hrvminute.watch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "readings")

/**
 * Keeps the last [HISTORY_LIMIT] readings in DataStore on the watch.
 * No accounts, no network, no other copy of the data.
 */
class ReadingStore(context: Context) {

    private val dataStore = context.readingsDataStore

    val readings: Flow<List<Reading>> = dataStore.data.map { preferences ->
        Reading.listFromJson(preferences[KEY])
    }

    suspend fun add(reading: Reading) {
        dataStore.edit { preferences ->
            val current = Reading.listFromJson(preferences[KEY])
            val updated = (listOf(reading) + current).sortedByDescending { it.takenAtEpochMs }
            preferences[KEY] = Reading.listToJson(updated.take(HISTORY_LIMIT))
        }
    }

    suspend fun delete(id: Long) {
        dataStore.edit { preferences ->
            val current = Reading.listFromJson(preferences[KEY])
            preferences[KEY] = Reading.listToJson(current.filterNot { it.id == id })
        }
    }

    private companion object {
        const val HISTORY_LIMIT = 7
        val KEY = stringPreferencesKey("readings_json_v1")
    }
}
