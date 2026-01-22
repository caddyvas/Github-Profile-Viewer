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
    description = description ?: "",
    updatedAt = updatedAt ?: "",
    stars = stargazersCount,
    forks = forksCount
)
