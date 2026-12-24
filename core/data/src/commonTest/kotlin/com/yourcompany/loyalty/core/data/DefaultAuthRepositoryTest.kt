package com.yourcompany.loyalty.core.data

import com.yourcompany.loyalty.core.data.local.SecureStore
import com.yourcompany.loyalty.core.data.local.SessionStorage
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.data.remote.AuthApi
import com.yourcompany.loyalty.core.data.remote.KtorAuthApi
import com.yourcompany.loyalty.core.data.remote.MockAuthApi
import com.yourcompany.loyalty.core.data.remote.configureApi
import com.yourcompany.loyalty.core.data.repository.DefaultAuthRepository
import com.yourcompany.loyalty.core.domain.model.AuthException
import com.yourcompany.loyalty.core.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class InMemorySecureStore(var value: String? = null) : SecureStore {
    override suspend fun read() = value
    override suspend fun write(value: String) { this.value = value }
}

class DefaultAuthRepositoryTest {
    private val store = InMemorySecureStore()
    private val amara = User("7", "Amara", "amara@example.com")
    private val success =
        """{"accessToken":"abc","expiresIn":3600,"user":{"id":"7","name":"Amara","email":"amara@example.com"}}"""

    private fun repository(api: AuthApi) = DefaultAuthRepository(api, SessionStorage(store))

    private fun ktorApi(environment: ApiEnvironment = ApiEnvironment.Debug, handler: MockRequestHandler) =
        KtorAuthApi(HttpClient(MockEngine(handler)) { configureApi(environment.baseUrl) })

    private fun respondingWith(status: HttpStatusCode, body: String = "{}") = ktorApi {
        respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
    }

    private suspend fun loginFailure(api: AuthApi) =
        repository(api).login("coffee", "amara@example.com", "password").exceptionOrNull()

    @Test
    fun loginPostsToTheEnvironmentsUrlAndSavesTheSession() = runTest {
        for (environment in ApiEnvironment.entries) {
            store.value = null
            val repository = repository(
                ktorApi(environment) { request ->
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("${environment.baseUrl}auth/login", request.url.toString())
                    assertEquals("coffee", request.headers["X-Tenant-Id"])
                    assertEquals(
                        Json.parseToJsonElement("""{"email":"amara@example.com","password":"password"}"""),
                        Json.parseToJsonElement(request.body.toByteArray().decodeToString()),
                    )
                    respond(success, headers = headersOf(HttpHeaders.ContentType, "application/json"))
                },
            )
            assertNull(repository.currentUser())

            assertEquals(amara, repository.login("coffee", "amara@example.com", "password").getOrThrow())
            assertEquals(amara, repository.currentUser())
        }
    }

    @Test
    fun registerPostsTheNewAccountAndSavesTheSession() = runTest {
        val repository = repository(
            ktorApi { request ->
                assertEquals("${ApiEnvironment.Debug.baseUrl}auth/register", request.url.toString())
                assertEquals(
                    Json.parseToJsonElement("""{"name":"Amara","email":"amara@example.com","password":"password"}"""),
                    Json.parseToJsonElement(request.body.toByteArray().decodeToString()),
                )
                respond(success, HttpStatusCode.Created, headersOf(HttpHeaders.ContentType, "application/json"))
            },
        )

        assertEquals(amara, repository.register("coffee", "Amara", "amara@example.com", "password").getOrThrow())
        assertEquals(amara, repository.currentUser())
    }

    @Test
    fun mapsFailuresAndSavesNothing() = runTest {
        assertIs<AuthException.InvalidCredentials>(loginFailure(respondingWith(HttpStatusCode.Unauthorized)))
        assertIs<AuthException.EmailAlreadyRegistered>(loginFailure(respondingWith(HttpStatusCode.Conflict)))
        assertIs<AuthException.Unexpected>(loginFailure(respondingWith(HttpStatusCode.InternalServerError)))
        assertIs<AuthException.Unexpected>(loginFailure(respondingWith(HttpStatusCode.OK, "{}")))
        assertIs<AuthException.Network>(loginFailure(ktorApi { throw IOException("offline") }))
        assertNull(store.value)
    }

    @Test
    fun unreadableSessionCountsAsSignedOut() = runTest {
        store.value = "not json"
        assertNull(repository(MockAuthApi()).currentUser())
    }

    @Test
    fun mockApiBehavesLikeTheRealContract() = runTest {
        val repository = repository(MockAuthApi())
        assertEquals(
            "Demo",
            repository.login("coffee", MockAuthApi.DEMO_EMAIL, MockAuthApi.DEMO_PASSWORD).getOrThrow().name,
        )
        assertIs<AuthException.InvalidCredentials>(
            repository.login("coffee", MockAuthApi.DEMO_EMAIL, "wrong").exceptionOrNull(),
        )
        assertTrue(repository.register("coffee", "Amara", "amara@example.com", "password").isSuccess)
        assertIs<AuthException.EmailAlreadyRegistered>(
            repository.register("coffee", "Amara", "Amara@example.com", "password").exceptionOrNull(),
        )
        assertEquals("Amara", repository.login("coffee", "amara@example.com", "password").getOrThrow().name)
    }

    @Test
    fun releaseBuildsNeverUseTheMock() {
        assertFalse(ApiEnvironment.Prod.useMockApi)
    }
}
