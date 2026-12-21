package com.spotifast.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface SpotifyApiService {
    // Perfil del usuario
    @GET("v1/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): SpotifyUser

    // Escuchado recientemente
    @GET("v1/me/player/recently-played")
    suspend fun getRecentlyPlayed(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 20,
        @Query("after") after: Long? = null,
        @Query("before") before: Long? = null
    ): RawSpotifyRecentlyPlayedResponse

    // Canciones guardadas
    @GET("v1/me/tracks")
    suspend fun getSavedTracks(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): RawSpotifySavedTracksResponse

    // Álbumes guardados
    @GET("v1/me/albums")
    suspend fun getSavedAlbums(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): RawSpotifySavedAlbumsResponse

    // Mis playlists
    @GET("v1/me/playlists")
    suspend fun getMyPlaylists(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): RawSpotifyPlaylistsResponse

    // Contenido de playlist
    @GET("v1/playlists/{id}/items")
    suspend fun getPlaylistItems(
        @Header("Authorization") token: String,
        @Path("id") playlistId: String,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("market") market: String? = null
    ): RawSpotifyPlaylistItemsResponse

    // Búsqueda
    @GET("v1/search")
    suspend fun search(
        @Header("Authorization") token: String,
        @Query("q") query: String,
        @Query("type") type: String = "track,album,artist",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("market") market: String? = null
    ): RawSpotifySearchResponse
}

/* ----- Data classes para respuestas de Spotify Web API (modelo raw) ----- */

data class SpotifyUser(val id: String, val display_name: String?)

data class RawSpotifyTrack(
    val id: String,
    val name: String,
    val artists: List<RawSpotifyArtist>,
    val album: RawSpotifyAlbumSimplified,
    val uri: String,
    val duration_ms: Int
)

data class RawSpotifyArtist(val id: String, val name: String)

data class RawSpotifyAlbumSimplified(
    val id: String?,
    val name: String,
    val images: List<RawSpotifyImage> = emptyList()
)

data class RawSpotifyImage(val url: String?)

data class RawSpotifyAlbum(
    val id: String,
    val name: String,
    val artists: List<RawSpotifyArtist>,
    val images: List<RawSpotifyImage> = emptyList(),
    val release_date: String? = null,
    val total_tracks: Int = 0
)

data class RawSpotifyPlaylist(
    val id: String,
    val name: String,
    val images: List<RawSpotifyImage> = emptyList(),
    val tracks: RawSpotifyPlaylistTracks? = null
)

data class RawSpotifyPlaylistTracks(val total: Int = 0)

data class RawSpotifyTracks(val items: List<RawSpotifyTrack> = emptyList())

data class RawSpotifySearchResponse(
    val tracks: RawSpotifyTracks? = null,
    val albums: RawSpotifyAlbumsContainer? = null,
    val artists: RawSpotifyArtistsContainer? = null
)

data class RawSpotifyAlbumsContainer(val items: List<RawSpotifyAlbum> = emptyList())
data class RawSpotifyArtistsContainer(val items: List<RawSpotifyArtist> = emptyList())

/* Respuestas paginadas */

data class RawSpotifyRecentlyPlayedResponse(val items: List<RawSpotifyRecentlyPlayedTrack> = emptyList())
data class RawSpotifyRecentlyPlayedTrack(val track: RawSpotifyTrack, val played_at: String?)

data class RawSpotifySavedTracksResponse(val items: List<RawSpotifySavedTrack> = emptyList())
data class RawSpotifySavedTrack(val track: RawSpotifyTrack)

data class RawSpotifySavedAlbumsResponse(val items: List<RawSpotifySavedAlbum> = emptyList())
data class RawSpotifySavedAlbum(val album: RawSpotifyAlbum)

data class RawSpotifyPlaylistsResponse(val items: List<RawSpotifyPlaylist> = emptyList())

data class RawSpotifyPlaylistItemsResponse(
    val items: List<RawSpotifyPlaylistItem> = emptyList(),
    val total: Int = 0
)

data class RawSpotifyPlaylistItem(val track: RawSpotifyTrack?)

/* ----- Cliente Retrofit ----- */

object SpotifyApiClient {
    private const val BASE_URL = "https://api.spotify.com/"

    fun getService(tokenStore: SecureTokenStore): SpotifyApiService {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(SpotifyAuthInterceptor(tokenStore))
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpotifyApiService::class.java)
    }
}
