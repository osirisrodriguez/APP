package com.yomu.xvideos.data

/** Fuente (sitio) desde la que se obtiene el contenido. */
enum class Source(
    val id: String,
    val label: String,
    val baseUrl: String,
) {
    XVIDEOS("xvideos", "XVideos", "https://www.xvideos.es"),
    XHAMSTER("xhamster", "xHamster", "https://es.xhamster.com"),
    OKXXX("okxxx", "OK.XXX", "https://es.ok.xxx"),
    MUYZORRAS("muyzorras", "MuyZorras", "https://www.muyzorras.com");

    companion object {
        val all: List<Source> = entries

        fun fromId(id: String?): Source =
            entries.firstOrNull { it.id == id } ?: XVIDEOS
    }
}
