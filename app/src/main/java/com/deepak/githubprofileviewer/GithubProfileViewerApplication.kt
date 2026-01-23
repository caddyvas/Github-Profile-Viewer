package com.deepak.githubprofileviewer

import android.app.Application
import com.deepak.githubprofileviewer.common.GenericCrashHandler

/**
 * Entry point for the entire application.
 *
 * To set up app-wide components, do it here
 */
class GithubProfileViewerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Default crash handler for the application
        Thread.setDefaultUncaughtExceptionHandler(GenericCrashHandler())
    }
}
