package com.bryanguerra.dynamiccoverartlockscreen

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.bryanguerra.dynamiccoverartlockscreen.spotify.SpotifyAuthManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var previewImage: ImageView
    private lateinit var switchEnable: SwitchCompat
    private lateinit var btnSelectWallpaper: Button
    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>
    private lateinit var btnConnectSpotify: Button
    private lateinit var tvSpotifyTokenStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewImage = findViewById(R.id.previewImage)
        switchEnable = findViewById(R.id.switchEnable)
        btnSelectWallpaper = findViewById(R.id.btnSelectWallpaper)
        btnConnectSpotify = findViewById(R.id.btnConnectSpotify)
        tvSpotifyTokenStatus = findViewById(R.id.tvSpotifyTokenStatus)

        // Cargar previsualización si ya hay fondo guardado
        getSavedWallpaperUri()?.let { uri ->
            try {
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, takeFlags)
                previewImage.setImageURI(uri)
            } catch (e: SecurityException) {
                Log.e("MainActivity", "No se tiene permiso para acceder a la URI: $uri", e)
            }
        }
        createActivityForResult()

        selectOriginalWallpaperListener()

        switchEnableListener()

        btnConnectSpotifyListener()

        updateSpotifyTokenStatus()
    }

    private fun updateSpotifyTokenStatus() {
        CoroutineScope(Dispatchers.IO).launch {
            val token = SpotifyAuthManager.getAccessToken(this@MainActivity)
            val status = when {
                token == null -> "No autenticado"
                else -> "Token válido"
            }
            withContext(Dispatchers.Main) {
                tvSpotifyTokenStatus.text = getString(R.string.estado_de_spotify, status)
            }
        }
    }

    private fun btnConnectSpotifyListener() {
        btnConnectSpotify.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val token = SpotifyAuthManager.fetchAccessToken()
                withContext(Dispatchers.Main) {
                    token?.let {
                        Toast.makeText(this@MainActivity, "Token obtenido correctamente", Toast.LENGTH_SHORT).show()
                        Log.d("MainActivity", "Token obtenido correctamente: $token")
                    } ?: Toast.makeText(
                        this@MainActivity,
                        "Error al obtener el token de Spotify",
                        Toast.LENGTH_SHORT
                    ).show()

                }
            }
        }
    }

    private fun switchEnableListener() {
        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Solicita permiso de notificaciones si no lo tiene
                if (!CoverArtLockscreenService.isNotificationListenerEnabled(this)) {
                    startService(Intent(this, CoverArtLockscreenService::class.java))
                } else {
                    //Detener el servicio
                    stopService(Intent(this, CoverArtLockscreenService::class.java))
                }
            }
        }
    }

    private fun createActivityForResult() {
        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                data?.data?.let { uri ->
                    // Persistir el permiso para la URI
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    saveWallpaperUri(uri)
                    previewImage.setImageURI(uri)
                }
            }
        }
    }

    private fun selectOriginalWallpaperListener() {
        btnSelectWallpaper.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            }
            pickImageLauncher.launch(intent)
        }
    }

    private fun saveWallpaperUri(uri: Uri) {
        getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)
            .edit().putString("original_wallpaper_uri", uri.toString()).apply()
    }

    private fun getSavedWallpaperUri(): Uri? {
        val uriString = getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)
            .getString("original_wallpaper_uri", null)
        return uriString?.let { Uri.parse(it) }
    }

}