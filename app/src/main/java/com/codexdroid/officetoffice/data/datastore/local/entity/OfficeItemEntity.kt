package com.codexdroid.officetoffice.data.datastore.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.codexdroid.officetoffice.data.model.OfficeItemData

@Entity(tableName = "office_item_table")
data class OfficeItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val tag: String,
    val isPacked: Boolean = false,
    val createdOn: Long = System.currentTimeMillis()
) {
    fun toOfficeItemData() = OfficeItemData(
        id = id,
        name = name,
        tag = tag,
        isPacked = isPacked,
        createdOn = createdOn
    )
}
