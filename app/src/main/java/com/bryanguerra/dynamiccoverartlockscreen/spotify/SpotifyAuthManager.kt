package com.bryanguerra.dynamiccoverartlockscreen.spotify

import android.content.Context
import android.util.Base64
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.bryanguerra.dynamiccoverartlockscreen.BuildConfig

object SpotifyAuthManager {
    private const val BASE_URL = "https://accounts.spotify.com/"
    private const val PREFS_NAME = "spotify_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_EXPIRES_AT = "expires_at"

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(SpotifyAuthApi::class.java)

    // Guarda el token y su expiración en SharedPreferences
    private fun saveToken(context: Context, token: String, expiresIn: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val expiresAt = System.currentTimeMillis() + expiresIn * 1000
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, token)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    // Devuelve el token si sigue siendo válido, si no, lo renueva automáticamente
    suspend fun getAccessToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val token = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0)
        return if (token != null && System.currentTimeMillis() < expiresAt) {
            token
        } else {
            val newToken = fetchAccessToken()
            // Si obtienes el expires_in del response, guárdalo aquí
            if (newToken != null) {
                // Por ejemplo, si expires_in = 3600
                saveToken(context, newToken, 3600)
            }
            newToken
        }
    }

    // Tu method actual para obtener un token nuevo
    suspend fun fetchAccessToken(): String? {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID
        val clientSecret = BuildConfig.SPOTIFY_CLIENT_SECRET
        val credentials = "$clientId:$clientSecret"
        val basicAuth = "Basic " + Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
        return try {
            val response = api.getAccessToken(basicAuth, "client_credentials")
            response.access_token
        } catch (e: Exception) {
            null
        }
    }
}
