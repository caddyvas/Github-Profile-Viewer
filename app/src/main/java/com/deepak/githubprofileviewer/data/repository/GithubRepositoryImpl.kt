package com.deepak.githubprofileviewer.data.repository

import android.util.Log
import com.deepak.githubprofileviewer.data.exception.ApiException
import com.deepak.githubprofileviewer.data.remote.GithubApiService
import com.deepak.githubprofileviewer.data.remote.HttpErrorConstants.BAD_GATEWAY
import com.deepak.githubprofileviewer.data.remote.HttpErrorConstants.ERROR_NOT_FOUND
import com.deepak.githubprofileviewer.data.remote.HttpErrorConstants.INTERNAL_SERVER_ERROR
import com.deepak.githubprofileviewer.data.remote.HttpErrorConstants.SERVICE_UNAVAILABLE
import com.deepak.githubprofileviewer.data.toRepoDetails
import com.deepak.githubprofileviewer.data.toUserInfo
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import retrofit2.HttpException

/**
 * Implementation of GithubRepository that fetches data from the remote
 * GithubApiService and maps it to the app's domain models.
 */
class GithubRepositoryImpl(private val api: GithubApiService) : GithubRepository {

    private val tag = GithubRepositoryImpl::class.java.simpleName

    override suspend fun getUserInfo(userId: String): UserInfo {
        val userInfo = safeApiCall { api.getUser(userId) }
        Log.d(tag, "User Info Response: $userInfo")
        return userInfo.toUserInfo()
    }

    override suspend fun getUserRepos(userId: String): List<RepoDetails> {
        val repos = safeApiCall { api.getUserRepos(userId) }
        Log.d(tag, "User Repos Response: $repos")
        return repos.map { it.toRepoDetails() }
    }

    /**
     * Helper function in higher order function type to handle exceptions for all API calls.
     */
    private suspend fun <T> safeApiCall(apiCall: suspend () -> T): T {
        try {
            return apiCall()
        } catch (exception: HttpException) {
            when (exception.code()) {
                ERROR_NOT_FOUND -> throw ApiException.UserNotFound("User not found")
                INTERNAL_SERVER_ERROR -> throw ApiException.InternalServerError("An unexpected server error occurred")
                BAD_GATEWAY -> throw ApiException.BadGateway("A server error occurred. Please try again later.")
                SERVICE_UNAVAILABLE -> throw ApiException.ServiceUnavailable("Service temporarily unavailable. Please try again later.")
                else -> throw exception
            }
        }
    }
}
