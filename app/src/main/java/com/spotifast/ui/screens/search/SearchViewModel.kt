package com.spotifast.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.spotifast.data.*

class SearchViewModel(private val repository: SpotifyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun search(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                tracks = MaybachUiState.Success(emptyList()),
                albums = MaybachUiState.Success(emptyList()),
                artists = MaybachUiState.Success(emptyList()),
                query = ""
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            query = query,
            tracks = MaybachUiState.Loading,
            albums = MaybachUiState.Loading,
            artists = MaybachUiState.Loading
        )

        // Cada colección se observa en su propio launch para que la primera
        // no bloquee la llegada de la segunda (StateFlow.collect es suspendente).
        viewModelScope.launch {
            repository.search(query)
            repository.searchTracks.collect { tracksState ->
                _uiState.value = _uiState.value.copy(tracks = tracksState)
            }
        }

        viewModelScope.launch {
            repository.searchAlbums.collect { albumsState ->
                _uiState.value = _uiState.value.copy(albums = albumsState)
            }
        }

        viewModelScope.launch {
            repository.searchArtists.collect { artistsState ->
                _uiState.value = _uiState.value.copy(artists = artistsState)
            }
        }
    }

    fun clear() {
        _uiState.value = SearchUiState()
    }
}

data class SearchUiState(
    val query: String = "",
    val tracks: MaybachUiState<List<SpotifyTrack>> = MaybachUiState.Loading,
    val albums: MaybachUiState<List<SpotifyAlbum>> = MaybachUiState.Loading,
    val artists: MaybachUiState<List<SpotifyArtist>> = MaybachUiState.Loading
)
