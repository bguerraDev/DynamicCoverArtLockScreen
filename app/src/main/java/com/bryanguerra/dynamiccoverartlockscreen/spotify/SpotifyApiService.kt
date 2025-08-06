package com.bryanguerra.dynamiccoverartlockscreen.spotify

import com.bryanguerra.dynamiccoverartlockscreen.models.SpotifySearchResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface SpotifyApiService {
    @GET("v1/search")
    suspend fun searchTrack(
        @Header("Authorization") authHeader: String,
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 5,
        @Query("market") market: String = "ES"
    ): SpotifySearchResponse
}