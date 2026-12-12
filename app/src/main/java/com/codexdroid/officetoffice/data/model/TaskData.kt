package com.codexdroid.officetoffice.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.codexdroid.officetoffice.data.datastore.local.entity.TaskEntity

@Keep
@Immutable
data class TaskData(
    val id: Int = 0,
    val task: String = "",
    val createdOn: Long = System.currentTimeMillis(),
    val isDone: Boolean = false
) {
    fun toTaskEntity() = TaskEntity(
        id = id,
        task = task,
        createdOn = createdOn,
        isDone = isDone
    )

    fun updateIsDone(isDone: Boolean) = copy(isDone = isDone)
}
