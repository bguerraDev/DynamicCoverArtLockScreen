package com.bryanguerra.dynamiccoverartlockscreen.utils

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object WallpaperUtils {
    fun setLockscreenWallpaper(context: Context, bitmap: Bitmap) {
        val wm = WallpaperManager.getInstance(context)
        wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
    }

    fun getCurrentLockscreenWallpaper(context: Context): Bitmap? {
        val wm = WallpaperManager.getInstance(context)
        return try {
            val pfd = wm.getWallpaperFile(WallpaperManager.FLAG_LOCK)
                ?: wm.getWallpaperFile(WallpaperManager.FLAG_SYSTEM)
            pfd?.use { BitmapFactory.decodeFileDescriptor(it.fileDescriptor) }
        } catch (e: SecurityException) {
            null
        }
    }
}