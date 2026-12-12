package com.codexdroid.officetoffice.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codexdroid.officetoffice.data.datastore.DataStoreManager
import com.codexdroid.officetoffice.data.datastore.workers.WorkerFactory
import com.codexdroid.officetoffice.data.model.OfficeItemData
import com.codexdroid.officetoffice.data.model.ReminderData
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.domain.repository.TaskRepository
import com.codexdroid.officetoffice.domain.repository.TimeRepository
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
    private val taskRepository: TaskRepository,
    private val timeRepository: TimeRepository,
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

    private val _reminders = MutableStateFlow<List<ReminderData>>(emptyList())
    val reminders = _reminders.asStateFlow()

    private val _officeItems = MutableStateFlow<List<OfficeItemData>>(emptyList())
    val officeItems = _officeItems.asStateFlow()

    private val _itemTags = MutableStateFlow(DataStoreManager.DEFAULT_ITEM_TAGS)
    val itemTags = _itemTags.asStateFlow()

    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()

    private val _isOnboardingDone = MutableStateFlow(true)
    val isOnboardingDone = _isOnboardingDone.asStateFlow()

    private val _openNewTaskDialogToEdit = MutableStateFlow(false to false)
    val openNewTaskDialogToEdit = _openNewTaskDialogToEdit.asStateFlow()

    private val _selectedTask = MutableStateFlow(TaskData())
    val selectedTask = _selectedTask.asStateFlow()

    private val _pendingReminderPrefill = MutableStateFlow<Pair<String, String>?>(null)
    val pendingReminderPrefill = _pendingReminderPrefill.asStateFlow()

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
        viewModelScope.launch {
            timeRepository.getUsername().collectLatest {
                _username.value = it
            }
        }
        viewModelScope.launch {
            timeRepository.getAllTags().collectLatest {
                _itemTags.value = it
            }
        }
        viewModelScope.launch {
            taskRepository.observeReminders().collectLatest {
                _reminders.value = it
            }
        }
        viewModelScope.launch {
            taskRepository.observeOfficeItems().collectLatest {
                _officeItems.value = it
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

    fun renewTask(taskData: TaskData) {
        val renewed = TaskData(
            id = 0,
            task = taskData.task,
            createdOn = System.currentTimeMillis(),
            isDone = false
        )
        insertTask(renewed)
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

    fun saveUsername(name: String) {
        val clean = name.trim()
        _username.value = clean
        viewModelScope.launch {
            timeRepository.saveUsername(clean)
        }
    }

    fun addCustomTag(tag: String) {
        viewModelScope.launch {
            timeRepository.addCustomTag(tag)
        }
    }

    fun saveScheduledReminder(reminder: ReminderData) {
        viewModelScope.launch {
            taskRepository.insertReminder(reminder)
        }
    }

    fun deleteScheduledReminder(id: Int) {
        viewModelScope.launch {
            taskRepository.deleteReminder(id)
        }
    }

    fun addOfficeItem(name: String, tag: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val item = OfficeItemData(
            id = 0,
            name = clean,
            tag = tag,
            isPacked = false,
            createdOn = System.currentTimeMillis()
        )
        viewModelScope.launch {
            taskRepository.insertOfficeItem(item)
        }
    }

    fun toggleOfficeItemPacked(item: OfficeItemData) {
        viewModelScope.launch {
            taskRepository.updateOfficeItemPacked(item.id, !item.isPacked)
        }
    }

    fun unpackAllOfficeItems() {
        viewModelScope.launch {
            taskRepository.unpackAllOfficeItems()
        }
    }

    fun deleteOfficeItem(item: OfficeItemData) {
        viewModelScope.launch {
            taskRepository.deleteOfficeItem(item.id)
        }
    }

    fun setPendingReminderPrefill(title: String, description: String) {
        _pendingReminderPrefill.value = title to description
    }

    fun clearPendingReminderPrefill() {
        _pendingReminderPrefill.value = null
    }

    fun triggerDataEvent(eventName: String, screenName: String) {
        workerFactory.createWorker(eventName, screenName)
    }
}
