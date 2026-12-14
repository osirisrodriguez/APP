package com.yomu.xvideos.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Scraper multi-fuente.
 *
 * Cada [Source] tiene su propia URL de búsqueda y su propio formato HTML. La
 * búsqueda y la portada se leen del HTML, y la URL real de reproducción se
 * extrae de la página del video (HLS o MP4).
 */
class VideoApi {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun search(source: Source, query: String, page: Int): List<Video> =
        withContext(Dispatchers.IO) {
            parseSearch(source, fetch(searchUrl(source, query, page), source))
        }

    /** Descarga la página del video y extrae título, protagonistas, etiquetas y streams. */
    suspend fun details(
        source: Source,
        videoUrl: String,
        fallbackTitle: String,
    ): VideoDetails = withContext(Dispatchers.IO) {
        val html = fetch(videoUrl, source)
        val streams = if (source == Source.MUYZORRAS) {
            muyzorrasStreams(html, videoUrl)
        } else {
            parseStreams(source, html)
        }
        if (streams.isEmpty()) {
            throw IllegalStateException(
                "La página no expuso ningún stream reproducible. " +
                    "Puede que el formato del sitio haya cambiado."
            )
        }
        parseDetails(source, html, fallbackTitle, streams)
    }

    private fun searchUrl(source: Source, query: String, page: Int): String {
        val term = URLEncoder.encode(query.trim(), "UTF-8")
        val blank = query.isBlank()
        return when (source) {
            Source.XVIDEOS ->
                if (blank) "${source.baseUrl}/?p=$page"
                else "${source.baseUrl}/?k=$term&p=$page"

            Source.XHAMSTER ->
                if (blank) "${source.baseUrl}/?page=${page + 1}"
                else "${source.baseUrl}/search/$term?page=${page + 1}"

            Source.OKXXX ->
                if (blank) {
                    if (page == 0) "${source.baseUrl}/"
                    else "${source.baseUrl}/?page=${page + 1}"
                } else {
                    if (page == 0) "${source.baseUrl}/search/$term/"
                    else "${source.baseUrl}/search/$term/${page + 1}/"
                }

            Source.MUYZORRAS ->
                if (blank) {
                    if (page == 0) "${source.baseUrl}/videos/"
                    else "${source.baseUrl}/videos/${page + 1}/"
                } else {
                    val slug = muyzorrasSlug(query)
                    if (page == 0) "${source.baseUrl}/tags/$slug"
                    else "${source.baseUrl}/tags/$slug/${page + 1}"
                }
        }
    }

    private fun muyzorrasSlug(query: String): String {
        val cleaned = java.text.Normalizer
            .normalize(query.trim().lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
        return cleaned.ifBlank { "sexo" }
    }

    private fun fetch(
        url: String,
        source: Source,
        referer: String = source.baseUrl + "/",
    ): String {
        var lastCode = 0
        repeat(MAX_FETCH_ATTEMPTS) { attempt ->
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "es-ES,es;q=0.9,en;q=0.6")
                .header("Referer", referer)
                .header("Cookie", cookieFor(url))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    return response.body?.string().orEmpty()
                }
                lastCode = response.code
                if (attempt < MAX_FETCH_ATTEMPTS - 1 && (lastCode == 429 || lastCode in 500..599)) {
                    Thread.sleep(400L * (attempt + 1))
                    return@use
                }
                throw IllegalStateException(httpErrorMessage(lastCode))
            }
        }
        throw IllegalStateException(httpErrorMessage(lastCode))
    }

    private fun cookieFor(url: String): String =
        if (url.contains("pornhub.", ignoreCase = true)) {
            "platform=pc; age_verified=1; accessAgeDisclaimerPH=1"
        } else {
            "age_verified=1; has_verified=1; adult=1"
        }

    private fun httpErrorMessage(code: Int): String = when (code) {
        403 -> "El servidor bloqueó la solicitud (HTTP 403). " +
            "Puede ser el control parental del operador o un filtro de la red. Prueba con otra conexión."
        451 -> "Contenido no disponible por restricciones legales o regionales (HTTP 451)."
        429 -> "Demasiadas solicitudes (HTTP 429). Espera un momento e inténtalo de nuevo."
        404 -> "El contenido ya no está disponible (HTTP 404)."
        in 500..599 -> "El servidor no está disponible (HTTP $code). Inténtalo más tarde."
        else -> "El servidor respondió HTTP $code."
    }

    private fun parseSearch(source: Source, html: String): List<Video> {
        val doc = Jsoup.parse(html, source.baseUrl)
        val blocks = when (source) {
            Source.XVIDEOS -> doc.select("div.mozaique div.thumb, div.mozaique div.thumb-block")
            Source.XHAMSTER -> doc.select("div.thumb-list__item.video-thumb")
            Source.OKXXX -> doc.select("div.item.thumb-bl-video, div.thumb-bl-video")
            Source.MUYZORRAS -> doc.select("div.ltv article, article")
        }
        val seen = LinkedHashSet<String>()
        return blocks.mapNotNull { toVideo(source, it) }.filter { seen.add(it.url) }
    }

    private fun toVideo(source: Source, element: Element): Video? = when (source) {
        Source.XVIDEOS -> xvideosVideo(element)
        Source.XHAMSTER -> xhamsterVideo(element)
        Source.OKXXX -> okVideo(element)
        Source.MUYZORRAS -> muyzorrasVideo(element)
    }

    private fun xvideosVideo(element: Element): Video? {
        val titleLink = element.selectFirst("p.title a[href]")
        val link = titleLink ?: element.selectFirst("a[href*=/video]") ?: return null
        val href = link.attr("href").trim()
        if (href.isEmpty()) return null

        val img = element.selectFirst("img")
        val thumbnail = thumbnailUrl(img, Source.XVIDEOS)
        val title = titleLink?.attr("title")?.trim().orEmpty()
            .ifBlank { titleLink?.text()?.trim().orEmpty() }
            .ifBlank { img?.attr("alt")?.trim().orEmpty() }
        val duration = element.selectFirst(".duration")?.text()?.trim().orEmpty()
        val quality = element.selectFirst(".video-hd-mark, .hdx-mark")?.text()?.trim().orEmpty()

        return Video(
            url = absolute(href, Source.XVIDEOS),
            title = title.ifBlank { "Video" },
            thumbnail = thumbnail,
            duration = duration,
            quality = quality,
            source = Source.XVIDEOS,
        )
    }

    private fun xhamsterVideo(element: Element): Video? {
        val link = element.selectFirst(
            "a.video-thumb-info__name[href], a.video-thumb__image-container[href], a[href*=/videos/]"
        ) ?: return null
        val href = link.attr("href").trim()
        if (href.isEmpty()) return null

        val img = element.selectFirst("img.thumb-image-container__image, img[data-role=thumb-preview-img], img")
        val thumbnail = thumbnailUrl(img, Source.XHAMSTER)
        val title = link.attr("title").trim().ifBlank { link.text().trim() }
            .ifBlank { img?.attr("alt")?.trim().orEmpty() }
        val duration = element.selectFirst(".thumb-image-container__duration")?.text()?.trim().orEmpty()
        val quality = element.selectFirst(".thumb-image-container__icon, .video-thumb__quality")
            ?.text()?.trim().orEmpty()

        return Video(
            url = absolute(href, Source.XHAMSTER),
            title = title.ifBlank { "Video" },
            thumbnail = thumbnail,
            duration = duration,
            quality = quality,
            source = Source.XHAMSTER,
        )
    }

    private fun okVideo(element: Element): Video? {
        val link = element.selectFirst("a[href*=/video/]") ?: return null
        val href = link.attr("href").trim()
        if (href.isEmpty()) return null

        val img = element.selectFirst("img.thumb, img")
        val thumbnail = thumbnailUrl(img, Source.OKXXX)
        val title = link.attr("title").trim().ifBlank { img?.attr("alt")?.trim().orEmpty() }
            .ifBlank { link.text().trim() }
        val duration = element.selectFirst("ul.video-meta li span")?.text()?.trim().orEmpty()

        return Video(
            url = absolute(href, Source.OKXXX),
            title = title.ifBlank { "Video" },
            thumbnail = thumbnail,
            duration = duration,
            source = Source.OKXXX,
        )
    }

    private fun muyzorrasVideo(element: Element): Video? {
        val link = element.selectFirst("figcaption h3 a[href], .if > a[href]")
            ?: element.selectFirst("a[href*=/videos/]")
            ?: return null
        val href = link.attr("href").trim()
        if (href.isEmpty() || !href.contains("/videos/")) return null

        val provider = element.selectFirst(".itb")?.text()?.trim().orEmpty()
        if (provider.isNotBlank() &&
            MUYZORRAS_PROVIDERS.none { provider.contains(it, ignoreCase = true) }
        ) {
            return null
        }

        val img = element.selectFirst("img[data-src], img.lz, img")
        val thumbnail = thumbnailUrl(img, Source.MUYZORRAS)
        val title = link.attr("title").trim().ifBlank { link.text().trim() }
            .ifBlank { img?.attr("alt")?.trim().orEmpty() }

        var duration = ""
        var quality = ""
        element.selectFirst(".rh")?.select("span")?.forEach { span ->
            val text = span.text().trim()
            when {
                duration.isBlank() && DURATION_REGEX.matches(text) -> duration = text
                quality.isBlank() && HD_REGEX.matches(text) -> quality = text
            }
        }

        return Video(
            url = absolute(href, Source.MUYZORRAS),
            title = title.ifBlank { "Video" },
            thumbnail = thumbnail,
            duration = duration,
            quality = quality,
            source = Source.MUYZORRAS,
        )
    }

    private fun parseDetails(
        source: Source,
        html: String,
        fallbackTitle: String,
        streams: List<StreamOption>,
    ): VideoDetails {
        val doc = Jsoup.parse(html, source.baseUrl)
        val jsonLd = readJsonLd(doc)

        val title = doc
            .selectFirst("h1, h2.page-title, #video-title")
            ?.text()
            ?.trim()
            .orEmpty()
            .ifBlank { jsonLd?.optString("name").orEmpty() }
            .ifBlank { fallbackTitle }

        val performers = LinkedHashSet<String>()
        val tags = LinkedHashSet<String>()

        when (source) {
            Source.XVIDEOS -> {
                doc.select(
                    "a[href*=/pornstar/], a[href*=/pornstars/], a[href*=/model/], " +
                        ".video-models a, .models-list a, .ps-video-list a"
                ).forEach { addText(it, performers) }
                doc.select(".video-tags-list a, .tags-list a, .video-tags a")
                    .forEach { addText(it, tags) }
            }

            Source.XHAMSTER -> {
                val description = doc.selectFirst("meta[name=description]")
                    ?.attr("content")
                    .orEmpty()
                parseMetaList(description, """Protagonistas:\s*(.+?)\.(?:\s|$)""", performers)
                parseMetaList(description, """Categor[ií]a:\s*(.+?)\.(?:\s|$)""", tags)
            }

            Source.OKXXX -> Unit

            Source.MUYZORRAS -> {
                doc.select("a.te.tp[href*=/actrices-porno/]").forEach { addText(it, performers) }
                doc.select("a.tcn[href*=/tags/]").forEach { addText(it, tags) }
            }
        }

        jsonLd?.let {
            addActors(it, performers)
            addKeywords(it, tags)
        }

        return VideoDetails(
            title = title.ifBlank { fallbackTitle },
            performers = performers.toList(),
            tags = tags.toList(),
            streams = streams,
        )
    }

    private fun addText(element: Element, target: MutableSet<String>) {
        val text = element.text().trim()
        if (text.isNotBlank()) target.add(text)
    }

    private fun parseMetaList(
        description: String,
        pattern: String,
        target: MutableSet<String>,
    ) {
        Regex(pattern, RegexOption.IGNORE_CASE).find(description)
            ?.groupValues
            ?.getOrNull(1)
            ?.split(',')
            ?.forEach { value ->
                val text = value.trim()
                if (text.isNotBlank()) target.add(text)
            }
    }

    private fun readJsonLd(doc: Document): JSONObject? {
        return runCatching {
            val candidates = doc.select("script[type=application/ld+json]")
                .mapNotNull { it.data() }
            val raw = candidates.firstOrNull {
                it.contains("VideoObject", ignoreCase = true) || it.contains("\"actor\"")
            } ?: return null
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                val array = JSONArray(trimmed)
                (0 until array.length())
                    .mapNotNull { array.optJSONObject(it) }
                    .firstOrNull { isVideoObject(it) }
                    ?: array.optJSONObject(0)
            } else {
                findVideoObject(JSONObject(trimmed))
            }
        }.getOrNull()
    }

    private fun isVideoObject(value: JSONObject): Boolean =
        value.optString("@type").contains("Video", ignoreCase = true)

    private fun findVideoObject(root: JSONObject): JSONObject? {
        if (isVideoObject(root)) return root
        val graph = root.optJSONArray("@graph") ?: return root
        for (index in 0 until graph.length()) {
            val item = graph.optJSONObject(index) ?: continue
            if (isVideoObject(item)) return item
        }
        return null
    }

    private fun addActors(jsonLd: JSONObject, target: MutableSet<String>) {
        runCatching {
            when (val actor = jsonLd.opt("actor")) {
                is JSONArray -> {
                    for (index in 0 until actor.length()) {
                        val name = actor.optJSONObject(index)?.optString("name")?.trim()
                            .orEmpty()
                            .ifBlank { actor.optString(index).trim() }
                        if (name.isNotBlank()) target.add(name)
                    }
                }
                is JSONObject -> {
                    val name = actor.optString("name").trim()
                    if (name.isNotBlank()) target.add(name)
                }
                is String -> {
                    if (actor.isNotBlank()) target.add(actor.trim())
                }
            }
        }
    }

    private fun addKeywords(jsonLd: JSONObject, target: MutableSet<String>) {
        runCatching {
            when (val keywords = jsonLd.opt("keywords")) {
                is JSONArray -> {
                    for (index in 0 until keywords.length()) {
                        val tag = keywords.optString(index).trim()
                        if (tag.isNotBlank()) target.add(tag)
                    }
                }
                is String -> keywords.split(',').forEach { value ->
                    val tag = value.trim()
                    if (tag.isNotBlank()) target.add(tag)
                }
            }
        }
    }

    private fun parseStreams(source: Source, html: String): List<StreamOption> = when (source) {
        Source.XVIDEOS -> xvideosStreams(html)
        Source.XHAMSTER -> xhamsterStreams(html)
        Source.OKXXX -> okStreams(html)
        Source.MUYZORRAS -> directStreams(html)
    }

    private fun xvideosStreams(html: String): List<StreamOption> {
        val found = LinkedHashMap<String, StreamOption>()

        fun add(raw: String?, label: String, mime: String) {
            val url = normalizeUrl(raw?.replace("\\/", "/").orEmpty())
            if (!url.startsWith("http")) return
            found.putIfAbsent(url, StreamOption(label = label, url = url, mimeType = mime))
        }

        Regex("""setVideoHls\(['"]([^'"]+)['"]\)""").findAll(html).forEach {
            add(it.groupValues[1], "HLS", "application/x-mpegURL")
        }
        Regex("""setVideoUrlHigh\(['"]([^'"]+)['"]\)""").findAll(html).forEach {
            add(it.groupValues[1], "Alta", "video/mp4")
        }
        Regex("""setVideoUrlHighMobile\(['"]([^'"]+)['"]\)""").findAll(html).forEach {
            add(it.groupValues[1], "Alta (móvil)", "video/mp4")
        }
        Regex("""setVideoUrlLow\(['"]([^'"]+)['"]\)""").findAll(html).forEach {
            add(it.groupValues[1], "Baja", "video/mp4")
        }
        Regex(""""contentUrl"\s*:\s*"([^"]+)"""").findAll(html).forEach {
            add(it.groupValues[1], "Preview", "video/mp4")
        }

        val rank = mapOf("HLS" to 0, "Alta" to 1, "Alta (móvil)" to 2, "Baja" to 3, "Preview" to 4)
        return found.values.sortedBy { rank[it.label] ?: 99 }
    }

    private fun xhamsterStreams(html: String): List<StreamOption> {
        val found = LinkedHashMap<String, StreamOption>()

        fun add(raw: String, label: String, mime: String) {
            val url = normalizeUrl(raw)
            if (!url.startsWith("http")) return
            found.putIfAbsent(url, StreamOption(label = label, url = url, mimeType = mime))
        }

        Regex("""https://video[^"'\s<>]+\.m3u8""").findAll(html).forEach {
            add(it.value, "HLS", "application/x-mpegURL")
        }
        Regex("""https://video[0-9]*\.xhcdn\.com[^"'\s<>]+\.mp4""").findAll(html).forEach {
            add(it.value, "Alta", "video/mp4")
        }

        val rank = mapOf("HLS" to 0, "Alta" to 1)
        return found.values.sortedBy { rank[it.label] ?: 99 }
    }

    private fun okStreams(html: String): List<StreamOption> {
        val doc = Jsoup.parse(html)
        val fromSource = doc.select("video source").asSequence()
            .map { normalizeUrl(it.attr("src").trim()) }
            .firstOrNull { it.startsWith("http") }
        val fromRegex = Regex("""https://[^"'\s<>]+/get_file/[^"'\s<>]+\.mp4/?""")
            .find(html)
            ?.value
            ?.let { normalizeUrl(it) }

        val url = fromSource ?: fromRegex ?: return emptyList()
        if (!url.startsWith("http")) return emptyList()

        return listOf(
            StreamOption(
                label = "HLS",
                url = url,
                mimeType = "application/x-mpegURL",
            )
        )
    }

    private fun directStreams(html: String): List<StreamOption> {
        val found = LinkedHashMap<String, StreamOption>()

        fun add(raw: String, label: String, mime: String) {
            val url = normalizeUrl(raw)
            if (!url.startsWith("http")) return
            found.putIfAbsent(url, StreamOption(label = label, url = url, mimeType = mime))
        }

        Regex("""https?://[^"'\s<>\\]+\.m3u8[^"'\s<>\\]*""").findAll(html).forEach {
            add(it.value, "HLS", "application/x-mpegURL")
        }
        Regex("""https?://[^"'\s<>\\]+\.mp4[^"'\s<>\\]*""").findAll(html).forEach {
            add(it.value, "Alta", "video/mp4")
        }
        return found.values.toList()
    }

    private fun muyzorrasStreams(html: String, pageUrl: String): List<StreamOption> {
        val direct = directStreams(html)
        if (direct.isNotEmpty()) return direct

        val embedUrl = muyzorrasEmbedUrl(html) ?: return emptyList()
        val embedHtml = runCatching {
            fetch(embedUrl, Source.MUYZORRAS, referer = pageUrl)
        }.getOrNull() ?: return emptyList()
        return embedStreams(embedHtml)
    }

    private fun muyzorrasEmbedUrl(html: String): String? {
        val doc = Jsoup.parse(html)
        for (frame in doc.select("iframe[data-src], iframe[src]")) {
            val raw = frame.attr("data-src").trim().ifBlank { frame.attr("src").trim() }
            if (raw.isBlank()) continue
            val url = normalizeUrl(raw)
            if (!url.startsWith("http")) continue
            val host = hostOf(url)
            val title = frame.attr("title")
            if (TUBE_EMBED_HOSTS.any { host.contains(it, ignoreCase = true) } ||
                title.contains("Video", ignoreCase = true)
            ) {
                return url
            }
        }
        return null
    }

    private fun hostOf(url: String): String =
        runCatching { java.net.URI(url).host.orEmpty() }.getOrDefault("")

    private fun embedStreams(html: String): List<StreamOption> {
        val found = LinkedHashMap<String, StreamOption>()

        fun add(raw: String, label: String, mime: String) {
            val url = normalizeUrl(raw)
            if (!url.startsWith("http")) return
            found.putIfAbsent(url, StreamOption(label = label, url = url, mimeType = mime))
        }

        val media = Regex(
            "\\{\\\"group\\\":\\d+,\\\"height\\\":(\\d+),\\\"width\\\":\\d+," +
                "\\\"defaultQuality\\\":(?:true|false),\\\"format\\\":\\\"(hls|mp4)\\\"," +
                "\\\"videoUrl\\\":\\\"([^\\\"]+)\\\""
        )
        media.findAll(html).forEach { match ->
            val height = match.groupValues[1]
            val format = match.groupValues[2]
            val raw = match.groupValues[3]
            if (format == "hls") {
                add(raw, "HLS ${height}p", "application/x-mpegURL")
            } else {
                add(raw, "Alta ${height}p", "video/mp4")
            }
        }

        // XVideos declara las pistas en variables del reproductor.
        fun capture(pattern: String, label: String, mime: String) {
            Regex(pattern).find(html)?.let { add(it.groupValues[1], label, mime) }
        }
        capture("""setVideoUrlLow\('([^']+)'\)""", "Baja", "video/mp4")
        capture("""setVideoUrlHigh\('([^']+)'\)""", "Alta", "video/mp4")
        capture("""setVideoHLS\('([^']+)'\)""", "HLS", "application/x-mpegURL")

        if (found.isEmpty()) {
            Regex("""https?://[^"'\s<>\\]+\.m3u8[^"'\s<>\\]*""").findAll(html).forEach {
                add(it.value, "HLS", "application/x-mpegURL")
            }
            Regex("""https?://[^"'\s<>\\]+\.mp4[^"'\s<>\\]*""").findAll(html).forEach {
                add(it.value, "Alta", "video/mp4")
            }
        }

        return found.values.sortedWith(
            compareBy<StreamOption> { if (it.mimeType.contains("mpegURL", true)) 0 else 1 }
                .thenBy { heightInLabel(it.label) ?: Int.MAX_VALUE }
        )
    }

    private fun heightInLabel(label: String): Int? =
        Regex("""(\d{3,4})\s*p""", RegexOption.IGNORE_CASE)
            .find(label)
            ?.groupValues
            ?.get(1)
            ?.toIntOrNull()

    private fun absolute(href: String, source: Source): String = when {
        href.startsWith("http") -> href
        href.startsWith("//") -> "https:$href"
        href.startsWith("/") -> source.baseUrl + href
        else -> "${source.baseUrl}/$href"
    }

    /**
     * Elige la mejor URL de miniatura entre los distintos atributos que usan
     * los sitios (incluidos los de carga diferida y los srcset).
     */
    private fun thumbnailUrl(img: Element?, source: Source): String {
        if (img == null) return ""
        val candidates = listOf(
            img.attr("data-src"),
            img.attr("data-original"),
            img.attr("data-lazy-src"),
            img.attr("data-url"),
            img.attr("data-thumb"),
            img.attr("srcset").substringBefore(',').trim().substringBefore(' '),
            img.attr("data-srcset").substringBefore(',').trim().substringBefore(' '),
            img.attr("src"),
        )
        for (raw in candidates) {
            val url = resolveThumbnail(raw, source)
            if (url.isNotEmpty()) return url
        }
        return ""
    }

    private fun resolveThumbnail(raw: String, source: Source): String {
        var value = raw.trim()
        if (value.isEmpty()) return ""
        value = value
            .replace("\\/", "/")
            .replace("\\u0026", "&")
            .replace("&amp;", "&")
        if (value.startsWith("data:", ignoreCase = true)) return ""
        if (value.startsWith("//")) value = "https:$value"
        if (value.startsWith("http://", ignoreCase = true)) {
            value = "https://" + value.substring("http://".length)
        }
        if (!value.startsWith("https://", ignoreCase = true)) {
            value = if (value.startsWith("/")) {
                source.baseUrl + value
            } else {
                source.baseUrl + "/" + value
            }
        }
        return value
    }

    private fun normalizeUrl(raw: String): String {
        val cleaned = raw
            .replace("\\/", "/")
            .replace("\\u0026", "&")
            .replace("&amp;", "&")
            .trim()
        return when {
            cleaned.isBlank() -> ""
            cleaned.startsWith("//") -> "https:$cleaned"
            else -> cleaned
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

        private const val MAX_FETCH_ATTEMPTS = 2

        private val DURATION_REGEX = Regex("""^\d{1,3}:\d{2}$""")
        private val HD_REGEX = Regex("""^(HD|UHD|4K|SD)$""", RegexOption.IGNORE_CASE)
        private val TUBE_EMBED_HOSTS = listOf(
            "pornhub",
            "xhcdn",
            "xhamster",
            "xvideos",
            "ok.xxx",
            "okxxx",
            "muyzorras",
        )

        // MuyZorras es un agregador: algunos listados apuntan a sitios afiliados
        // cuyo reproductor no expone un stream estático. Solo se mantienen los
        // proveedores cuyo embed sí se puede resolver.
        private val MUYZORRAS_PROVIDERS = listOf("pornhub", "xvideos")
    }
}
