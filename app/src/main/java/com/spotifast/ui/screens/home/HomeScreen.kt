package com.spotifast.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.data.DemoAlbums
import com.spotifast.ui.components.AlbumCard
import com.spotifast.ui.components.Header
import com.spotifast.ui.components.MiniPlayer
import com.spotifast.ui.components.SearchBar
import com.spotifast.ui.components.SectionTitle
import com.spotifast.ui.theme.SpotifastTheme

@Composable
fun HomeScreen() {
    SpotifastTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp)
            ) {
                Header()
                SearchBar()
                SectionTitle(title = "Novedades")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                ) {
                    items(DemoAlbums) { album ->
                        AlbumCard(
                            title = album.title,
                            artist = album.artist,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                SectionTitle(title = "Reproducciones recientes")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                ) {
                    items(DemoAlbums) { album ->
                        AlbumCard(
                            title = album.title,
                            artist = album.artist,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                MiniPlayer()
            }
        }
    }
}
