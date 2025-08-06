package com.bryanguerra.dynamiccoverartlockscreen

import android.app.Notification
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.bryanguerra.dynamiccoverartlockscreen.spotify.SpotifyApiManager
import com.bryanguerra.dynamiccoverartlockscreen.spotify.SpotifyAuthManager
import com.bryanguerra.dynamiccoverartlockscreen.utils.CoverArtManager
import com.bryanguerra.dynamiccoverartlockscreen.utils.DownloadUrl
import com.bryanguerra.dynamiccoverartlockscreen.utils.WallpaperUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CoverArtLockscreenService : NotificationListenerService() {

    private val PACKAGE_NAME_RI_MUSIC = "it.fast4x.rimusic"
    private var lastAlbumId: String? = null
    private var originalWallpaper: Bitmap? = null

    companion object {
        fun isNotificationListenerEnabled(context: Context): Boolean {
            val cn = ComponentName(context, CoverArtLockscreenService::class.java)
            val flat =
                Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            return flat != null && flat.contains(cn.flattenToString())
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("CoverArtService", "Notification listener connected")
        originalWallpaper = WallpaperUtils.getCurrentLockscreenWallpaper(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val notification = sbn.notification

        if (sbn.packageName == PACKAGE_NAME_RI_MUSIC) {
            Log.d("CoverArtService", "Nueva notificación recibida de: ${sbn.packageName}")
            Log.d("CoverArtService", "Extras: ${notification.extras.keySet()}")
        }

        if (notification.category == Notification.CATEGORY_TRANSPORT) {
            val extras = notification.extras
            val trackTitle = extras.getString(Notification.EXTRA_TITLE) ?: return
            val artist = extras.getString(Notification.EXTRA_TEXT) ?: return
            val subText = extras.getString(Notification.EXTRA_SUB_TEXT)
            Log.d("CoverArtService", "Canción: $trackTitle | Artista: $artist | Subtexto: $subText")

            val ctx = applicationContext

            CoroutineScope(Dispatchers.IO).launch {
                var accessToken = SpotifyAuthManager.getAccessToken(ctx)
                if (accessToken == null) {
                    // Fetch a new access token
                    accessToken = SpotifyAuthManager.fetchAccessToken()
                }

                if (accessToken == null) {
                    Log.e("CoverArtService", "Failed to obtain Spotify access token")
                    return@launch
                }

                var coverArtUrl: String? = null
                try {
                    coverArtUrl = SpotifyApiManager.getBestCoverArtUrl(
                        accessToken = accessToken,
                        trackTitle = trackTitle,
                        artistName = artist
                    )
                } catch (e: retrofit2.HttpException) {
                    if (e.code() == 401) {
                        // Access token expired, fetch a new one and retry
                        accessToken = SpotifyAuthManager.fetchAccessToken()
                        coverArtUrl = accessToken?.let {
                            SpotifyApiManager.getBestCoverArtUrl(
                                accessToken = it,
                                trackTitle = trackTitle,
                                artistName = artist
                            )
                        }
                    } else {
                        Log.e("CoverArtService", "Error getting cover art: ${e.message}")
                    }
                } catch (e: Exception) {
                    Log.e("CoverArtService", "Error getting cover art: ${e.message}")
                }

                if (coverArtUrl != null) {
                    val bitmapDownload = DownloadUrl().downloadBitmapFromUrl(coverArtUrl)
                    if (bitmapDownload != null) {
                        val gradientWallpaper = CoverArtManager.createLinearGradientWallpaper(ctx, bitmapDownload)
                        WallpaperUtils.setLockscreenWallpaper(ctx, gradientWallpaper)
                        Log.d("CoverArtService", "Cover art URL: $coverArtUrl")
                        Log.d("CoverArtService", "Cover art downloaded and wallpaper updated: $gradientWallpaper")
                    }
                } else {
                    Log.d("CoverArtService", "No cover art found for the current song")
                }
            }
        }
    }


    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        // Si se elimina la notificación de reproducción, restaura el fondo original seleccionado por el usuario
        if (sbn.notification.category == Notification.CATEGORY_TRANSPORT) {
            restoreOriginalWallpaper(this)
            Log.d(
                "CoverArtService",
                "Lockscreen restaurado al fondo original seleccionado por el usuario"
            )
            lastAlbumId = null
        }
    }

    private fun restoreOriginalWallpaper(context: Context) {
        val uriString = context.getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)
            .getString("original_wallpaper_uri", null)
        if (uriString != null) {
            val uri = Uri.parse(uriString)
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    if (bitmap != null) {
                        WallpaperManager.getInstance(context)
                            .setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                    } else {
                        Log.e(
                            "CoverArtService",
                            "No se pudo decodificar el bitmap del fondo original"
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("CoverArtService", "Error restaurando el fondo original: ${e.message}")
            }
        } else {
            Log.e("CoverArtService", "No hay fondo original guardado para restaurar")
        }
    }
}