# 🎧 DynamicCoverArtLockScreen

📘 [Read this in English](README.md)

**DynamicCoverArtLockScreen** es una aplicación nativa para Android que actualiza dinámicamente el fondo de pantalla de tu pantalla de bloqueo con la portada del tema musical que se esté reproduciendo. Utiliza la **API de Spotify** y el **NotificationListenerService** de Android para extraer metadatos de la música desde la barra de notificaciones en tiempo real.

---

## 🚀 Características

- Recupera la información de la canción que se está reproduciendo actualmente desde las notificaciones.
- Usa la API de Spotify para obtener portadas en alta resolución.
- Actualiza automáticamente el fondo de pantalla de bloqueo.
- Código en Kotlin limpio y modular.

---

## 📸 Captura de pantalla

Aquí puedes ver la app trabajando en cada canción que escucho:

<p float="left">
  <img src="screenshots/image_1.png" width="45%" />
  <img src="screenshots/image_2.png" width="45%" />
  <img src="screenshots/image_3.png" width="45%" />
  <img src="screenshots/image_4.png" width="45%" />
</p>

---

## 📒 Tecnologías utilizadas

- **Kotlin** (Android nativo)
- **API de Spotify** para autenticación y metadatos
- **Retrofit** para peticiones de red
- **NotificationListenerService** (Jetpack)
- **Palette KTX** para extraer colores vibrantes de las imágenes

---

## 🔧 Estructura del proyecto

```
com.bryanguerra.dynamiccoverartlockscreen
├── models
│   └── DataModel.kt
├── spotify
│   ├── SpotifyApiManager.kt
│   ├── SpotifyApiService.kt
│   ├── SpotifyAuthApi.kt
│   └── SpotifyAuthManager.kt
├── utils
│   ├── CoverArtManager.kt
│   ├── DownloadUrl.kt
│   └── WallpaperUtils.kt
├── CoverArtLockscreenService.kt
└── MainActivity.kt
```

---

## 📦 Configuración e instalación

1. Clona el repositorio:

```bash
git clone https://github.com/bguerraDev/DynamicCoverArtLockScreen.git
```

2. Crea un archivo `local.properties` en la carpeta raíz y añade tus credenciales de Spotify:

```
SPOTIFY_CLIENT_ID=tu_client_id_aqui
SPOTIFY_CLIENT_SECRET=tu_client_secret_aqui
```

3. Abre el proyecto en **Android Studio**.

4. En el archivo de CoverArtLockscreenService.kt cambia el nombre del paquete del servicio de música, por el que tú uses

5. Compila y ejecuta la app en un dispositivo con **Android 12 (API 31)** o superior.

---

## 🔐 Permisos requeridos

La app necesita los siguientes permisos:

- `SET_WALLPAPER`: Para establecer la portada como fondo de pantalla de bloqueo.
- `MANAGE_EXTERNAL_STORAGE`: Para gestionar archivos de imagen (en Android 11+).
- `READ_MEDIA_IMAGES`: Necesario en Android 13+ para acceder a imágenes.
- Acceso a notificaciones: Necesario para escuchar las canciones en reproducción.

Asegúrate de otorgar el acceso a notificaciones manualmente después de instalar la app.

---

## 📜 Licencia

Este proyecto está licenciado bajo la licencia MIT. No obstante, **es obligatorio otorgar atribución** si usas o modificas cualquier parte del código o idea.

© 2025 Bryan Guerra – Todos los derechos reservados.

