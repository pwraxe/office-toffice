package com.codexdroid.officetoffice.data.repository

import com.codexdroid.officetoffice.data.datastore.DataStoreManager
import com.codexdroid.officetoffice.domain.repository.TimeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TimeRepositoryImpl @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : TimeRepository {
    override suspend fun saveCheckInTime(time: Long) = dataStoreManager.saveCheckInTime(time)
    override suspend fun saveCheckOutTime(time: Long) = dataStoreManager.saveCheckOutTime(time)
    override suspend fun doOnboardingDone() = dataStoreManager.doOnboardingDone()
    override suspend fun saveUsername(username: String) = dataStoreManager.saveUsername(username)
    override suspend fun addCustomTag(tag: String) = dataStoreManager.addCustomTag(tag)

    override fun getCheckInTime(): Flow<Long> = dataStoreManager.getCheckInTime()
    override fun getCheckOutTime(): Flow<Long> = dataStoreManager.getCheckOutTime()
    override fun getIsOnboardingDone(): Flow<Boolean> = dataStoreManager.getIsOnboardingDone()
    override fun getUsername(): Flow<String> = dataStoreManager.getUsername()
    override fun getAllTags(): Flow<List<String>> = dataStoreManager.getAllTags()
}
