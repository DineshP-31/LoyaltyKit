package com.yourcompany.loyalty.core.data

import com.yourcompany.loyalty.core.data.local.SecureStore
import com.yourcompany.loyalty.core.data.local.SessionStorage
import com.yourcompany.loyalty.core.data.remote.AuthResponseDto
import com.yourcompany.loyalty.core.data.remote.UserDto
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionStorageTest {
    private val store = object : SecureStore {
        var value: String? = null
        override suspend fun read() = value
        override suspend fun write(value: String) { this.value = value }
    }
    private val storage = SessionStorage(store)
    private val session = AuthResponseDto("abc", UserDto("7", "Zoë \"Z\" 🎉", "zoe@example.com"))

    @Test
    fun emptyStoreHasNoSession() = runTest { assertNull(storage.load()) }

    @Test
    fun savedSessionSurvivesARoundTrip() = runTest {
        storage.save(session)
        assertEquals(session, storage.load())
    }

    @Test
    fun savingReplacesThePreviousSession() = runTest {
        storage.save(session)
        val newer = session.copy(accessToken = "def")
        storage.save(newer)
        assertEquals(newer, storage.load())
    }

    @Test
    fun ignoresFieldsAddedByNewerVersions() = runTest {
        store.value = """{"accessToken":"abc","extra":1,"user":{"id":"7","name":"Zoë","email":"z@example.com"}}"""
        assertEquals("abc", storage.load()?.accessToken)
    }

    @Test
    fun incompleteSessionCountsAsSignedOut() = runTest {
        store.value = """{"accessToken":"abc"}"""
        assertNull(storage.load())
    }
}
