package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gullygroom_prefs")
private val Context.secureDataStore: DataStore<Preferences> by preferencesDataStore(name = "gullygroom_secure_prefs")

/**
 * Hardware-backed Android Keystore AES/GCM-256 helper for encrypting auth tokens at rest.
 * Fails closed: if AndroidKeyStore is unavailable (e.g., JVM unit tests), returns null
 * rather than writing plaintext credentials to disk.
 */
private object KeystoreTokenCrypto {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "gullygroom_auth_aes_gcm_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val SEPARATOR = ":"

    private fun getOrCreateKey(): SecretKey? = runCatching {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey) ?: run {
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            generator.init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
            generator.generateKey()
        }
    }.getOrNull()

    fun encrypt(plaintext: String): String? = runCatching {
        val key = getOrCreateKey() ?: return null
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ciphertext = Base64.encodeToString(cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        "$iv$SEPARATOR$ciphertext"
    }.getOrNull()

    fun decrypt(payload: String): String? = runCatching {
        val parts = payload.split(SEPARATOR, limit = 2)
        if (parts.size != 2) return null
        val key = getOrCreateKey() ?: return null
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }.getOrNull()
}

/**
 * Production preferences & secure token store:
 * - Client-only UI settings live in `gullygroom_prefs` (excluded from backup).
 * - JWT access token & refresh cookie live in `gullygroom_secure_prefs`, AES-256-GCM encrypted
 *   with a hardware-backed Android Keystore key (never stored in plaintext, never backed up).
 * - Zero fake local database or dummy cached domain records.
 */
class PreferencesManager(private val context: Context) {
    private object Keys {
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val RECENT_SEARCHES = stringSetPreferencesKey("recent_searches")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
    }

    private object SecureKeys {
        val ACCESS_TOKEN_ENC = stringPreferencesKey("access_token_enc")
        val REFRESH_COOKIE_ENC = stringPreferencesKey("refresh_cookie_enc")
    }

    val selectedCity: Flow<String> = context.dataStore.data.map { it[Keys.SELECTED_CITY] ?: "" }
    val reducedMotion: Flow<Boolean> = context.dataStore.data.map { it[Keys.REDUCED_MOTION] ?: false }
    val onboardingSeen: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_SEEN] ?: false }
    val recentSearches: Flow<Set<String>> = context.dataStore.data.map { it[Keys.RECENT_SEARCHES] ?: emptySet() }
    val apiBaseUrl: Flow<String?> = context.dataStore.data.map { it[Keys.API_BASE_URL] }

    suspend fun setApiBaseUrl(url: String) {
        context.dataStore.edit { it[Keys.API_BASE_URL] = url }
    }

    suspend fun setSelectedCity(cityName: String) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = cityName }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun markOnboardingSeen() {
        context.dataStore.edit { it[Keys.ONBOARDING_SEEN] = true }
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.RECENT_SEARCHES] ?: emptySet()).toMutableList()
            current.remove(trimmed)
            current.add(0, trimmed)
            prefs[Keys.RECENT_SEARCHES] = current.take(5).toSet()
        }
    }

    // --- Hardware-backed Encrypted Auth Token Storage ---

    suspend fun saveAccessToken(token: String?) {
        context.secureDataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(SecureKeys.ACCESS_TOKEN_ENC)
            } else {
                val encrypted = KeystoreTokenCrypto.encrypt(token)
                if (encrypted != null) {
                    prefs[SecureKeys.ACCESS_TOKEN_ENC] = encrypted
                } else {
                    prefs.remove(SecureKeys.ACCESS_TOKEN_ENC)
                }
            }
        }
    }

    suspend fun readAccessToken(): String? {
        val payload = context.secureDataStore.data.first()[SecureKeys.ACCESS_TOKEN_ENC] ?: return null
        return KeystoreTokenCrypto.decrypt(payload)
    }

    suspend fun saveRefreshCookie(cookieValue: String?) {
        context.secureDataStore.edit { prefs ->
            if (cookieValue.isNullOrBlank()) {
                prefs.remove(SecureKeys.REFRESH_COOKIE_ENC)
            } else {
                val encrypted = KeystoreTokenCrypto.encrypt(cookieValue)
                if (encrypted != null) {
                    prefs[SecureKeys.REFRESH_COOKIE_ENC] = encrypted
                } else {
                    prefs.remove(SecureKeys.REFRESH_COOKIE_ENC)
                }
            }
        }
    }

    suspend fun readRefreshCookie(): String? {
        val payload = context.secureDataStore.data.first()[SecureKeys.REFRESH_COOKIE_ENC] ?: return null
        return KeystoreTokenCrypto.decrypt(payload)
    }

    suspend fun clearAuthTokens() {
        context.secureDataStore.edit { prefs ->
            prefs.remove(SecureKeys.ACCESS_TOKEN_ENC)
            prefs.remove(SecureKeys.REFRESH_COOKIE_ENC)
        }
    }
}
