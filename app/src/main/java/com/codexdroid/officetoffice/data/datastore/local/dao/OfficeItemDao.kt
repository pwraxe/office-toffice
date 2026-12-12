package com.codexdroid.officetoffice.data.datastore.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.codexdroid.officetoffice.data.datastore.local.entity.OfficeItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficeItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: OfficeItemEntity)

    @Query("SELECT * FROM office_item_table ORDER BY createdOn DESC")
    fun observeItems(): Flow<List<OfficeItemEntity>>

    @Query("UPDATE office_item_table SET isPacked = :isPacked WHERE id = :id")
    suspend fun updatePacked(id: Int, isPacked: Boolean)

    @Query("UPDATE office_item_table SET isPacked = 0")
    suspend fun unpackAll()

    @Query("DELETE FROM office_item_table WHERE id = :id")
    suspend fun deleteItem(id: Int)
}
