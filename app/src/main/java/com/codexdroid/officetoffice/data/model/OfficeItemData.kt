package com.codexdroid.officetoffice.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.codexdroid.officetoffice.data.datastore.local.entity.OfficeItemEntity

@Keep
@Immutable
data class OfficeItemData(
    val id: Int = 0,
    val name: String = "",
    val tag: String = "Work",
    val isPacked: Boolean = false,
    val createdOn: Long = System.currentTimeMillis()
) {
    fun toEntity() = OfficeItemEntity(
        id = id,
        name = name,
        tag = tag,
        isPacked = isPacked,
        createdOn = createdOn
    )
}
