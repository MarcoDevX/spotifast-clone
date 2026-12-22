package com.spotifast.ui.components

import com.spotifast.data.Album
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun AlbumCard(
    album: Album,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val painter: androidx.compose.ui.graphics.painter.Painter = if (album.imageUrl != null && album.imageUrl.isNotEmpty()) {
            val context = LocalContext.current
            rememberImagePainter(
                request = ImageRequest.Builder(context)
                    .data(album.imageUrl)
                    .build()
            )
        } else if (album.imageResource != 0) {
            androidx.compose.ui.res.painterResource(album.imageResource)
        } else {
            // Placeholder síncrono sin recursos: evita llamar a painterResource(0) que
            // arrojaría Resources.NotFoundException en tiempo de ejecución.
            object : androidx.compose.ui.graphics.painter.Painter() {
                override fun DrawScope.draw() = drawRect(color = androidx.compose.ui.graphics.Color(0xFF4A4A4A))
            }
        }

        Image(
            painter = painter,
            contentDescription = "Portada de ${album.title}",
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        Text(
            text = album.title,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.padding(top = 8.dp),
            maxLines = 2
        )
        Text(
            text = album.artist,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}
