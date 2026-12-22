package com.spotifast.ui.screens.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.spotifast.data.AuthCoordinator
import com.spotifast.data.*
import com.spotifast.ui.components.*
import com.spotifast.ui.theme.*

@Composable
fun LibraryScreen(repository: SpotifyRepository, coordinator: AuthCoordinator) {
    val viewModel: LibraryViewModel = remember { LibraryViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()

    val authState by coordinator.authState.collectAsStateWithLifecycle()

    val isAuthenticated = authState is AuthCoordinator.AuthState.Connected
    val isConnecting = authState is AuthCoordinator.AuthState.Connecting
    val isError = authState is AuthCoordinator.AuthState.Error

    LaunchedEffect(authState) {
        if (isAuthenticated) {
            viewModel.loadData()
        }
    }

    if (isError || (authState is AuthCoordinator.AuthState.Disconnected && !isConnecting)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = "Conecta con Spotify",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Abre Ajustes y vincula tu cuenta de Spotify para ver tu biblioteca.",
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(
            text = "Biblioteca",
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SectionTitle(title = "Tus playlists")

        when (val playlists = uiState.playlists) {
            is MaybachUiState.Loading -> {
                Text("Cargando playlists...", color = TextSecondary)
            }
            is MaybachUiState.Success<List<SpotifyPlaylist>> -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(playlists.data) { playlist ->
                        AlbumCard(
                            album = Album(
                                id = playlist.id.hashCode(),
                                title = playlist.name,
                                artist = "${playlist.tracksTotal} canciones",
                                imageResource = 0,
                                imageUrl = playlist.imageUrl
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            onClick = {
                                // Cargar los items de la playlist al hacer clic
                                viewModel.loadPlaylistItems(playlist.id)
                            }
                        )
                    }
                }
            }
            is MaybachUiState.Error -> {
                Text("Error: ${playlists.message}", color = TextSecondary)
            }
        }

        SectionTitle(title = "Canciones guardadas")

        when (val savedTracks = uiState.savedTracks) {
            is MaybachUiState.Loading -> {
                Text("Cargando canciones...", color = TextSecondary)
            }
            is MaybachUiState.Success<List<SpotifyTrack>> -> {
                if (savedTracks.data.isEmpty()) {
                    Text("No tienes canciones guardadas", color = TextSecondary)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(savedTracks.data) { track ->
                            TrackRow(
                                track = track,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                onPlay = { uri ->
                                    // Reproducir track guardado
                                }
                            )
                        }
                    }
                }
            }
            is MaybachUiState.Error -> {
                Text("Error: ${savedTracks.message}", color = TextSecondary)
            }
        }

        SectionTitle(title = "Álbumes guardados")

        when (val savedAlbums = uiState.savedAlbums) {
            is MaybachUiState.Loading -> {
                Text("Cargando álbumes...", color = TextSecondary)
            }
            is MaybachUiState.Success<List<SpotifyAlbum>> -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(savedAlbums.data) { album ->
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
                Text("Error: ${savedAlbums.message}", color = TextSecondary)
            }
        }

        when (val profile = uiState.userProfile) {
            is MaybachUiState.Success<SpotifyUserProfile?> -> {
                if (profile.data != null) {
                    SectionTitle(title = "Perfil")
                    Text(
                        text = "Conectado como ${profile.data.displayName ?: profile.data.id}",
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                }
            }
            else -> Unit
        }
    }
}
