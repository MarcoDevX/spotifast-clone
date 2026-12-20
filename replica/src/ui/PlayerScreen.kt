package com.spotifast.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlayerScreen(currentTrack: String?, onPlayPause: () -> Unit) {
    // BUG FIX: Use rememberSaveable to persist state across configuration changes (rotation)
    val trackTitle = rememberSaveable { currentTrack ?: "No hay música sonando" }
    
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Text(text = trackTitle)
        Button(onClick = onPlayPause) {
            Text("Reproducir/Pausa")
        }
    }
}
