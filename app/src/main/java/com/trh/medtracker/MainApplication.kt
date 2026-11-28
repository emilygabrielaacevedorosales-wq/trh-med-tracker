package com.trh.medtracker

import android.app.Application
import androidx.room.Room
import com.trh.medtracker.BuildConfig
import com.trh.medtracker.data.local.database.AppDatabase
import com.trh.medtracker.di.DatabaseModule
import com.trh.medtracker.di.NetworkModule
import com.trh.medtracker.di.RepositoryModule
import com.trh.medtracker.di.SchedulerModule
import com.trh.medtracker.di.WorkManagerModule
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

@HiltAndroidApp
class MainApplication : Application() {

    @Inject
    lateinit var appDatabase: AppDatabase

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            timber.log.Timber.plant(timber.log.Timber.DebugTree())
        } else {
            timber.log.Timber.plant(CrashReportingTree())
        }

        // Pre-warm database
        preWarmDatabase()
    }

    private fun preWarmDatabase() {
        // Touch database to initialize it early
        appDatabase.openHelper.writableDatabase
    }

    private class CrashReportingTree : timber.log.Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority == android.util.Log.ERROR) {
                // TODO: Send to crash reporting service (Sentry, Firebase Crashlytics, etc.)
                // Crashlytics.recordException(t ?: Exception(message))
            }
        }
    }
}

@dagger.hilt.InstallIn(SingletonComponent::class)
@dagger.Module(
    includes = [
        DatabaseModule::class,
        NetworkModule::class,
        RepositoryModule::class,
        SchedulerModule::class,
        WorkManagerModule::class
    ]
)
interface AppModule