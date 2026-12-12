package com.codexdroid.officetoffice.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreManager(private val context: Context) {
    private val checkInTimeKey = longPreferencesKey("check_in_time")
    private val checkOutTimeKey = longPreferencesKey("check_out_time")
    private val isFirstTimeKey = booleanPreferencesKey("is_first_time")
    private val usernameKey = stringPreferencesKey("username")
    private val customTagsKey = stringPreferencesKey("custom_tags")

    companion object {
        val DEFAULT_ITEM_TAGS = listOf("Work", "Tech", "Documents", "Personal", "Food")
    }

    suspend fun saveCheckInTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[checkInTimeKey] = time
        }
    }

    suspend fun saveCheckOutTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[checkOutTimeKey] = time
        }
    }

    suspend fun doOnboardingDone() {
        context.dataStore.edit { preferences ->
            preferences[isFirstTimeKey] = true
        }
    }

    suspend fun saveUsername(username: String) {
        context.dataStore.edit { preferences ->
            preferences[usernameKey] = username.trim()
        }
    }

    suspend fun addCustomTag(tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { preferences ->
            val current = preferences[customTagsKey]
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            if (current.none { it.equals(clean, ignoreCase = true) } &&
                DEFAULT_ITEM_TAGS.none { it.equals(clean, ignoreCase = true) }
            ) {
                preferences[customTagsKey] = (current + clean).joinToString("|")
            }
        }
    }

    fun getCheckInTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[checkInTimeKey] ?: 0L
        }.distinctUntilChanged()
    }

    fun getCheckOutTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[checkOutTimeKey] ?: 0L
        }.distinctUntilChanged()
    }

    fun getIsOnboardingDone(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[isFirstTimeKey] ?: false
        }.distinctUntilChanged()
    }

    fun getUsername(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[usernameKey] ?: ""
        }.distinctUntilChanged()
    }

    fun getAllTags(): Flow<List<String>> {
        return context.dataStore.data.map { preferences ->
            val custom = preferences[customTagsKey]
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            DEFAULT_ITEM_TAGS + custom
        }.distinctUntilChanged()
    }
}
