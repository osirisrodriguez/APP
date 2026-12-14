package com.yomu.xvideos.data

/**
 * Elemento de video mostrado en la app.
 *
 * [url] es la URL absoluta de la página del video y se usa como clave única.
 */
data class Video(
    val url: String,
    val title: String,
    val thumbnail: String = "",
    val duration: String = "",
    val quality: String = "",
    val savedAt: Long = System.currentTimeMillis(),
    val source: Source = Source.XVIDEOS,
)

/** Opción de reproducción resuelta desde la página de un video. */
data class StreamOption(
    val label: String,
    val url: String,
    val mimeType: String,
)

/** Datos adicionales extraídos de la página del video. */
data class VideoDetails(
    val title: String,
    val performers: List<String>,
    val tags: List<String>,
    val streams: List<StreamOption>,
)
