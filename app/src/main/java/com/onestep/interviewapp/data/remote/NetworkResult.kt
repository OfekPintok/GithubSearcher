package com.onestep.interviewapp.data.remote

import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.UnknownHostException

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()

    sealed class Error : NetworkResult<Nothing>() {
        data class HttpError(val code: Int, val message: String) : Error()
        data class NetworkError(val exception: IOException) : Error()
        data class TimeoutError(val exception: Exception) : Error()
        data class ParseError(val exception: Exception) : Error()
        data class UnknownError(val exception: Exception) : Error()
    }

    fun toErrorMessage(): String = when (this) {
        is Success -> ""
        is Error.HttpError -> "HTTP Error ($code): $message"
        is Error.NetworkError -> "Network error: ${exception.message ?: "No internet connection"}"
        is Error.TimeoutError -> "Request timeout: ${exception.message ?: "Server took too long to respond"}"
        is Error.ParseError -> "Data parsing error: ${exception.message ?: "Invalid response format"}"
        is Error.UnknownError -> "Unknown error: ${exception.message ?: "Something went wrong"}"
    }
}

suspend fun <T> safeApiCall(apiCall: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: ClientRequestException) {
        // 4xx errors (client errors)
        NetworkResult.Error.HttpError(
            code = e.response.status.value,
            message = e.message
        )
    } catch (e: ServerResponseException) {
        // 5xx errors (server errors)
        NetworkResult.Error.HttpError(
            code = e.response.status.value,
            message = e.message
        )
    } catch (e: UnknownHostException) {
        NetworkResult.Error.NetworkError(
            exception = IOException("No internet connection", e)
        )
    } catch (e: SocketTimeoutException) {
        NetworkResult.Error.TimeoutError(
            exception = e
        )
    } catch (e: SerializationException) {
        NetworkResult.Error.ParseError(
            exception = e
        )
    } catch (e: IOException) {
        NetworkResult.Error.NetworkError(
            exception = e
        )
    } catch (e: Exception) {
        NetworkResult.Error.UnknownError(
            exception = e
        )
    }
}
