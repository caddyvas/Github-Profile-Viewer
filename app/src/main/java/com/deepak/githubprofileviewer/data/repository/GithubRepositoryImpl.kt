package com.deepak.githubprofileviewer.data.repository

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

    override suspend fun getUserInfo(userId: String): UserInfo {
        return api.getUser(userId).toUserInfo()
    }

    override suspend fun getUserRepos(userId: String): List<RepoDetails> {
        return api.getUserRepos(userId).map { it.toRepoDetails() }
    }
}