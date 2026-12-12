package com.codexdroid.officetoffice.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.codexdroid.officetoffice.data.datastore.local.entity.ReminderEntity

@Keep
@Immutable
data class ReminderData(
    val id: Int = 0,
    val workId: String = "",
    val title: String = "",
    val description: String = "",
    val scheduledAt: Long = 0L,
    val isPeriodic: Boolean = false,
    val createdOn: Long = System.currentTimeMillis()
) {
    fun toEntity() = ReminderEntity(
        id = id,
        workId = workId,
        title = title,
        description = description,
        scheduledAt = scheduledAt,
        isPeriodic = isPeriodic,
        createdOn = createdOn
    )
}
