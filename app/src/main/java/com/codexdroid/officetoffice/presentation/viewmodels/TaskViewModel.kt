package com.codexdroid.officetoffice.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codexdroid.officetoffice.data.datastore.workers.WorkerFactory
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.domain.usecase.UseCaseContainer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val useCaseContainer: UseCaseContainer,
    private val workerFactory: WorkerFactory
) : ViewModel() {

    private val _checkInTime = MutableStateFlow(0L)
    val checkInTime = _checkInTime.asStateFlow()

    private val _checkOutTime = MutableStateFlow(0L)
    val checkOutTime = _checkOutTime.asStateFlow()

    private val _timeFor = MutableStateFlow("")
    val timeFor = _timeFor.asStateFlow()

    private val _tasks = MutableStateFlow<List<TaskData>>(emptyList())
    val tasks = _tasks.asStateFlow()

    private val _isOnboardingDone = MutableStateFlow(true)
    val isOnboardingDone = _isOnboardingDone.asStateFlow()

    private val _openNewTaskDialogToEdit = MutableStateFlow(false to false)
    val openNewTaskDialogToEdit = _openNewTaskDialogToEdit.asStateFlow()

    private val _selectedTask = MutableStateFlow(TaskData())
    val selectedTask = _selectedTask.asStateFlow()

    init {
        viewModelScope.launch {
            useCaseContainer.getCheckInTimeUseCase.getCheckInTime().collectLatest {
                _checkInTime.value = it
            }
        }
        viewModelScope.launch {
            useCaseContainer.getCheckOutTimeUseCase.getCheckOutTime().collectLatest {
                _checkOutTime.value = it
            }
        }
        viewModelScope.launch {
            useCaseContainer.readTasksUseCase.readTasks().collectLatest {
                _tasks.value = it
            }
        }
        viewModelScope.launch {
            useCaseContainer.userOnboardUseCase.getIsOnboardingDone().collectLatest {
                _isOnboardingDone.value = it
            }
        }
    }

    fun updateCheckInTime(time: Long) {
        _checkInTime.value = time
        viewModelScope.launch {
            useCaseContainer.saveCheckInTimeUseCase.saveCheckInTime(time)
        }
    }

    fun updateCheckOutTime(time: Long) {
        _checkOutTime.value = time
        viewModelScope.launch {
            useCaseContainer.saveCheckOutTimeUseCase.saveCheckOutTime(time)
        }
    }

    fun updateTimeFor(timeFor: String) {
        _timeFor.value = timeFor
    }

    fun insertTask(taskData: TaskData) {
        _tasks.value = listOf(taskData) + _tasks.value
        viewModelScope.launch {
            useCaseContainer.insertTaskUseCase.insertTask(taskData)
        }
    }

    fun deleteTask(taskData: TaskData) {
        _tasks.value = _tasks.value.filterNot { it.createdOn == taskData.createdOn }
        viewModelScope.launch {
            useCaseContainer.deleteTaskUseCase.deleteTask(taskData)
        }
    }

    fun updateTask(taskData: TaskData) {
        _tasks.value = _tasks.value.map {
            if (it.createdOn == taskData.createdOn) taskData else it
        }
        viewModelScope.launch {
            useCaseContainer.updateTaskUseCase.updateTask(taskData)
        }
    }

    fun updateIsDone(taskData: TaskData) {
        val nextDone = !taskData.isDone
        _tasks.value = _tasks.value.map {
            if (it.createdOn == taskData.createdOn) it.copy(isDone = nextDone) else it
        }
        viewModelScope.launch {
            useCaseContainer.updateIsDoneUseCase.updateIsDone(taskData.createdOn, nextDone)
        }
    }

    fun updateOpenNewTaskDialogToEdit(isOpen: Boolean, forEdit: Boolean) {
        _openNewTaskDialogToEdit.value = isOpen to forEdit
    }

    fun updateSelectedTask(taskData: TaskData) {
        _selectedTask.value = taskData
    }

    fun makeOnboardingDone() {
        _isOnboardingDone.value = true
        viewModelScope.launch {
            useCaseContainer.userOnboardUseCase.doOnboarding()
        }
    }

    fun makeOnboardingUnDone() {
        _isOnboardingDone.value = false
    }

    fun triggerDataEvent(eventName: String, screenName: String) {
        workerFactory.createWorker(eventName, screenName)
    }
}