package com.spotifast.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface SpotifyApiService {
    @GET("v1/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): SpotifyUser

    @GET("v1/search")
    suspend fun search(
        @Header("Authorization") token: String,
        @Query("q") query: String,
        @Query("type") type: String = "track,album,artist"
    ): SpotifySearchResponse
}

data class SpotifyUser(val id: String, val display_name: String?)
data class SpotifySearchResponse(val tracks: SpotifyTracks)
data class SpotifyTracks(val items: List<SpotifyTrack>)
/* data class SpotifyTrack removed to avoid conflict with SpotifyRepository definition */

object SpotifyApiClient {
    private const val BASE_URL = "https://api.spotify.com/"
    
    val service: SpotifyApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpotifyApiService::class.java)
    }
}
