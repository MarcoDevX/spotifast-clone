package com.spotifast.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.spotifast.data.*

class HomeViewModel(private val repository: SpotifyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(recentlyPlayed = MaybachUiState.Loading)

            // Cargar reproducciones recientes
            repository.loadRecentlyPlayed()
            repository.recentlyPlayed.collect { state ->
                _uiState.value = _uiState.value.copy(recentlyPlayed = state)
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(savedAlbums = MaybachUiState.Loading)
            repository.loadSavedAlbums()
            repository.savedAlbums.collect { state ->
                _uiState.value = _uiState.value.copy(savedAlbums = state)
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(playlists = MaybachUiState.Loading)
            repository.loadPlaylists()
            repository.playlists.collect { state ->
                _uiState.value = _uiState.value.copy(playlists = state)
            }
        }
    }

    fun refresh() {
        loadData()
    }
}

data class HomeUiState(
    val recentlyPlayed: MaybachUiState<List<SpotifyTrack>> = MaybachUiState.Loading,
    val savedAlbums: MaybachUiState<List<SpotifyAlbum>> = MaybachUiState.Loading,
    val playlists: MaybachUiState<List<SpotifyPlaylist>> = MaybachUiState.Loading
)
