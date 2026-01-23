package com.deepak.githubprofileviewer.common

import android.util.Log

/***
 * Generic crash handler for the application.
 * Future Implementation: To be sent to a remote logging service
 * Ex: Firebase Crashlytics to track and analyze crashes.
 */
class GenericCrashHandler : Thread.UncaughtExceptionHandler {

    private val tag = GenericCrashHandler::class.java.simpleName
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, exception: Throwable) {
        // Log the exception
        Log.e(tag, "An uncaught exception occurred: ", exception)

        // Pass the exception to the default handler, which will terminate the app or exits cleanly
        defaultHandler?.uncaughtException(thread, exception)
    }
}
