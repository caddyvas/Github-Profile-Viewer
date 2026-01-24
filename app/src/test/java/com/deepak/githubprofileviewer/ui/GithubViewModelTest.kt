package com.deepak.githubprofileviewer.ui

import android.app.Application
import com.deepak.githubprofileviewer.R
import com.deepak.githubprofileviewer.data.exception.ApiException
import com.deepak.githubprofileviewer.data.repository.GithubRepository
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class GithubViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: GithubViewModel
    private lateinit var repository: GithubRepository
    private lateinit var application: Application

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        application = mockk(relaxed = true)
        viewModel = GithubViewModel(repository, application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `searchUser success - updates uiState with user and repos`() = runTest(testDispatcher) {
        // Given
        val userId = "testUser"
        val fakeUserInfo = UserInfo("deepak", "url")
        val fakeRepos = listOf(RepoDetails("Repo1", "Desc1", "", 10, 5, "Kotlin", 1, 1))
        coEvery { repository.getUserInfo(userId) } returns fakeUserInfo
        coEvery { repository.getUserRepos(userId) } returns fakeRepos

        // When
        viewModel.searchUser(userId)
        //  Advance the dispatcher to execute the coroutine in the ViewModel. Fixes the race condition
        advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState
        assertEquals(false, finalState.isLoading)
        assertEquals(fakeUserInfo, finalState.userInfo)
        assertEquals(fakeRepos, finalState.repos)
        assertEquals(5, finalState.totalForksCount)
    }

    @Test
    fun `searchUser failure - sets user not found error`() = runTest(testDispatcher) {
        // Given
        val userId = "non-existing-user"
        val expectedErrorMessage = "User not found error message"
        coEvery { repository.getUserInfo(any()) } throws ApiException.UserNotFound("User not found")
        coEvery { repository.getUserRepos(any()) } throws ApiException.UserNotFound("User not found")
        every { application.getString(R.string.error_user_not_found) } returns expectedErrorMessage

        // When
        viewModel.searchUser(userId)
        // Advance the dispatcher to execute the coroutine in the ViewModel. Fixes the race condition
        advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState
        assertEquals(false, finalState.isLoading)
        assertEquals(expectedErrorMessage, finalState.error)
        assertEquals(null, finalState.userInfo)
    }
}