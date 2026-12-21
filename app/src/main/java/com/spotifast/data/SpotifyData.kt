package com.spotifast.data

// Modelos unificados
// SpotifyAlbum eliminado: duplicado con SpotifyRepository.kt

data class SpotifySong(
    val id: String,
    val title: String,
    val artist: String,
    val albumName: String,
    val albumImageUrl: String?,
    val uri: String,
    val durationMs: Int = 0
)

// Estructura de estados para la UI
sealed class MaybachUiState<out T> {
    object Loading : MaybachUiState<Nothing>()
    data class Success<T>(val data: T) : MaybachUiState<T>()
    data class Error(val message: String) : MaybachUiState<Nothing>()
}
