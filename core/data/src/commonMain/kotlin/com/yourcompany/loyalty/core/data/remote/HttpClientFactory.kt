package com.yourcompany.loyalty.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Uses the platform's engine: OkHttp on Android, Darwin (NSURLSession) on iOS. */
fun createHttpClient(baseUrl: String): HttpClient = HttpClient { configureApi(baseUrl) }

/** Shared by every engine, so tests exercise the same setup as production. */
internal fun HttpClientConfig<*>.configureApi(baseUrl: String) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 30_000
    }
    defaultRequest {
        url(baseUrl)
        contentType(ContentType.Application.Json)
    }
}
