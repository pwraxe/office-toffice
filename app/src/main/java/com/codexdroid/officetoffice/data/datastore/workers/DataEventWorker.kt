package com.codexdroid.officetoffice.data.datastore.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.codexdroid.officetoffice.utils.AppConstants
import com.google.firebase.firestore.FirebaseFirestore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class DataEventWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val firestore: FirebaseFirestore?
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val eventName = inputData.getString("event_name") ?: return Result.failure()
        val screenName = inputData.getString("screen_name") ?: ""
        val db = firestore ?: return Result.success()

        return try {
            val payload = hashMapOf(
                "eventName" to eventName,
                "screenName" to screenName,
                "timestamp" to System.currentTimeMillis(),
                "device" to AppConstants.getDeviceName(),
                "deviceId" to AppConstants.getDeviceUniqueId(context)
            )
            db.collection("events").add(payload).await()
            Result.success()
        } catch (e: Exception) {
            Log.e("DataEventWorker", "Failed to log event $eventName", e)
            Result.success()
        }
    }
}

@Singleton
class WorkerFactory @Inject constructor(
    private val context: Context
) {
    fun createWorker(eventName: String, screenName: String) {
        val data = Data.Builder()
            .putString("event_name", eventName)
            .putString("screen_name", screenName)
            .build()
        val request = OneTimeWorkRequestBuilder<DataEventWorker>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
