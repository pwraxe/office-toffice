package com.codexdroid.officetoffice.domain.repository

import kotlinx.coroutines.flow.Flow

interface TimeRepository {
    suspend fun getCheckInTime(): Flow<Long>
    suspend fun getCheckOutTime(): Flow<Long>
    suspend fun saveCheckInTime(time: Long)
    suspend fun saveCheckOutTime(time: Long)

    suspend fun getIsOnboardingDone(): Flow<Boolean>
    suspend fun doOnboarding()

    fun getUsername(): Flow<String>
    suspend fun saveUsername(username: String)

    fun getAllTags(): Flow<List<String>>
    suspend fun addCustomTag(tag: String)
}