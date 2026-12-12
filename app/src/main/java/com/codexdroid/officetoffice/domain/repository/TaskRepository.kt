package com.codexdroid.officetoffice.domain.repository

import com.codexdroid.officetoffice.data.model.OfficeItemData
import com.codexdroid.officetoffice.data.model.ReminderData
import com.codexdroid.officetoffice.data.model.TaskData
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    suspend fun insertTask(taskData: TaskData)
    suspend fun readTasks(): List<TaskData>
    suspend fun updateTask(taskData: TaskData)
    suspend fun deleteTask(taskData: TaskData)
    suspend fun updateIsDone(createdOn: Long, isDone: Boolean)

    fun observeReminders(): Flow<List<ReminderData>>
    suspend fun insertReminder(reminder: ReminderData)
    suspend fun deleteReminder(id: Int)

    fun observeOfficeItems(): Flow<List<OfficeItemData>>
    suspend fun insertOfficeItem(item: OfficeItemData)
    suspend fun updateOfficeItemPacked(id: Int, isPacked: Boolean)
    suspend fun unpackAllOfficeItems()
    suspend fun deleteOfficeItem(id: Int)
}