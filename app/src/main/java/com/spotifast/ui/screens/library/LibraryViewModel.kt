package com.spotifast.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.spotifast.data.*

class LibraryViewModel(private val repository: SpotifyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(playlists = MaybachUiState.Loading)
            repository.loadPlaylists()
            repository.playlists.collect { state ->
                _uiState.value = _uiState.value.copy(playlists = state)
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
            _uiState.value = _uiState.value.copy(savedTracks = MaybachUiState.Loading)
            repository.loadSavedTracks()
            repository.uiState.collect { state ->
                _uiState.value = _uiState.value.copy(savedTracks = state)
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(userProfile = MaybachUiState.Loading)
            repository.loadUserProfile()
            repository.userProfile.collect { state ->
                _uiState.value = _uiState.value.copy(userProfile = state)
            }
        }
    }

    fun loadPlaylistItems(playlistId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(playlistItems = MaybachUiState.Loading)
            repository.loadPlaylistItems(playlistId)
            repository.playlistItems.collect { state ->
                _uiState.value = _uiState.value.copy(playlistItems = state)
            }
        }
    }

    fun refresh() {
        loadData()
    }
}

data class LibraryUiState(
    val playlists: MaybachUiState<List<SpotifyPlaylist>> = MaybachUiState.Loading,
    val savedAlbums: MaybachUiState<List<SpotifyAlbum>> = MaybachUiState.Loading,
    val savedTracks: MaybachUiState<List<SpotifyTrack>> = MaybachUiState.Loading,
    val playlistItems: MaybachUiState<List<SpotifyTrack>> = MaybachUiState.Loading,
    val userProfile: MaybachUiState<SpotifyUserProfile?> = MaybachUiState.Loading
)
