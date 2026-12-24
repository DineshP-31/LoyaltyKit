package com.yourcompany.loyalty.core.data.local

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

/** A generic-password item in the app's own Keychain. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class KeychainSecureStore : SecureStore {

    override suspend fun read(): String? = withContext(Dispatchers.Default) {
        discardItemFromPreviousInstall()
        withItemQuery { query ->
            CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
            CFDictionaryAddValue(query, kSecMatchLimit, kSecMatchLimitOne)
            memScoped {
                val result = alloc<CFTypeRefVar>()
                if (SecItemCopyMatching(query, result.ptr) != errSecSuccess) return@memScoped null
                val data = CFBridgingRelease(result.value) as? NSData ?: return@memScoped null
                NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
            }
        }
    }

    override suspend fun write(value: String): Unit = withContext(Dispatchers.Default) {
        discardItemFromPreviousInstall()
        delete()
        withItemQuery { query ->
            @Suppress("CAST_NEVER_SUCCEEDS") // Kotlin strings are bridged to NSString.
            query.addObject(kSecValueData, (value as NSString).dataUsingEncoding(NSUTF8StringEncoding))
            CFDictionaryAddValue(query, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
            val status = SecItemAdd(query, null)
            check(status == errSecSuccess) { "Keychain write failed with status $status" }
        }
    }

    private fun delete() {
        withItemQuery { SecItemDelete(it) }
    }

    /** The Keychain outlives the app, but a fresh install should start signed out. */
    private fun discardItemFromPreviousInstall() {
        val defaults = NSUserDefaults.standardUserDefaults
        if (defaults.boolForKey(INSTALLED_FLAG)) return
        delete()
        defaults.setBool(true, forKey = INSTALLED_FLAG)
    }

    private inline fun <T> withItemQuery(block: (CFMutableDictionaryRef) -> T): T {
        val query = checkNotNull(
            CFDictionaryCreateMutable(null, 0, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr),
        )
        try {
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            query.addObject(kSecAttrService, "loyalty_session")
            query.addObject(kSecAttrAccount, "session")
            return block(query)
        } finally {
            CFRelease(query)
        }
    }

    /** The dictionary retains the value, so our own reference is released straight away. */
    private fun CFMutableDictionaryRef.addObject(key: CFStringRef?, value: Any?) {
        val reference = CFBridgingRetain(value)
        CFDictionaryAddValue(this, key, reference)
        CFRelease(reference)
    }

    private companion object {
        const val INSTALLED_FLAG = "loyalty_session_installed"
    }
}
