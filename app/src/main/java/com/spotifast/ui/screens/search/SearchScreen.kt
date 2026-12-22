package com.spotifast.ui.screens.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.spotifast.data.SpotifyAppRemoteManager
import com.spotifast.data.*
import com.spotifast.data.AuthCoordinator
import com.spotifast.ui.components.*
import com.spotifast.ui.theme.*

@Composable
fun SearchScreen(
    repository: SpotifyRepository,
    appRemote: SpotifyAppRemoteManager? = null,
    coordinator: AuthCoordinator
) {
    val viewModel: SearchViewModel = remember { SearchViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()
    var connectionError by remember { mutableStateOf(false) }

    val authState by coordinator.authState.collectAsStateWithLifecycle()

    val isAuthenticated = authState is AuthCoordinator.AuthState.Connected
    val isConnecting = authState is AuthCoordinator.AuthState.Connecting
    val isError = authState is AuthCoordinator.AuthState.Error

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        if (isError || (authState is AuthCoordinator.AuthState.Disconnected && !isConnecting)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Conecta con Spotify",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Abre Ajustes y vincula tu cuenta de Spotify para buscar música.",
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                )
            }
            return
        }

        SearchBar(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            onSearch = { query ->
                viewModel.search(query)
            }
        )

        if (connectionError) {
            Text(
                text = "No hay conexión con Spotify. Conéctate primero.",
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }

        SectionTitle(title = "Canciones")

        when (val tracks = uiState.tracks) {
            is MaybachUiState.Loading -> {
                Text("Buscando...", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
            is MaybachUiState.Success<List<SpotifyTrack>> -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(tracks.data) { track ->
                        TrackRow(
                            track = track,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            onPlay = { uri ->
                                if (appRemote == null || !appRemote.isConnected) {
                                    connectionError = true
                                } else {
                                    appRemote.play(uri)
                                    Unit
                                }
                            }
                        )
                    }
                }
            }
            is MaybachUiState.Error -> {
                Text("Error: ${tracks.message}", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
        }

        SectionTitle(title = "Álbumes")

        when (val albums = uiState.albums) {
            is MaybachUiState.Loading -> {
                Text("Buscando...", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
            is MaybachUiState.Success<List<SpotifyAlbum>> -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(albums.data) { album ->
                        AlbumCard(
                            album = Album(
                                id = album.id.hashCode(),
                                title = album.name,
                                artist = album.artists,
                                imageResource = 0,
                                imageUrl = album.imageUrl
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    }
                }
            }
            is MaybachUiState.Error -> {
                Text("Error: ${albums.message}", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
        }

        SectionTitle(title = "Artistas")

        when (val artists = uiState.artists) {
            is MaybachUiState.Loading -> {
                Text("Buscando...", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
            is MaybachUiState.Success<List<SpotifyArtist>> -> {
                if (artists.data.isEmpty()) {
                    Text("No se encontraron artistas", color = TextSecondary, modifier = Modifier.fillMaxWidth())
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(artists.data) { artist ->
                            Text(
                                text = artist.name,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            is MaybachUiState.Error -> {
                Text("Error: ${artists.message}", color = TextSecondary, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
