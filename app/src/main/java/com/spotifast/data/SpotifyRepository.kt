package com.spotifast.data

import android.content.Context
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SpotifyUserProfile(
    val id: String,
    val displayName: String?,
    val email: String?,
    val product: String?,
    val images: List<String> = emptyList()
)

data class SpotifyPlaylist(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val tracksTotal: Int
)

data class SpotifyTrack(
    val id: String,
    val name: String,
    val artists: String,
    val albumName: String,
    val albumImageUrl: String?,
    val uri: String,
    val durationMs: Int
)

data class SpotifyAlbum(
    val id: String,
    val name: String,
    val artists: String,
    val imageUrl: String?,
    val releaseDate: String?,
    val totalTracks: Int
)

/** Artista devuelto por la búsqueda de Spotify Web API. */
data class SpotifyArtist(
    val id: String,
    val name: String
)

/**
 * Repositorio de datos de Spotify. Todas las llamadas son reales contra la
 * Spotify Web API oficial y usan el access token gestionado por AuthCoordinator.
 *
 * Las peticiones a endpoints privados requieren una sesión válida. Si no hay
 * sesión o el token no se puede renovar, las operaciones fallan con Error en
 * lugar de enviar peticiones sin autorización (que devolverían HTTP 401).
 *
 * El SecureTokenStore se inyecta desde MainActivity/SettingsScreen (que ya lo
 * inicializan con el Context de la aplicación).
 */
class SpotifyRepository(private val context: android.content.Context, private val tokenStore: TokenStore) {

    /* ===== Flows de estado de UI ===== */

    private val _uiState = MutableStateFlow<MaybachUiState<List<SpotifyTrack>>>(MaybachUiState.Loading)
    val uiState: StateFlow<MaybachUiState<List<SpotifyTrack>>> = _uiState.asStateFlow()

    private val _recentlyPlayed = MutableStateFlow<MaybachUiState<List<SpotifyTrack>>>(MaybachUiState.Loading)
    val recentlyPlayed: StateFlow<MaybachUiState<List<SpotifyTrack>>> = _recentlyPlayed.asStateFlow()

    private val _savedAlbums = MutableStateFlow<MaybachUiState<List<SpotifyAlbum>>>(MaybachUiState.Loading)
    val savedAlbums: StateFlow<MaybachUiState<List<SpotifyAlbum>>> = _savedAlbums.asStateFlow()

    private val _playlists = MutableStateFlow<MaybachUiState<List<SpotifyPlaylist>>>(MaybachUiState.Loading)
    val playlists: StateFlow<MaybachUiState<List<SpotifyPlaylist>>> = _playlists.asStateFlow()

    private val _userProfile = MutableStateFlow<MaybachUiState<SpotifyUserProfile?>>(MaybachUiState.Loading)
    val userProfile: StateFlow<MaybachUiState<SpotifyUserProfile?>> = _userProfile.asStateFlow()

    /* ===== Búsqueda (resultados combinados tracks / álbumes / artistas) ===== */

    private val _searchTracks = MutableStateFlow<MaybachUiState<List<SpotifyTrack>>>(MaybachUiState.Loading)
    val searchTracks: StateFlow<MaybachUiState<List<SpotifyTrack>>> = _searchTracks.asStateFlow()

    private val _searchAlbums = MutableStateFlow<MaybachUiState<List<SpotifyAlbum>>>(MaybachUiState.Loading)
    val searchAlbums: StateFlow<MaybachUiState<List<SpotifyAlbum>>> = _searchAlbums.asStateFlow()

    private val _searchArtists = MutableStateFlow<MaybachUiState<List<SpotifyArtist>>>(MaybachUiState.Loading)
    val searchArtists: StateFlow<MaybachUiState<List<SpotifyArtist>>> = _searchArtists.asStateFlow()

    /* ===== Detalle de playlist (items) ===== */

    private val _playlistItems = MutableStateFlow<MaybachUiState<List<SpotifyTrack>>>(MaybachUiState.Loading)
    val playlistItems: StateFlow<MaybachUiState<List<SpotifyTrack>>> = _playlistItems.asStateFlow()

    /* ===== Utilidades ===== */

    /**
     * Obtiene un access token válido. Si no hay sesión ni se puede renovar,
     * lanza una excepción para que el llamador muestre estado de desconexión.
     */
    private suspend fun requireValidToken(): String {
        return com.spotifast.di.DependencyInjector.getAuthCoordinator(context).getValidAccessToken()
            ?: throw Exception("No hay sesión de Spotify activa. Conecta desde Ajustes.")
    }

    /** Verifica si existe una sesión válida sin lanzar excepción. */
    fun hasValidSession(context: Context): Boolean {
        return com.spotifast.di.DependencyInjector.getAuthCoordinator(context).isAuthenticated()
    }

    /** Mapeo de RawSpotifyTrack (modelo API) → SpotifyTrack (modelo UI) */
    private fun toTrack(t: RawSpotifyTrack): SpotifyTrack {
        val artists = t.artists.joinToString(", ") { it.name }
        val albumImage = t.album.images.firstOrNull()?.url
        return SpotifyTrack(
            id = t.id,
            name = t.name,
            artists = artists,
            albumName = t.album.name,
            albumImageUrl = albumImage,
            uri = t.uri,
            durationMs = t.duration_ms
        )
    }

    /** Mapeo de RawSpotifyAlbum (modelo API) → SpotifyAlbum (modelo UI) */
    private fun toAlbum(a: RawSpotifyAlbum): SpotifyAlbum {
        val artists = a.artists.joinToString(", ") { it.name }
        val image = a.images.firstOrNull()?.url
        return SpotifyAlbum(
            id = a.id,
            name = a.name,
            artists = artists,
            imageUrl = image,
            releaseDate = a.release_date,
            totalTracks = a.total_tracks
        )
    }

    /** Mapeo de RawSpotifyArtist (modelo API) → SpotifyArtist (modelo UI) */
    private fun toArtist(a: RawSpotifyArtist): SpotifyArtist {
        return SpotifyArtist(
            id = a.id,
            name = a.name
        )
    }

    /* ===== Endpoints reales ===== */

    suspend fun loadUserProfile() {
        _userProfile.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val user = SpotifyApiClient.getService(tokenStore).getCurrentUser()
            val profile = SpotifyUserProfile(
                id = user.id,
                displayName = user.display_name,
                email = null, // No solicitado en los scopes actuales
                product = null
            )
            _userProfile.value = MaybachUiState.Success(profile)
        } catch (e: Exception) {
            _userProfile.value = MaybachUiState.Error(e.message ?: "Error cargando perfil")
        }
    }

    suspend fun loadRecentlyPlayed() {
        _recentlyPlayed.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).getRecentlyPlayed(limit = 20)
            val tracks = response.items.mapNotNull { it.track }.map { toTrack(it) }
            _recentlyPlayed.value = MaybachUiState.Success(tracks)
        } catch (e: Exception) {
            _recentlyPlayed.value = MaybachUiState.Error(e.message ?: "Error cargando reproducciones recientes")
        }
    }

    suspend fun loadSavedAlbums() {
        _savedAlbums.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).getSavedAlbums(limit = 20)
            val albums = response.items.mapNotNull { it.album }.map { toAlbum(it) }
            _savedAlbums.value = MaybachUiState.Success(albums)
        } catch (e: Exception) {
            _savedAlbums.value = MaybachUiState.Error(e.message ?: "Error cargando álbumes guardados")
        }
    }

    suspend fun loadSavedTracks() {
        _uiState.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).getSavedTracks(limit = 20)
            val tracks = response.items.mapNotNull { it.track }.map { toTrack(it) }
            _uiState.value = MaybachUiState.Success(tracks)
        } catch (e: Exception) {
            _uiState.value = MaybachUiState.Error(e.message ?: "Error cargando canciones guardadas")
        }
    }

    suspend fun loadPlaylists() {
        _playlists.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).getMyPlaylists(limit = 20)
            val playlists = response.items.map { p ->
                val imageUrl = p.images.firstOrNull()?.url
                SpotifyPlaylist(
                    id = p.id,
                    name = p.name,
                    imageUrl = imageUrl,
                    tracksTotal = p.tracks?.total ?: 0
                )
            }
            _playlists.value = MaybachUiState.Success(playlists)
        } catch (e: Exception) {
            _playlists.value = MaybachUiState.Error(e.message ?: "Error cargando playlists")
        }
    }

    suspend fun loadPlaylistItems(playlistId: String) {
        _playlistItems.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).getPlaylistItems(playlistId, limit = 50)
            val tracks = response.items.mapNotNull { it.track }.map { toTrack(it) }
            _playlistItems.value = MaybachUiState.Success(tracks)
        } catch (e: Exception) {
            _playlistItems.value = MaybachUiState.Error(e.message ?: "Error cargando contenido de playlist")
        }
    }

    suspend fun search(query: String) {
        _uiState.value = MaybachUiState.Loading
        _searchTracks.value = MaybachUiState.Loading
        _searchAlbums.value = MaybachUiState.Loading
        try {
            val token = requireValidToken()
            val response = SpotifyApiClient.getService(tokenStore).search(
                query = query,
                type = "track,album,artist",
                limit = 20
            )

            val tracks = response.tracks?.items?.map { toTrack(it) } ?: emptyList()
            val albums = response.albums?.items?.map { toAlbum(it) } ?: emptyList()
            val artists = response.artists?.items?.map { toArtist(it) } ?: emptyList()

            _uiState.value = MaybachUiState.Success(tracks)
            _searchTracks.value = MaybachUiState.Success(tracks)
            _searchAlbums.value = MaybachUiState.Success(albums)
            _searchArtists.value = MaybachUiState.Success(artists)
        } catch (e: Exception) {
            val msg = e.message ?: "Error en búsqueda"
            _uiState.value = MaybachUiState.Error(msg)
            _searchTracks.value = MaybachUiState.Error(msg)
            _searchAlbums.value = MaybachUiState.Error(msg)
            _searchArtists.value = MaybachUiState.Error(msg)
        }
    }

    /* Compatibilidad con el nombre anterior (searchTracks) */
    suspend fun searchTracks(query: String) {
        search(query)
    }

    /* ===== Autenticación ===== */

    fun isAuthenticated(context: Context): Boolean {
        return com.spotifast.di.DependencyInjector.getAuthCoordinator(context).isAuthenticated()
    }

    fun logout(context: Context) {
        com.spotifast.di.DependencyInjector.getAuthCoordinator(context).logout()
        _userProfile.value = MaybachUiState.Success(null)
        _uiState.value = MaybachUiState.Loading
        _recentlyPlayed.value = MaybachUiState.Loading
        _savedAlbums.value = MaybachUiState.Loading
        _playlists.value = MaybachUiState.Loading
        _searchTracks.value = MaybachUiState.Loading
        _searchAlbums.value = MaybachUiState.Loading
        _playlistItems.value = MaybachUiState.Loading
    }

    companion object {
        /**
         * Instancia compartida para MainActivity (se inicializa en onCreate).
         * Esto evita crear múltiples SecureTokenStore y mantiene un único
         * flujo de autenticación.
         */
        @Volatile var instance: SpotifyRepository? = null

        fun getInstance(context: android.content.Context): SpotifyRepository {
            return instance ?: SpotifyRepository(context, SecureTokenStore(context)).also { instance = it }
        }
    }
}
