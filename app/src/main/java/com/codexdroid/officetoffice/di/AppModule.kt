package com.codexdroid.officetoffice.di

import android.content.Context
import androidx.room.Room
import com.codexdroid.officetoffice.data.datastore.DataStoreManager
import com.codexdroid.officetoffice.data.datastore.local.dao.OfficeItemDao
import com.codexdroid.officetoffice.data.datastore.local.dao.ReminderDao
import com.codexdroid.officetoffice.data.datastore.local.dao.TaskDao
import com.codexdroid.officetoffice.data.datastore.local.database.TaskDatabase
import com.codexdroid.officetoffice.data.datastore.workers.WorkerFactory
import com.codexdroid.officetoffice.data.repository.TaskRepositoryImpl
import com.codexdroid.officetoffice.data.repository.TimeRepositoryImpl
import com.codexdroid.officetoffice.domain.repository.TaskRepository
import com.codexdroid.officetoffice.domain.repository.TimeRepository
import com.codexdroid.officetoffice.domain.usecase.DeleteTaskUseCase
import com.codexdroid.officetoffice.domain.usecase.GetCheckInTimeUseCase
import com.codexdroid.officetoffice.domain.usecase.GetCheckOutTimeUseCase
import com.codexdroid.officetoffice.domain.usecase.InsertTaskUseCase
import com.codexdroid.officetoffice.domain.usecase.ReadTasksUseCase
import com.codexdroid.officetoffice.domain.usecase.SaveCheckInTimeUseCase
import com.codexdroid.officetoffice.domain.usecase.SaveCheckOutTimeUseCase
import com.codexdroid.officetoffice.domain.usecase.UpdateIsDoneUseCase
import com.codexdroid.officetoffice.domain.usecase.UpdateTaskUseCase
import com.codexdroid.officetoffice.domain.usecase.UseCaseContainer
import com.codexdroid.officetoffice.domain.usecase.UserOnboardUseCase
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager =
        DataStoreManager(context)

    @Provides
    @Singleton
    fun provideTaskDatabase(@ApplicationContext context: Context): TaskDatabase =
        Room.databaseBuilder(context, TaskDatabase::class.java, "task_database")
            .addMigrations(TaskDatabase.MIGRATION_1_2)
            .build()

    @Provides
    @Singleton
    fun provideTaskDao(database: TaskDatabase): TaskDao = database.taskDao()

    @Provides
    @Singleton
    fun provideReminderDao(database: TaskDatabase): ReminderDao = database.reminderDao()

    @Provides
    @Singleton
    fun provideOfficeItemDao(database: TaskDatabase): OfficeItemDao = database.officeItemDao()

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskDao: TaskDao,
        reminderDao: ReminderDao,
        officeItemDao: OfficeItemDao
    ): TaskRepository = TaskRepositoryImpl(taskDao, reminderDao, officeItemDao)

    @Provides
    @Singleton
    fun provideTimeRepository(dataStoreManager: DataStoreManager): TimeRepository =
        TimeRepositoryImpl(dataStoreManager)

    @Provides
    @Singleton
    fun provideUseCaseContainer(
        taskRepository: TaskRepository,
        timeRepository: TimeRepository
    ): UseCaseContainer = UseCaseContainer(
        getCheckInTimeUseCase = GetCheckInTimeUseCase(timeRepository),
        saveCheckInTimeUseCase = SaveCheckInTimeUseCase(timeRepository),
        getCheckOutTimeUseCase = GetCheckOutTimeUseCase(timeRepository),
        saveCheckOutTimeUseCase = SaveCheckOutTimeUseCase(timeRepository),
        readTasksUseCase = ReadTasksUseCase(taskRepository),
        insertTaskUseCase = InsertTaskUseCase(taskRepository),
        updateTaskUseCase = UpdateTaskUseCase(taskRepository),
        updateIsDoneUseCase = UpdateIsDoneUseCase(taskRepository),
        deleteTaskUseCase = DeleteTaskUseCase(taskRepository),
        userOnboardUseCase = UserOnboardUseCase(timeRepository)
    )

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore? =
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    @Provides
    @Singleton
    fun provideWorkerFactory(@ApplicationContext context: Context): WorkerFactory =
        WorkerFactory(context)
}
