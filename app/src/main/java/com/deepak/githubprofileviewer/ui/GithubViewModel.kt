package com.deepak.githubprofileviewer.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepak.githubprofileviewer.data.repository.GithubRepository
import kotlinx.coroutines.launch

class GithubViewModel(private val repository: GithubRepository) : ViewModel() {

    var uiState by mutableStateOf(GithubUiState())
        private set

    // calling this method, ui automatically updates with state
    fun searchUser(userId: String) {
        if (userId.isEmpty() || userId.isBlank()) {
            uiState = uiState.copy(error = "User ID cannot be empty or blank")
            return
        }

        // involves network calls, so put it in viewModelScope to ensure the work is stopped when the lifecycle ends
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)
            try {
                val user = repository.getUserInfo(userId)
                val repos = repository.getUserRepos(userId)
                uiState = GithubUiState(
                    isLoading =
                        false, userInfo = user, repos = repos
                )
            } catch (e: Exception) {
                uiState =
                    GithubUiState(isLoading = false, error = e.message ?: "Error occurred!")
            }
        }
    }
}