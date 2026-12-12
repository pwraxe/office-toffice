package com.codexdroid.officetoffice.data.datastore.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.codexdroid.officetoffice.data.datastore.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminder_table ORDER BY scheduledAt ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("DELETE FROM reminder_table WHERE id = :id")
    suspend fun deleteReminderById(id: Int)

    @Query("DELETE FROM reminder_table WHERE workId = :workId")
    suspend fun deleteReminderByWorkId(workId: String)
}
