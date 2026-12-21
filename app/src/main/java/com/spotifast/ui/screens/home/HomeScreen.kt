package com.spotifast.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Header(
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                SearchBar(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                // Highlighted section with large featured album
                SectionTitle(title = "Destacado")
                HighlightedCard()

                SectionTitle(title = "Novedades")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                ) {
                    items(DemoAlbums) { album ->
                        AlbumCard(
                            album = album,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                SectionTitle(title = "Reproducciones recientes")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                ) {
                    items(DemoRecentlyPlayed) { album ->
                        AlbumCard(
                            album = album,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                SectionTitle(title = "Recomendadas para ti")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                ) {
                    items(DemoRecommended) { album ->
                        AlbumCard(
                            album = album,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                MiniPlayer(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                BottomNavigation(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
fun HighlightedCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.album_midnight_vibes),
            contentDescription = "Portada destacada: Midnight Vibes",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Glass gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(DarkBackground.red, DarkBackground.green, DarkBackground.blue, 0.95f)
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
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = "Midnight Vibes",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2
            )
            Text(
                text = "por Luna",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
