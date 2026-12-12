package com.codexdroid.officetoffice.domain.repository

import kotlinx.coroutines.flow.Flow

interface TimeRepository {
    suspend fun saveCheckInTime(time: Long)
    suspend fun saveCheckOutTime(time: Long)
    suspend fun doOnboardingDone()
    suspend fun saveUsername(username: String)
    suspend fun addCustomTag(tag: String)

    fun getCheckInTime(): Flow<Long>
    fun getCheckOutTime(): Flow<Long>
    fun getIsOnboardingDone(): Flow<Boolean>
    fun getUsername(): Flow<String>
    fun getAllTags(): Flow<List<String>>
}
