package com.spotifast.data

data class Album(val id: Int, val title: String, val artist: String)

val DemoAlbums = listOf(
    Album(1, "Midnight Vibes", "Luna"),
    Album(2, "Electric Dreams", "Neon Pulse"),
    Album(3, "Quiet Storm", "Deep Soul")
)
