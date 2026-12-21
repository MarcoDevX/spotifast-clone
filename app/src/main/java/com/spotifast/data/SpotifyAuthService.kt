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
    // ... (generateCodeVerifier, etc.)

    fun getTokenService(): SpotifyTokenService {
        return retrofit2.Retrofit.Builder()
            .baseUrl("https://accounts.spotify.com/")
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(SpotifyTokenService::class.java)
    }
}
