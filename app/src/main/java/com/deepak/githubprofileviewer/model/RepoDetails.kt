package com.deepak.githubprofileviewer.model

data class RepoDetails(
    val name: String,
    val description: String,
    val updatedAt: String,
    val stars: Int,
    val forks: Int,
    val language: String,
    val watchersCount: Int,
    val openIssuesCount: Int
)
