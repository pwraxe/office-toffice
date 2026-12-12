package com.codexdroid.officetoffice.data.repository

import com.codexdroid.officetoffice.data.datastore.local.dao.OfficeItemDao
import com.codexdroid.officetoffice.data.datastore.local.dao.ReminderDao
import com.codexdroid.officetoffice.data.datastore.local.dao.TaskDao
import com.codexdroid.officetoffice.data.model.OfficeItemData
import com.codexdroid.officetoffice.data.model.ReminderData
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val reminderDao: ReminderDao,
    private val officeItemDao: OfficeItemDao
) : TaskRepository {

    override suspend fun insertTask(taskData: TaskData) = taskDao.insertTask(taskData.toTaskEntity())

    override fun readTasks(): Flow<List<TaskData>> =
        taskDao.readTasks().map { list -> list.map { it.toTaskData() } }

    override suspend fun updateTask(taskData: TaskData) = taskDao.updateTask(taskData.toTaskEntity())

    override suspend fun updateIsDone(createdOn: Long, isDone: Boolean) =
        taskDao.updateIsDone(createdOn, isDone)

    override suspend fun deleteTask(taskData: TaskData) = taskDao.deleteTask(taskData.toTaskEntity())

    override suspend fun insertReminder(reminder: ReminderData) =
        reminderDao.insertReminder(reminder.toEntity())

    override fun observeReminders(): Flow<List<ReminderData>> =
        reminderDao.observeReminders().map { list -> list.map { it.toReminderData() } }

    override suspend fun deleteReminder(id: Int) = reminderDao.deleteReminderById(id)

    override suspend fun insertOfficeItem(item: OfficeItemData) =
        officeItemDao.insertItem(item.toEntity())

    override fun observeOfficeItems(): Flow<List<OfficeItemData>> =
        officeItemDao.observeItems().map { list -> list.map { it.toOfficeItemData() } }

    override suspend fun updateOfficeItemPacked(id: Int, isPacked: Boolean) =
        officeItemDao.updatePacked(id, isPacked)

    override suspend fun unpackAllOfficeItems() = officeItemDao.unpackAll()

    override suspend fun deleteOfficeItem(id: Int) = officeItemDao.deleteItem(id)
}
