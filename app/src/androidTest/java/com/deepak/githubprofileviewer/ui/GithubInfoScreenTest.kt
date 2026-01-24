package com.deepak.githubprofileviewer.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import com.deepak.githubprofileviewer.ui.theme.GithubProfileViewerTheme
import org.junit.Rule
import org.junit.Test

/**
 * Not using old UI Espresso. Using Compose UI Testing, GithubInfoScreen() is stateless, so
 * working with state to verify that the UI correctly displays the given state.
 */
class GithubInfoScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun githubInfoScreen_displaysUserData_whenStateIsSuccess() {
        // Given
        val fakeUiState = GithubUiState(
            userInfo = UserInfo(
                name = "DeepakRajendran",
                avatarUrl = ""
            ),
            repos = listOf(
                RepoDetails("My Technical Repo", "SampleDescription", "", 1, 1, "", 1, 1)
            )
        )

        composeTestRule.setContent {
            GithubProfileViewerTheme {
                GithubInfoScreen(
                    uiState = fakeUiState,
                    onSearch = {},
                    onRepoClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("DeepakRajendran").assertIsDisplayed()
        composeTestRule.onNodeWithText("My Technical Repo").assertIsDisplayed()
    }

    @Test
    fun githubInfoScreen_displaysError_whenStateIsError() {
        // Given
        val errorMessage = "User not found. Please check the username and try again."
        val fakeUiState = GithubUiState(
            error = errorMessage
        )

        composeTestRule.setContent {
            GithubProfileViewerTheme {
                GithubInfoScreen(
                    uiState = fakeUiState,
                    onSearch = {},
                    onRepoClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }

    @Test
    fun githubInfoScreen_searchButtonIsDisabledAndEnabled_basedOnSearchInput() {
        // When
        composeTestRule.setContent {
            GithubProfileViewerTheme {
                GithubInfoScreen(
                    uiState = GithubUiState(), // Start with an empty state
                    onSearch = {},
                    onRepoClick = {}
                )
            }
        }

        // Find the button by its text and assert it is not enabled.
        composeTestRule.onNodeWithText("SEARCH").assertIsNotEnabled()

        // When user types something in search field
        composeTestRule.onNodeWithTag("SearchTextField").performTextInput("deepak")

        // The button is enabled
        composeTestRule.onNodeWithText("SEARCH").assertIsEnabled()
    }


    @Test
    fun githubInfoScreen_checkKeyboardHides_onSearchClick() {
        composeTestRule.setContent {
            GithubProfileViewerTheme {
                GithubInfoScreen(
                    uiState = GithubUiState(),
                    onSearch = {},
                    onRepoClick = {}
                )
            }
        }

        val searchField = composeTestRule.onNodeWithTag("SearchTextField")

        // User types and search field has focus
        searchField.performTextInput("deepak")

        // Search button is clicked
        composeTestRule.onNodeWithText("SEARCH").performClick()

        // The text field should no longer be focused, keyboard is hidden.
        searchField.assertIsNotFocused() // removes the clearFocus
    }
}