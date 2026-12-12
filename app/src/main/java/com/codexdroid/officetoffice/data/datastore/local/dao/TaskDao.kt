package com.codexdroid.officetoffice.data.datastore.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.codexdroid.officetoffice.data.datastore.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Query("SELECT * FROM task_table ORDER BY createdOn DESC")
    fun readTasks(): Flow<List<TaskEntity>>

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE task_table SET isDone = :isDone WHERE createdOn = :createdOn")
    suspend fun updateIsDone(createdOn: Long, isDone: Boolean)

    @Delete
    suspend fun deleteTask(task: TaskEntity)
}
