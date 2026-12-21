package com.spotifast.data

import com.spotifast.R

data class Album(
    val id: Int,
    val title: String,
    val artist: String,
    val imageResource: Int = R.drawable.placeholder_album,
    val imageUrl: String? = null,
    val isHighlighted: Boolean = false
)

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val duration: String
)

val DemoAlbums = listOf(
    Album(1, "Midnight Vibes", "Luna", imageResource = R.drawable.album_midnight_vibes, isHighlighted = true),
    Album(2, "Electric Dreams", "Neon Pulse", imageResource = R.drawable.album_electric_dreams),
    Album(3, "Quiet Storm", "Deep Soul", imageResource = R.drawable.album_quiet_storm),
    Album(4, "Neon Nights", "Luna", imageResource = R.drawable.album_neon_nights),
    Album(5, "Velvet Hours", "Deep Soul", imageResource = R.drawable.album_velvet_hours),
    Album(6, "Static Waves", "Neon Pulse", imageResource = R.drawable.album_velvet_hours)
)

val DemoRecentlyPlayed = listOf(
    Album(1, "Midnight Vibes", "Luna", imageResource = R.drawable.album_midnight_vibes),
    Album(3, "Quiet Storm", "Deep Soul", imageResource = R.drawable.album_quiet_storm),
    Album(5, "Velvet Hours", "Deep Soul", imageResource = R.drawable.album_velvet_hours)
)

val DemoRecommended = listOf(
    Album(2, "Electric Dreams", "Neon Pulse", imageResource = R.drawable.album_electric_dreams),
    Album(4, "Neon Nights", "Luna", imageResource = R.drawable.album_neon_nights),
    Album(6, "Static Waves", "Neon Pulse", imageResource = R.drawable.album_velvet_hours)
)

val DemoNowPlaying = Song(
    id = 1,
    title = "Midnight Vibes",
    artist = "Luna",
    album = "Midnight Vibes",
    duration = "3:42"
)
