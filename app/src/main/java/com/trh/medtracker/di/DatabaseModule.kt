package com.trh.medtracker.di

import android.content.Context
import androidx.room.Room
import com.trh.medtracker.data.local.database.AppDatabase
import com.trh.medtracker.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "trh_med_tracker.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideMedicationDao(database: AppDatabase): MedicationDao = database.medicationDao()

    @Provides
    fun provideDoseScheduleDao(database: AppDatabase): DoseScheduleDao = database.doseScheduleDao()

    @Provides
    fun provideDoseEventDao(database: AppDatabase): DoseEventDao = database.doseEventDao()

    @Provides
    fun provideLabResultDao(database: AppDatabase): LabResultDao = database.labResultDao()

    @Provides
    fun provideReferenceRangeDao(database: AppDatabase): ReferenceRangeDao = database.referenceRangeDao()

    @Provides
    fun provideAlertRuleDao(database: AppDatabase): AlertRuleDao = database.alertRuleDao()

    @Provides
    fun provideAppSettingsDao(database: AppDatabase): AppSettingsDao = database.appSettingsDao()
}