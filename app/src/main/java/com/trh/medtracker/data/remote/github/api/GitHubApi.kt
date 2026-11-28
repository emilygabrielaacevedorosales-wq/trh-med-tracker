package com.trh.medtracker.data.remote.github.api

import com.trh.medtracker.data.remote.github.model.GitHubAsset
import com.trh.medtracker.data.remote.github.model.GitHubRelease
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface GitHubApi {

    @Headers("Accept: application/vnd.github+json")
    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<GitHubRelease>

    @Headers("Accept: application/vnd.github+json")
    @GET("repos/{owner}/{repo}/releases/tags/{tag}")
    suspend fun getReleaseByTag(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("tag") tag: String
    ): Response<GitHubRelease>

    @Headers("Accept: application/vnd.github+json")
    @GET("repos/{owner}/{repo}/releases")
    suspend fun getAllReleases(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @retrofit2.http.Query("per_page") perPage: Int = 10
    ): Response<List<GitHubRelease>>

    // Asset download - returns raw bytes
    @GET
    suspend fun downloadAsset(
        @retrofit2.http.Url url: String
    ): Response<okhttp3.ResponseBody>

    // For downloading YAML/JSON files directly from release assets
    @Headers("Accept: application/x-yaml")
    @GET
    suspend fun downloadYaml(
        @retrofit2.http.Url url: String
    ): Response<okhttp3.ResponseBody>

    @Headers("Accept: application/json")
    @GET
    suspend fun downloadJson(
        @retrofit2.http.Url url: String
    ): Response<okhttp3.ResponseBody>
}

/**
 * GitHub repository configuration.
 * Point to your releases repo containing reference data.
 */
data class GitHubConfig(
    val owner: String = "trh-health",           // Organization/user
    val repo: String = "reference-data",        // Repository name
    val releaseTag: String? = null,             // Specific tag, null = latest
    val rangesAssetName: String = "ranges.yaml",
    val alertsAssetName: String = "alerts.yaml",
    val findingsAssetName: String = "findings.json",
    val token: String? = null                   // Optional PAT for private repos/higher rate limits
)