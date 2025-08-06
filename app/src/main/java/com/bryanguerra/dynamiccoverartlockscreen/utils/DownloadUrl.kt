package com.bryanguerra.dynamiccoverartlockscreen.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class DownloadUrl {

    suspend fun downloadBitmapFromUrl(url: String): Bitmap? = withContext(Dispatchers.IO) {

        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input: InputStream = connection.inputStream
            val bitmap = BitmapFactory.decodeStream(input)
            input.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}