package com.spotifast.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import com.spotifast.data.SpotifyAppRemoteManager
import com.spotifast.ui.theme.GlassSurface
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun MiniPlayer(
    appRemote: SpotifyAppRemoteManager?,
    modifier: Modifier = Modifier
) {
    val playerState = appRemote?.playerStateFlow()?.collectAsState(initial = null)?.value

    val trackName = playerState?.track?.name ?: "Sin reproducción"
    val trackArtist = playerState?.track?.artist?.name ?: ""
    val trackImageUri = playerState?.track?.imageUri
    val isPaused = playerState?.isPaused ?: true

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassSurface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Portada del track en reproducción (estado real del reproductor)
        if (trackImageUri != null) {
            Image(
                painter = rememberImagePainter(
                    request = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                        .data(trackImageUri.toString())
                        .build()
                ),
                contentDescription = "Portada reproduciendo: $trackName",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF4A4A4A))
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (appRemote == null || !appRemote.isConnected) "Conectando a Spotify..." else "Reproduciendo ahora",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Text(
                text = trackName,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = trackArtist,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier.padding(start = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appRemote != null && appRemote.isConnected) {
                IconButton(onClick = { if (isPaused) appRemote.resume() else appRemote.pause() }) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayCircle else Icons.Default.PauseCircle,
                        contentDescription = if (isPaused) "Reanudar" else "Pausar",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { appRemote.skipNext() }) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Siguiente",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { appRemote.skipPrevious() }) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = Color.White
                    )
                }
            } else {
                IconButton(onClick = { /* sin conexión */ }) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Conectando",
                        tint = Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}
