package com.yourcompany.loyalty.core.data.local

import com.yourcompany.loyalty.core.data.remote.AuthResponseDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Saves the signed-in session (access token and user) in the platform's [SecureStore]. */
class SessionStorage(private val store: SecureStore) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun load(): AuthResponseDto? {
        val saved = store.read() ?: return null
        return try {
            json.decodeFromString<AuthResponseDto>(saved)
        } catch (_: SerializationException) {
            null // Written by an incompatible app version: treat as signed out.
        }
    }

    suspend fun save(session: AuthResponseDto) = store.write(json.encodeToString(session))
}
