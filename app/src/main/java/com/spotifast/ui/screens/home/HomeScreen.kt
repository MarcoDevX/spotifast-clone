package com.spotifast.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.data.*
import com.spotifast.data.AuthCoordinator
import com.spotifast.ui.components.*
import com.spotifast.ui.theme.*

@Composable
fun HomeScreen(repository: SpotifyRepository, coordinator: AuthCoordinator) {
    val viewModel: HomeViewModel = remember { HomeViewModel(repository) }
    val authState by coordinator.authState.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsState()

    val isAuthenticated = authState is AuthCoordinator.AuthState.Connected
    val isConnecting = authState is AuthCoordinator.AuthState.Connecting
    val isError = authState is AuthCoordinator.AuthState.Error

    LaunchedEffect(authState) {
        if (isAuthenticated) {
            viewModel.loadData()
        }
    }

    if (isError || (authState is AuthCoordinator.AuthState.Disconnected && !isConnecting)) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Conecta con Spotify",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Abre Ajustes y vincula tu cuenta de Spotify para ver tu música.",
                    color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Header(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {
            SearchBar(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
            )
        }

        // Destacado editorial
        item {
            SectionTitle(title = "Destacado")
        }
        item {
            EditorialHighlight()
        }

        // Reproducciones recientes
        item {
            SectionTitle(title = "Reproducciones recientes")
        }
        item {
            when (val rp = uiState.recentlyPlayed) {
                is MaybachUiState.Loading -> {
                    Text("Cargando...", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
                is MaybachUiState.Success<List<SpotifyTrack>> -> {
                    MusicalRow(albums = rp.data.map { trackToAlbum(it) })
                }
                is MaybachUiState.Error -> {
                    Text("Error: ${rp.message}", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        // Álbumes guardados
        item {
            SectionTitle(title = "Álbumes guardados")
        }
        item {
            when (val sa = uiState.savedAlbums) {
                is MaybachUiState.Loading -> {
                    Text("Cargando...", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
                is MaybachUiState.Success<List<SpotifyAlbum>> -> {
                    MusicalRow(albums = sa.data.map { albumToAlbum(it) })
                }
                is MaybachUiState.Error -> {
                    Text("Error: ${sa.message}", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        // Playlists
        item {
            SectionTitle(title = "Tus playlists")
        }
        item {
            when (val pl = uiState.playlists) {
                is MaybachUiState.Loading -> {
                    Text("Cargando...", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
                is MaybachUiState.Success<List<SpotifyPlaylist>> -> {
                    MusicalRow(albums = pl.data.map { playlistToAlbum(it) })
                }
                is MaybachUiState.Error -> {
                    Text("Error: ${pl.message}", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MusicalRow(albums: List<Album>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().height(240.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(albums) { album ->
            AlbumCard(
                album = album,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }
    }
}

private fun trackToAlbum(t: SpotifyTrack): Album =
    Album(
        id = t.id.hashCode(),
        title = t.name,
        artist = t.artists,
        imageResource = 0,
        imageUrl = t.albumImageUrl,
        isHighlighted = false
    )

private fun albumToAlbum(a: SpotifyAlbum): Album =
    Album(
        id = a.id.hashCode(),
        title = a.name,
        artist = a.artists,
        imageResource = 0,
        imageUrl = a.imageUrl,
        isHighlighted = false
    )

private fun playlistToAlbum(p: SpotifyPlaylist): Album =
    Album(
        id = p.id.hashCode(),
        title = p.name,
        artist = "${p.tracksTotal} canciones",
        imageResource = 0,
        imageUrl = p.imageUrl,
        isHighlighted = false
    )
