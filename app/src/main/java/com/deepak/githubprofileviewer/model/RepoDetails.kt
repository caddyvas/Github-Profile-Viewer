package com.deepak.githubprofileviewer.model

/**
 * Data class representing Github repository details
 * of a corresponding user.
 */
data class RepoDetails(
    val name: String,
    val description: String,
    val updatedAt: String,
    val stars: Int,
    val forks: Int
)