package com.example.emotiondj.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class MoodRecord(val mood: String, val timestamp: Long, val playlist: String)

val Context.dataStore by preferencesDataStore(name = "mood_history")

class MoodHistoryManager(private val context: Context) {
    private val gson = Gson()
    private val moodHistoryKey = stringPreferencesKey("mood_history")
    private val maxHistorySize = 100
    private val moodRecordListType = object : TypeToken<List<MoodRecord>>() {}.type

    suspend fun addMood(mood: String, playlist: String) {
        val newRecord = MoodRecord(mood, System.currentTimeMillis(), playlist)

        // Read and update inside one DataStore transaction so concurrent writes
        // cannot overwrite a newer history snapshot.
        context.dataStore.edit { preferences ->
            val current = decodeHistory(preferences[moodHistoryKey])
            preferences[moodHistoryKey] = gson.toJson(
                (current + newRecord).takeLast(maxHistorySize)
            )
        }
    }

    fun getAllMoods(): Flow<List<MoodRecord>> = context.dataStore.data.map { preferences ->
        decodeHistory(preferences[moodHistoryKey])
    }

    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences.remove(moodHistoryKey)
        }
    }

    private fun decodeHistory(json: String?): List<MoodRecord> {
        return runCatching {
            gson.fromJson<List<MoodRecord>>(json ?: "[]", moodRecordListType)
                ?: emptyList()
        }.getOrDefault(emptyList())
    }
}
