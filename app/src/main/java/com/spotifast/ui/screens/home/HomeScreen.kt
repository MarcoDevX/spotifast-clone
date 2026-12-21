package com.spotifast.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.R
import com.spotifast.data.*
import com.spotifast.ui.components.AlbumCard
import com.spotifast.ui.components.BottomNavigation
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

                // Highlighted section
                item {
                    SectionTitle(title = "Destacado")
                }
                item {
                    HighlightedCard()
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
                    Spacer(modifier = Modifier.height(16.dp))
                    MiniPlayer(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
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

@Composable
fun HighlightedCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(R.drawable.album_midnight_vibes),
            contentDescription = "Portada destacada: Midnight Vibes",
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
        // Glass gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            androidx.compose.ui.graphics.Color(DarkBackground.red, DarkBackground.green, DarkBackground.blue, 0.95f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "Destacado",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                color = androidx.compose.ui.graphics.Color(1f, 1f, 1f, 0.7f)
            )
            Text(
                text = "Midnight Vibes",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                color = androidx.compose.ui.graphics.Color.White,
                maxLines = 2
            )
            Text(
                text = "por Luna",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = androidx.compose.ui.graphics.Color(1f, 1f, 1f, 0.8f)
            )
        }
    }
}
