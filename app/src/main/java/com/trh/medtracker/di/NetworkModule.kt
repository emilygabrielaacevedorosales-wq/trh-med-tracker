package com.trh.medtracker.di

import com.trh.medtracker.data.remote.github.api.GitHubApi
import com.trh.medtracker.data.remote.github.api.GitHubConfig
import com.trh.medtracker.data.remote.github.GitHubRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/vnd.github+json".toMediaType()))
            .addConverterFactory(json.asConverterFactory("application/x-yaml".toMediaType()))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideGitHubApi(retrofit: Retrofit): GitHubApi = retrofit.create(GitHubApi::class.java)

    @Provides
    @Singleton
    fun provideGitHubConfig(): GitHubConfig {
        return GitHubConfig(
            owner = "trh-health",
            repo = "reference-data",
            token = System.getenv("GITHUB_TOKEN") // Optional PAT
        )
    }

    @Provides
    @Singleton
    fun provideGitHubRepository(
        api: GitHubApi,
        config: GitHubConfig
    ): GitHubRepository = GitHubRepository(api, config)
}