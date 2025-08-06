package com.bryanguerra.dynamiccoverartlockscreen.spotify

import com.bryanguerra.dynamiccoverartlockscreen.models.SpotifyTokenResponse
import retrofit2.http.*

interface SpotifyAuthApi {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun getAccessToken(
        @Header("Authorization") authorization: String,
        @Field("grant_type") grantType: String,
    ): SpotifyTokenResponse
}