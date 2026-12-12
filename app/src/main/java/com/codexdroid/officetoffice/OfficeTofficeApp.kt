package com.codexdroid.officetoffice

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.codexdroid.officetoffice.data.datastore.workers.WorkManagerSetup
import com.codexdroid.officetoffice.data.preferences.SharePreference
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class OfficeTofficeApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        SharePreference.init(this)
        WorkManagerSetup.scheduleDailyReset(this)
    }
}
