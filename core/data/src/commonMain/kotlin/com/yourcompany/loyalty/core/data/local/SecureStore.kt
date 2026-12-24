package com.yourcompany.loyalty.core.data.local

/** Holds one encrypted value on the device. */
interface SecureStore {
    /** The saved value, or null when there is none or it can no longer be decrypted. */
    suspend fun read(): String?
    suspend fun write(value: String)
}
