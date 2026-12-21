package com.spotifast.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = DarkBackground,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    MiniPlayer(
                        modifier = Modifier.fillMaxWidth().height(72.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BottomNavigation(
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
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
                }
            }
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
