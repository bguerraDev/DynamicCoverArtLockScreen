package com.bryanguerra.dynamiccoverartlockscreen.spotify

import android.util.Log
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SpotifyApiManager {
    private const val BASE_URL = "https://api.spotify.com/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(SpotifyApiService::class.java)

    suspend fun getBestCoverArtUrl(
        accessToken: String,
        trackTitle: String,
        artistName: String
    ): String? {
        val query = "track:\"$trackTitle\" artist:\"$artistName\""
        val response = api.searchTrack(
            authHeader = "Bearer $accessToken",
            query = query
        )
        Log.d("SpotifyApiManager", "Query: $query")
        Log.d("SpotifyApiManager", "Response: $response")

        val normalizedTitle = trackTitle.trim().lowercase()
        // Divide artistas por coma y normaliza
        val inputArtists =
            artistName.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

        // Coincidencia exacta de título y todos los artistas
        val filtered = response.tracks.items.filter { track ->
            track.name.trim().lowercase() == normalizedTitle &&
                    inputArtists.all { inputArtist ->
                        track.artists.any { it.name.trim().lowercase() == inputArtist }
                    }
        }

        // Si no hay coincidencia exacta, relaja: título exacto y al menos un artista coincide
        val relaxed = if (filtered.isEmpty()) {
            response.tracks.items.filter { track ->
                track.name.trim().lowercase() == normalizedTitle &&
                        track.artists.any { it.name.trim().lowercase() in inputArtists }
            }
        } else filtered

        // Prioriza álbumes de estudio
        val best = relaxed.sortedBy {
            when (it.album.album_type?.lowercase()) {
                "album" -> 0
                "single" -> 1
                "compilation" -> 2
                else -> 3
            }
        }.firstOrNull()

        return best?.album?.images?.maxByOrNull { it.width * it.height }?.url
    }
}
