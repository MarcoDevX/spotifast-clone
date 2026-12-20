package com.spotifast.ui

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

data class Track(val id: String, val name: String, val artist: String)

@Composable
fun LibraryScreen(tracks: List<Track>) {
    LazyColumn {
        items(tracks) { track ->
            Text("${track.name} - ${track.artist}")
        }
    }
}
