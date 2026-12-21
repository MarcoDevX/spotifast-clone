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
                query = ""
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            query = query,
            tracks = MaybachUiState.Loading,
            albums = MaybachUiState.Loading
        )

        viewModelScope.launch {
            repository.search(query)
            repository.searchTracks.collect { tracksState ->
                _uiState.value = _uiState.value.copy(tracks = tracksState)
            }
            repository.searchAlbums.collect { albumsState ->
                _uiState.value = _uiState.value.copy(albums = albumsState)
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
    val albums: MaybachUiState<List<SpotifyAlbum>> = MaybachUiState.Loading
)
