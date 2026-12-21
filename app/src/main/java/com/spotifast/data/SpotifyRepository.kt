package com.spotifast.data

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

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

class SpotifyRepository(private val tokenStore: SecureTokenStore) {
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

    suspend fun loadRecentlyPlayed() {
        _recentlyPlayed.value = MaybachUiState.Loading
        try {
            // TODO: Implementar llamada real a Spotify Web API /me/player/recently-played
            _recentlyPlayed.value = MaybachUiState.Success(emptyList())
        } catch (e: Exception) {
            _recentlyPlayed.value = MaybachUiState.Error(e.message ?: "Error cargando reproducciones recientes")
        }
    }

    suspend fun loadSavedAlbums() {
        _savedAlbums.value = MaybachUiState.Loading
        try {
            // TODO: Implementar llamada real a Spotify Web API /me/albums
            _savedAlbums.value = MaybachUiState.Success(emptyList())
        } catch (e: Exception) {
            _savedAlbums.value = MaybachUiState.Error(e.message ?: "Error cargando álbumes guardados")
        }
    }

    suspend fun loadPlaylists() {
        _playlists.value = MaybachUiState.Loading
        try {
            // TODO: Implementar llamada real a Spotify Web API /me/playlists
            _playlists.value = MaybachUiState.Success(emptyList())
        } catch (e: Exception) {
            _playlists.value = MaybachUiState.Error(e.message ?: "Error cargando playlists")
        }
    }

    suspend fun loadUserProfile() {
        _userProfile.value = MaybachUiState.Loading
        try {
            val token = tokenStore.getAccessToken() ?: throw Exception("No token")
            val user = SpotifyApiClient.service.getCurrentUser("Bearer $token")
            val profile = SpotifyUserProfile(
                id = user.id,
                displayName = user.display_name,
                email = null, // No solicitado en scopes
                product = null
            )
            _userProfile.value = MaybachUiState.Success(profile)
        } catch (e: Exception) {
            _userProfile.value = MaybachUiState.Error(e.message ?: "Error cargando perfil")
        }
    }

    suspend fun searchTracks(query: String) {
        _uiState.value = MaybachUiState.Loading
        try {
            // TODO: Implementar llamada real a Spotify Web API /search
            _uiState.value = MaybachUiState.Success(emptyList())
        } catch (e: Exception) {
            _uiState.value = MaybachUiState.Error(e.message ?: "Error en búsqueda")
        }
    }

    fun isAuthenticated(): Boolean = tokenStore.getAccessToken() != null && !tokenStore.isTokenExpired()

    fun logout() {
        tokenStore.clear()
        _userProfile.value = MaybachUiState.Success(null)
    }
}
