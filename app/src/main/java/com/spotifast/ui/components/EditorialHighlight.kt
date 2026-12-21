package com.spotifast.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spotifast.R
import com.spotifast.ui.theme.AccentColor
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun EditorialHighlight(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Portada cuadrada respetando su proporción
        Image(
            painter = painterResource(R.drawable.album_neon_nights),
            contentDescription = "Destacado editorial",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "DESTACADO",
                color = AccentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Midnight Neon Vibes",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 2
            )
            Text(
                text = "La selección definitiva de música electrónica.",
                color = TextSecondary,
                fontSize = 14.sp,
                maxLines = 2,
                lineHeight = 20.sp
            )
        }

        // Acción visual de reproducción
        androidx.compose.material3.IconButton(
            onClick = { /* reproducir destacado */ },
            modifier = Modifier.size(48.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.PlayCircle,
                contentDescription = "Reproducir destacado",
                tint = AccentColor
            )
        }
    }
}
