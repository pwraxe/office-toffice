package com.codexdroid.officetoffice.data.datastore.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.codexdroid.officetoffice.data.model.ReminderData

@Entity(tableName = "reminder_table")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val workId: String,
    val title: String,
    val description: String,
    val scheduledAt: Long,
    val isPeriodic: Boolean = false,
    val createdOn: Long = System.currentTimeMillis()
) {
    fun toReminderData() = ReminderData(
        id = id,
        workId = workId,
        title = title,
        description = description,
        scheduledAt = scheduledAt,
        isPeriodic = isPeriodic,
        createdOn = createdOn
    )
}
