package com.deepak.githubprofileviewer.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Following elements match Github's JSON response
 */
data class GithubUserDto(
    val name: String?,
    val avatarUrl: String?
)

data class GithubRepoDto(
    val name: String?,
    val description: String?,
    val updatedAt: String?,
    val stargazersCount: Int,
    val forksCount: Int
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