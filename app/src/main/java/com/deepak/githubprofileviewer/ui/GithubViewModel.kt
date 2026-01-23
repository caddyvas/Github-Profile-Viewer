package com.deepak.githubprofileviewer.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.deepak.githubprofileviewer.R
import com.deepak.githubprofileviewer.data.exception.ApiException
import com.deepak.githubprofileviewer.data.repository.GithubRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Inherits from AndroidViewModel to get access to the application context.
 * Useful for strings.xml.
 */
class GithubViewModel(private val repository: GithubRepository, application: Application) :
    AndroidViewModel(application) {

    var uiState by mutableStateOf(GithubUiState())
        private set

    // calling this method, ui automatically updates with state
    fun searchUser(userId: String) {
        if (userId.isEmpty() || userId.isBlank()) {
            uiState =
                uiState.copy(error = getApplication<Application>().getString(R.string.error_user_id_empty))
            return
        }

        // involves network calls, so put it in viewModelScope to ensure the work is stopped when the lifecycle ends
        viewModelScope.launch {
            uiState =
                uiState.copy(isLoading = true, error = null, userInfo = null, repos = emptyList())
            try {
                // Use this if either API calls fail, catch will be reached, and crash will be avoided
                coroutineScope {
                    // Two independent APIs, make it faster using async
                    val userDeferred = async { repository.getUserInfo(userId) }
                    val reposDeferred = async { repository.getUserRepos(userId) }

                    val user = userDeferred.await()
                    val repos = reposDeferred.await()

                    val totalForks = repos.sumOf { it.forks }
                    uiState = uiState.copy(
                        isLoading = false,
                        userInfo = user,
                        repos = repos,
                        totalForksCount = totalForks
                    )
                }
            } catch (exception: ApiException) {
                val errorMessage = when (exception) {
                    is ApiException.UserNotFound -> getApplication<Application>().getString(R.string.error_user_not_found)
                    is ApiException.InternalServerError -> getApplication<Application>().getString(R.string.error_internal_server)
                    is ApiException.BadGateway -> getApplication<Application>().getString(R.string.error_bad_gateway)
                    is ApiException.ServiceUnavailable -> getApplication<Application>().getString(R.string.error_service_unavailable)
                }
                uiState = uiState.copy(isLoading = false, error = errorMessage)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    error = e.message
                        ?: getApplication<Application>().getString(R.string.error_unexpected)
                )
            }
        }
    }
}