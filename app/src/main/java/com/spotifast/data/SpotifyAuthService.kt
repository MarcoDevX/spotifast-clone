package com.spotifast.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*

import retrofit2.http.POST
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.FieldMap

interface SpotifyTokenService {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun getToken(
        @FieldMap params: Map<String, String>
    ): SpotifyTokenResponse
}

data class SpotifyTokenResponse(
    val access_token: String,
    val refresh_token: String?,
    val expires_in: Long,
    val token_type: String
)

object SpotifyAuthService {
    fun generateCodeVerifier(): String {
        val secureRandom = SecureRandom()
        val codeVerifier = ByteArray(32)
        secureRandom.nextBytes(codeVerifier)
        return Base64.encodeToString(codeVerifier, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateCodeChallenge(codeVerifier: String): String {
        val bytes = codeVerifier.toByteArray(Charsets.US_ASCII)
        val messageDigest = MessageDigest.getInstance("SHA-256")
        messageDigest.update(bytes, 0, bytes.size)
        val digest = messageDigest.digest()
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateState(): String {
        val secureRandom = SecureRandom()
        val state = ByteArray(16)
        secureRandom.nextBytes(state)
        return Base64.encodeToString(state, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun getTokenService(): SpotifyTokenService {
        return retrofit2.Retrofit.Builder()
            .baseUrl("https://accounts.spotify.com/")
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(SpotifyTokenService::class.java)
    }
}
