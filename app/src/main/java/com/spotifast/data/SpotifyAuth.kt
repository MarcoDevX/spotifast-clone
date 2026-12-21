package com.spotifast.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

const val SPOTIFY_AUTH_PREF = "spotify_auth_pref"
const val KEY_ACCESS_TOKEN = "access_token"
const val KEY_REFRESH_TOKEN = "refresh_token"
const val KEY_EXPIRES_AT = "expires_at"
const val KEY_CLIENT_ID = "client_id"

// Client ID inyectado vía build config o variable de entorno.
// Puede estar vacío inicialmente: la app muestra estado pendiente sin fallar.
val SPOTIFY_CLIENT_ID: String
    get() = BuildConfig.SPOTIFY_CLIENT_ID

const val SPOTIFY_REDIRECT_URI = "maybach-auth://spotify-callback"
const val SPOTIFY_SCOPES = listOf(
    "user-read-private",
    "user-read-recently-played",
    "user-library-read",
    "playlist-read-private",
    "user-top-read",
    "app-remote-control"
).joinToString(" ")

const val SPOTIFY_AUTHORIZE_URL = "https://accounts.spotify.com/authorize"
const val SPOTIFY_TOKEN_URL = "https://accounts.spotify.com/api/token"

object CodeVerifierGenerator {
    private val random = SecureRandom()

    fun generate(): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun challenge(verifier: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(verifier.toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash)
    }

    fun generateState(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
}

class SecureTokenStore(private val context: Context) {
    private val preferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256-GCM)
            .build()
        EncryptedSharedPreferences.create(
            SPOTIFY_AUTH_PREF,
            masterKey,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256-SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256-GCM
        )
    }

    fun saveTokens(accessToken: String, refreshToken: String?, expiresInSeconds: Long) {
        val expiresAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresInSeconds)
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken ?: "")
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    fun getAccessToken(): String? = preferences.getString(KEY_ACCESS_TOKEN, null)
    fun getRefreshToken(): String? = preferences.getString(KEY_REFRESH_TOKEN, null).takeIf { it.isNotEmpty() }
    fun getExpiresAt(): Long = preferences.getLong(KEY_EXPIRES_AT, 0)

    fun isTokenExpired(): Boolean = getExpiresAt() <= System.currentTimeMillis() + 60_000

    fun clear() {
        preferences.edit().clear().apply()
    }

    fun saveClientId(clientId: String) {
        preferences.edit().putString(KEY_CLIENT_ID, clientId).apply()
    }

    fun getClientId(): String? = preferences.getString(KEY_CLIENT_ID, null)
}
