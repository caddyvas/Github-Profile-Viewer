package com.deepak.githubprofileviewer.data.repository

import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo

/**
 * This class gets called by the ViewModel
 */
interface GithubRepository {
    suspend fun getUserInfo(userId: String): UserInfo
    suspend fun getUserRepos(userId: String): List<RepoDetails>
}