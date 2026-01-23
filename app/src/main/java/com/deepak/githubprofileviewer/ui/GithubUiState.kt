package com.deepak.githubprofileviewer.ui

import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo

/**
 * Class contains the UI state that is preserved across configuration changes
 * Works best with a single immutable state object.
 */
data class GithubUiState(
    val isLoading: Boolean = false,
    val userInfo: UserInfo? = null,
    val repos: List<RepoDetails> = emptyList(),
    val error: String? = null,
    val totalForksCount: Int = 0
)
