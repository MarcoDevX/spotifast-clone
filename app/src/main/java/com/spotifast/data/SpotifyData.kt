package com.maybach.data

// TODO: Integrar con Spotify Web API
data class SpotifyAlbum(
    val id: String,
    val title: String,
    val artist: String,
    val imageUrl: String? = null
)

data class SpotifySong(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val imageUrl: String? = null,
    val uri: String
)

// Estructura de estados para la UI
sealed class MaybachUiState<out T> {
    object Loading : MaybachUiState<Nothing>()
    data class Success<T>(val data: T) : MaybachUiState<T>()
    data class Error(val message: String) : MaybachUiState<Nothing>()
}
