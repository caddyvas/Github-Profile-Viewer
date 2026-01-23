package com.deepak.githubprofileviewer.ui.navigation

/**
 * A sealed class to correctly build / pass the route string ($repoName) in one reliable place
 * Exhaustive pattern-matching may be used in future
 */
sealed class ScreenRoutes(val route: String) {
    object Profile : ScreenRoutes("profile")
    object RepoDetail : ScreenRoutes("repoDetail/{repoName}") {
        fun createRoute(repoName: String) = "repoDetail/$repoName"
    }
}
