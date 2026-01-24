package com.deepak.githubprofileviewer.data

import com.deepak.githubprofileviewer.data.remote.GithubRepoDto
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * This class will use backticks for descriptive, sentence style test naming.
 */
class MappersTest {

    @Test
    fun `toRepoDetails with valid date to see if string formats date correctly`() {
        // Given
        val dto = GithubRepoDto(
            name = "Test Repo",
            description = "Test Desc",
            language = "Kotlin",
            updatedAt = "2025-08-29T22:47:11Z", // Give a valid ISO date string
            stargazersCount = 1,
            watchersCount = 1,
            forksCount = 1,
            openIssuesCount = 1
        )

        // When
        val details = dto.toRepoDetails()

        // Then
        assertEquals("Updated on Aug 29, 2025", details.updatedAt)
    }

    @Test
    fun `toRepoDetails with null date check to see if it returns empty string`() {
        // Given
        val dto = GithubRepoDto(
            name = "Test Repo",
            description = "Test Desc",
            language = "Kotlin",
            updatedAt = null, // Null date string
            stargazersCount = 1,
            watchersCount = 1,
            forksCount = 1,
            openIssuesCount = 1
        )

        // When
        val details = dto.toRepoDetails()

        // Then
        assertEquals("", details.updatedAt)
    }
}
