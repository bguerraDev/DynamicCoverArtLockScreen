package com.bryanguerra.dynamiccoverartlockscreen.models

data class SpotifyTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int
)

data class SpotifySearchResponse(
    val tracks: Tracks
)

data class Tracks(
    val items: List<Track>
)

data class Track(
    val name: String,
    val album: Album,
    val artists: List<Artist>
)

data class Album(
    val name: String,
    val album_type: String?,
    val images: List<Image>
)

data class Image(
    val url: String,
    val height: Int,
    val width: Int
)

data class Artist(
    val name: String
)
