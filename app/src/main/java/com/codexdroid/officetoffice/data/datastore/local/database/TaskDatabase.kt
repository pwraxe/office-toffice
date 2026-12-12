package com.codexdroid.officetoffice.data.datastore.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.codexdroid.officetoffice.data.datastore.local.dao.OfficeItemDao
import com.codexdroid.officetoffice.data.datastore.local.dao.ReminderDao
import com.codexdroid.officetoffice.data.datastore.local.dao.TaskDao
import com.codexdroid.officetoffice.data.datastore.local.entity.OfficeItemEntity
import com.codexdroid.officetoffice.data.datastore.local.entity.ReminderEntity
import com.codexdroid.officetoffice.data.datastore.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, ReminderEntity::class, OfficeItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun officeItemDao(): OfficeItemDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminder_table` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `workId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `scheduledAt` INTEGER NOT NULL,
                        `isPeriodic` INTEGER NOT NULL DEFAULT 0,
                        `createdOn` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `office_item_table` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `isPacked` INTEGER NOT NULL DEFAULT 0,
                        `createdOn` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
