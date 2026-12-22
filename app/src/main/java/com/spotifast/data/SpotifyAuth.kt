package com.spotifast.data
 
import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.util.concurrent.TimeUnit
import com.spotifast.BuildConfig
 
const val SPOTIFY_AUTH_PREF = "spotify_auth_pref"
const val KEY_ACCESS_TOKEN = "access_token"
const val KEY_REFRESH_TOKEN = "refresh_token"
const val KEY_EXPIRES_AT = "expires_at"
const val KEY_CLIENT_ID = "client_id"
const val KEY_CODE_VERIFIER = "code_verifier"
const val KEY_STATE = "state"
 
val SPOTIFY_CLIENT_ID: String
    get() = BuildConfig.SPOTIFY_CLIENT_ID
 
const val SPOTIFY_REDIRECT_URI = "maybach-auth://spotify-callback"
val SPOTIFY_SCOPES = listOf(
    "user-read-private",
    "user-read-recently-played",
    "user-library-read",
    "playlist-read-private",
    "user-top-read",
    "app-remote-control"
).joinToString(" ")

/** Contrato de almacenamiento de tokens. Permite inyectar fakes en pruebas unitarias. */
interface TokenStore {
    fun saveTokens(accessToken: String, refreshToken: String?, expiresInSeconds: Long)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getExpiresAt(): Long
    fun isTokenExpired(): Boolean
    fun clear()
    fun saveAuthRequest(codeVerifier: String, state: String)
    fun getCodeVerifier(): String?
    fun getState(): String?
    fun saveClientId(clientId: String)
    fun getClientId(): String?
}

class SecureTokenStore(private val context: Context) : TokenStore {
    private val preferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            SPOTIFY_AUTH_PREF,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
 
    override fun saveTokens(accessToken: String, refreshToken: String?, expiresInSeconds: Long) {
        val expiresAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresInSeconds)
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken ?: "")
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }
 
    override fun getAccessToken(): String? = preferences.getString(KEY_ACCESS_TOKEN, null)
    override fun getRefreshToken(): String? = preferences.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotEmpty() }
    override fun getExpiresAt(): Long = preferences.getLong(KEY_EXPIRES_AT, 0)
 
    override fun isTokenExpired(): Boolean = getExpiresAt() <= System.currentTimeMillis() + 60_000
 
    override fun clear() {
        preferences.edit().clear().apply()
    }
 
    override fun saveAuthRequest(codeVerifier: String, state: String) {
        preferences.edit()
            .putString(KEY_CODE_VERIFIER, codeVerifier)
            .putString(KEY_STATE, state)
            .apply()
    }
 
    override fun getCodeVerifier(): String? = preferences.getString(KEY_CODE_VERIFIER, null)
    override fun getState(): String? = preferences.getString(KEY_STATE, null)
 
    override fun saveClientId(clientId: String) {
        preferences.edit().putString(KEY_CLIENT_ID, clientId).apply()
    }
 
    override fun getClientId(): String? = preferences.getString(KEY_CLIENT_ID, null)
}
