package com.onestep.interviewapp.di

import com.onestep.interviewapp.BuildConfig
import com.onestep.interviewapp.data.remote.GitHubApiClient
import com.onestep.interviewapp.util.Constants
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {

    // Provide Json configuration
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
        }
    }

    // Provide HttpClient
    single {
        HttpClient(Android) {
            // Configure engine
            engine {
                connectTimeout = Constants.CONNECT_TIMEOUT.toInt() * 1000
                socketTimeout = Constants.READ_TIMEOUT.toInt() * 1000
            }

            // Content Negotiation (JSON serialization)
            install(ContentNegotiation) {
                json(get<Json>())
            }

            // Logging
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        if (BuildConfig.DEBUG) {
                            android.util.Log.d("KtorClient", message)
                        }
                    }
                }
                level = if (BuildConfig.DEBUG) LogLevel.BODY else LogLevel.NONE
            }

            // Default request configuration
            defaultRequest {
                url(BuildConfig.BASE_URL)
                contentType(ContentType.Application.Json)
            }
        }
    }

    // Provide API Client
    single { GitHubApiClient(get()) }
}
