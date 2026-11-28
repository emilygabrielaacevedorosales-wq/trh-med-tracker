package com.trh.medtracker.di

import com.trh.medtracker.domain.scheduler.DoseScheduler
import com.trh.medtracker.domain.scheduler.SchedulerConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SchedulerModule {

    @Provides
    @Singleton
    fun provideSchedulerConfig(): SchedulerConfig = SchedulerConfig()

    @Provides
    @Singleton
    fun provideDoseScheduler(config: SchedulerConfig): DoseScheduler = DoseScheduler(config)
}