package com.deepak.githubprofileviewer.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Following elements match Github's JSON response
 *
 * Using Gson serialization to parse the JSON response and to
 * maintain proper naming conventions.
 */
data class GithubUserDto(
    @SerializedName("login")
    val name: String?,
    @SerializedName("avatar_url")
    val avatarUrl: String?
)

data class GithubRepoDto(
    val name: String?,
    val description: String?,
    val language: String?,
    @SerializedName("updated_at")
    val updatedAt: String?,
    @SerializedName("stargazers_count")
    val stargazersCount: Int,
    @SerializedName("watchers_count")
    val watchersCount: Int,
    @SerializedName("forks_count")
    val forksCount: Int,
    @SerializedName("open_issues_count")
    val openIssuesCount: Int
)

interface GithubApiService {
    @GET("users/{userId}")
    suspend fun getUser(
        @Path("userId") userId: String
    ): GithubUserDto

    @GET("users/{userId}/repos")
    suspend fun getUserRepos(
        @Path("userId") userId: String
    ): List<GithubRepoDto>
}
