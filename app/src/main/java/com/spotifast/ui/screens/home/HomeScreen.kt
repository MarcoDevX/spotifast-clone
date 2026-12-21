package com.spotifast.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.spotifast.R
import com.spotifast.data.*
import com.spotifast.ui.components.AlbumCard
import com.spotifast.ui.components.BottomNavigation
import com.spotifast.ui.components.EditorialHighlight
import com.spotifast.ui.components.Header
import com.spotifast.ui.components.MiniPlayer
import com.spotifast.ui.components.SearchBar
import com.spotifast.ui.components.SectionTitle
import com.spotifast.ui.theme.DarkBackground
import com.spotifast.ui.theme.SpotifastTheme

@Composable
fun HomeScreen() {
    SpotifastTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Header(
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                item {
                    SearchBar(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )

                }

                // Highlighted section — editorial composition
                item {
                    SectionTitle(title = "Destacado")
                }
                item {
                    EditorialHighlight()
                }

                // Novedades — horizontal musical section
                item {
                    SectionTitle(title = "Novedades")
                }
                item {
                    MusicalRow(albums = DemoAlbums)
                }

                // Reproducciones recientes — horizontal musical section
                item {
                    SectionTitle(title = "Reproducciones recientes")
                }
                item {
                    MusicalRow(albums = DemoRecentlyPlayed)
                }

                // Recomendadas — horizontal musical section
                item {
                    SectionTitle(title = "Recomendadas para ti")
                }
                item {
                    MusicalRow(albums = DemoRecommended)
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    MiniPlayer(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    BottomNavigation(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MusicalRow(albums: List<Album>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().height(260.dp),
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
