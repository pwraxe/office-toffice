package com.codexdroid.officetoffice.data.datastore.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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
    entities = [
        TaskEntity::class,
        ReminderEntity::class,
        OfficeItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun officeItemDao(): OfficeItemDao

    companion object {
        @Volatile
        private var DB_INSTANCE: TaskDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminder_table` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `workId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `scheduledAt` INTEGER NOT NULL,
                        `isPeriodic` INTEGER NOT NULL,
                        `createdOn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `office_item_table` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `isPacked` INTEGER NOT NULL,
                        `createdOn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabaseInstance(context: Context): TaskDatabase {
            synchronized(this) {
                if (DB_INSTANCE == null) {
                    DB_INSTANCE = Room
                        .databaseBuilder(
                            context.applicationContext,
                            TaskDatabase::class.java,
                            name = "db_task"
                        )
                        .addMigrations(MIGRATION_1_2)
                        .build()
                }
                return DB_INSTANCE!!
            }
        }
    }
}