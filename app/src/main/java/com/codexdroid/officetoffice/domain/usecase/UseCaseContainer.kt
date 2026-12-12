package com.codexdroid.officetoffice.domain.usecase

import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.domain.repository.TaskRepository
import com.codexdroid.officetoffice.domain.repository.TimeRepository
import kotlinx.coroutines.flow.Flow

class GetCheckInTimeUseCase(private val timeRepository: TimeRepository) {
    fun getCheckInTime(): Flow<Long> = timeRepository.getCheckInTime()
}

class SaveCheckInTimeUseCase(private val timeRepository: TimeRepository) {
    suspend fun saveCheckInTime(time: Long) = timeRepository.saveCheckInTime(time)
}

class GetCheckOutTimeUseCase(private val timeRepository: TimeRepository) {
    fun getCheckOutTime(): Flow<Long> = timeRepository.getCheckOutTime()
}

class SaveCheckOutTimeUseCase(private val timeRepository: TimeRepository) {
    suspend fun saveCheckOutTime(time: Long) = timeRepository.saveCheckOutTime(time)
}

class ReadTasksUseCase(private val taskRepository: TaskRepository) {
    fun readTasks(): Flow<List<TaskData>> = taskRepository.readTasks()
}

class InsertTaskUseCase(private val taskRepository: TaskRepository) {
    suspend fun insertTask(taskData: TaskData) = taskRepository.insertTask(taskData)
}

class UpdateTaskUseCase(private val taskRepository: TaskRepository) {
    suspend fun updateTask(taskData: TaskData) = taskRepository.updateTask(taskData)
}

class UpdateIsDoneUseCase(private val taskRepository: TaskRepository) {
    suspend fun updateIsDone(createdOn: Long, isDone: Boolean) =
        taskRepository.updateIsDone(createdOn, isDone)
}

class DeleteTaskUseCase(private val taskRepository: TaskRepository) {
    suspend fun deleteTask(taskData: TaskData) = taskRepository.deleteTask(taskData)
}

class UserOnboardUseCase(private val timeRepository: TimeRepository) {
    fun getIsOnboardingDone(): Flow<Boolean> = timeRepository.getIsOnboardingDone()
    suspend fun doOnboarding() = timeRepository.doOnboardingDone()
}

data class UseCaseContainer(
    val getCheckInTimeUseCase: GetCheckInTimeUseCase,
    val saveCheckInTimeUseCase: SaveCheckInTimeUseCase,
    val getCheckOutTimeUseCase: GetCheckOutTimeUseCase,
    val saveCheckOutTimeUseCase: SaveCheckOutTimeUseCase,
    val readTasksUseCase: ReadTasksUseCase,
    val insertTaskUseCase: InsertTaskUseCase,
    val updateTaskUseCase: UpdateTaskUseCase,
    val updateIsDoneUseCase: UpdateIsDoneUseCase,
    val deleteTaskUseCase: DeleteTaskUseCase,
    val userOnboardUseCase: UserOnboardUseCase
)
