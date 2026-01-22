package com.deepak.githubprofileviewer.data.repository

import android.util.Log
import com.deepak.githubprofileviewer.data.remote.GithubApiService
import com.deepak.githubprofileviewer.data.toRepoDetails
import com.deepak.githubprofileviewer.data.toUserInfo
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo

/**
 * Implementation of GithubRepository that fetches data from the remote
 * GithubApiService and maps it to the app's domain models.
 */
class GithubRepositoryImpl(private val api: GithubApiService) : GithubRepository {

    private val tag = GithubRepositoryImpl::class.java.simpleName

    override suspend fun getUserInfo(userId: String): UserInfo {
        val userInfo = api.getUser(userId)
        Log.d(tag, "User Info Response: $userInfo")
        return userInfo.toUserInfo()
    }

    override suspend fun getUserRepos(userId: String): List<RepoDetails> {
        val repos = api.getUserRepos(userId)
        Log.d(tag, "User Repos Response: $repos")
        return repos.map { it.toRepoDetails() }
    }
}