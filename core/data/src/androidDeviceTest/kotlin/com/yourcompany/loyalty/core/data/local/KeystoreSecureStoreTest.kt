package com.yourcompany.loyalty.core.data.local

import android.content.Context
import android.util.Base64
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import java.security.KeyStore
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Needs a real Android Keystore, so it runs on an emulator or phone. Uses the test app's own storage. */
class KeystoreSecureStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferences = context.getSharedPreferences("secure_session", Context.MODE_PRIVATE)
    private val secret = """{"accessToken":"abc","name":"Zoë 🎉"}"""

    private fun savedText() = assertNotNull(preferences.getString("session", null))

    @BeforeTest
    @AfterTest
    fun clear() {
        preferences.edit().clear().commit()
        deleteKey()
    }

    private fun deleteKey() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry("loyalty_session")

    @Test
    fun emptyStoreReadsNull() = runTest { assertNull(KeystoreSecureStore(context).read()) }

    @Test
    fun anotherInstanceReadsTheSavedValue() = runTest {
        KeystoreSecureStore(context).write(secret)
        assertEquals(secret, KeystoreSecureStore(context).read())
    }

    @Test
    fun valueIsEncryptedDifferentlyEachTime() = runTest {
        val store = KeystoreSecureStore(context)
        store.write(secret)
        val first = savedText()
        assertFalse("accessToken" in Base64.decode(first, Base64.NO_WRAP).decodeToString())

        store.write(secret)
        assertNotEquals(first, savedText())
    }

    /** What happens after restoring a backup onto a new phone: the data arrives, the key doesn't. */
    @Test
    fun missingKeyReadsNullAndCanBeWrittenAgain() = runTest {
        val store = KeystoreSecureStore(context)
        store.write(secret)
        deleteKey()

        assertNull(store.read())
        store.write(secret)
        assertEquals(secret, store.read())
    }

    @Test
    fun corruptValuesReadNull() = runTest {
        val store = KeystoreSecureStore(context)
        store.write(secret)
        for (corrupt in listOf("", "AAAA", "not base64!", savedText().reversed())) {
            preferences.edit().putString("session", corrupt).commit()
            assertNull(store.read(), "'$corrupt'")
        }
    }
}
