package com.deepak.githubprofileviewer.data

import com.deepak.githubprofileviewer.data.remote.GithubRepoDto
import com.deepak.githubprofileviewer.data.remote.GithubUserDto
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Extension function to convert GithubUserDto to UserInfo
 * Handy converter
 */
fun GithubUserDto.toUserInfo() = UserInfo(
    name = name ?: "",
    avatarUrl = avatarUrl ?: ""
)

/**
 * Extension function to convert GithubRepoDto to RepoDetails.
 * Maps the network DTO to a UI-friendly model
 */
fun GithubRepoDto.toRepoDetails() = RepoDetails(
    name = name ?: "",
    description = description ?: "Description not available.",
    language = language ?: "Not specified",
    updatedAt = updatedAt?.let { formatDate(it) } ?: "",
    stars = stargazersCount,
    watchersCount = watchersCount,
    forks = forksCount,
    openIssuesCount = openIssuesCount
)

/**
 * Formats the date string to a more readable format.
 * Format: MMM, DD YYYY Ex: Jan, 01 2025
 */
private fun formatDate(dateString: String): String {
    return try {
        val zonedDateTime = ZonedDateTime.parse(dateString)
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        "Updated on ${zonedDateTime.format(formatter)}"
    } catch (_: Exception) {
        dateString // In case if parsing fails, return the original string
    }
}
