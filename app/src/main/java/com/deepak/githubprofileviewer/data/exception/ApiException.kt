package com.deepak.githubprofileviewer.data.exception

sealed class ApiException(message: String) : Exception(message) {
    class UserNotFound(message: String) : ApiException(message)
    class InternalServerError(message: String) : ApiException(message)
    class BadGateway(message: String) : ApiException(message)
    class ServiceUnavailable(message: String) : ApiException(message)
}
