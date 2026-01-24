package com.deepak.githubprofileviewer.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.ui.theme.GithubProfileViewerTheme
import org.junit.Rule
import org.junit.Test

/**
 * This class is simple, stateless composable that just displays the data it's given, the test will
 * be very similar to the GithubInfoScreenTest.
 */
class RepoDetailScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun repoDetailScreen_displaysAllRepoInfo_correctly() {
        // Given
        val fakeRepo = RepoDetails(
            name = "My Technical Repository",
            description = "This is my technical repo for testing.",
            updatedAt = "Updated on Jan 23, 2026",
            stars = 123,
            forks = 45,
            language = "Kotlin",
            watchersCount = 67,
            openIssuesCount = 8
        )

        composeTestRule.setContent {
            GithubProfileViewerTheme {
                RepoDetailScreen(repo = fakeRepo, totalForks = 100, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("My Technical Repository").assertIsDisplayed()
        composeTestRule.onNodeWithText("This is my technical repo for testing.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Language: Kotlin").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stars: 123").assertIsDisplayed()
        composeTestRule.onNodeWithText("Watchers: 67").assertIsDisplayed()
        composeTestRule.onNodeWithText("Open Issues: 8").assertIsDisplayed()
        composeTestRule.onNodeWithText("Updated on Jan 23, 2026").assertIsDisplayed()
    }

    @Test
    fun repoDetailScreen_displaysStarBadgeColor_whenForksExceedThreshold() {
        // Given
        val fakeRepo = RepoDetails("a", "b", "c", 1, 1, "d", 1, 1)
        val expectedColor = Color(0xFFDC1D34)

        composeTestRule.setContent {
            GithubProfileViewerTheme {
                RepoDetailScreen(repo = fakeRepo, totalForks = 6000, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("Total Forks Across All Repos: 6000")
            .assert(hasTextColor(expectedColor))
    }

    @Test
    fun repoDetailScreen_displaysDefaultColor_whenForksAreBelowThreshold() {
        // Given
        val fakeRepo = RepoDetails("a", "b", "c", 1, 1, "d", 1, 1)
        val expectedColor = Color.Black

        composeTestRule.setContent {
            GithubProfileViewerTheme {
                RepoDetailScreen(repo = fakeRepo, totalForks = 4999, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("Total Forks Across All Repos: 4999")
            .assert(hasTextColor(expectedColor))
    }
}

/**
 * Helper function to assert text color in Jetpack Compose UI tests.
 * It checks the color from the actual TextLayoutResult used to draw the text.
 */
private fun hasTextColor(color: Color): SemanticsMatcher {
    return SemanticsMatcher("has text color '$color'") { node ->
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        val success = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)
            ?.action?.invoke(textLayoutResults)

        if (success != true || textLayoutResults.isEmpty()) {
            return@SemanticsMatcher false
        }

        textLayoutResults.first().layoutInput.style.color == color
    }
}