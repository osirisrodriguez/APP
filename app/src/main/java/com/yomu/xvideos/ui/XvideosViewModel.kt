package com.yomu.xvideos.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yomu.xvideos.data.AuthResult
import com.yomu.xvideos.data.ConnectionType
import com.yomu.xvideos.data.LocalStore
import com.yomu.xvideos.data.Network
import com.yomu.xvideos.data.Source
import com.yomu.xvideos.data.StreamOption
import com.yomu.xvideos.data.Video
import com.yomu.xvideos.data.VideoApi
import com.yomu.xvideos.data.VideoDetails
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class XvideosViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val api = VideoApi()
    private val store = LocalStore(application)

    private var searchJob: Job? = null
    private var loadMoreJob: Job? = null
    private var playJob: Job? = null

    var query by mutableStateOf("")
        private set

    /** Fuente activa. `null` significa todas las fuentes combinadas. */
    var selectedSource by mutableStateOf<Source?>(null)
        private set

    var currentUser by mutableStateOf(store.currentUser())
        private set

    var isLoggedIn by mutableStateOf(store.currentUser() != null)
        private set

    var authLoading by mutableStateOf(false)
        private set

    var authError by mutableStateOf<String?>(null)
        private set

    /** Si está activo, no se reproduce video usando datos móviles. */
    var wifiOnly by mutableStateOf(store.wifiOnly())
        private set

    var results by mutableStateOf<List<Video>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    var loadingMore by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var hasMore by mutableStateOf(true)
        private set

    private var page = 0
    private var feedRotation = 0

    var favorites by mutableStateOf(store.favorites())
        private set

    var history by mutableStateOf(store.history())
        private set

    var playing by mutableStateOf<Video?>(null)
        private set

    var videoDetails by mutableStateOf<VideoDetails?>(null)
        private set

    var streams by mutableStateOf<List<StreamOption>>(emptyList())
        private set

    var playerLoading by mutableStateOf(false)
        private set

    var playerError by mutableStateOf<String?>(null)
        private set

    /** Se incrementa al pedir volver al inicio de una lista. */
    var scrollTopSignal by mutableStateOf(0)
        private set

    /** Oculta la lista de favoritos por privacidad. */
    var favoritesHidden by mutableStateOf(false)
        private set

    fun toggleFavoritesHidden() {
        favoritesHidden = !favoritesHidden
    }

    fun onQueryChange(value: String) {
        query = value
    }

    /** Vuelve al feed principal: sin texto y con todas las fuentes. */
    fun resetFeed() {
        query = ""
        selectedSource = null
        search()
    }

    fun requestScrollTop() {
        scrollTopSignal += 1
    }

    fun updateWifiOnly(enabled: Boolean) {
        wifiOnly = enabled
        store.saveWifiOnly(enabled)
    }

    fun clearAuthError() {
        authError = null
    }

    fun login(name: String, password: String) {
        if (authLoading) return
        authError = null
        authLoading = true
        viewModelScope.launch {
            try {
                when (val result = store.login(name, password)) {
                    is AuthResult.Success -> onAuthenticated()
                    is AuthResult.Invalid -> authError = result.message
                    AuthResult.UserNotFound -> authError = "No existe una cuenta con ese nombre."
                    AuthResult.WrongPassword -> authError = "Contraseña incorrecta."
                    AuthResult.UserExists -> Unit
                }
            } catch (_: Throwable) {
                authError = "No se pudo iniciar sesión. Inténtalo de nuevo."
            } finally {
                authLoading = false
            }
        }
    }

    fun register(name: String, password: String) {
        if (authLoading) return
        authError = null
        authLoading = true
        viewModelScope.launch {
            try {
                when (val result = store.register(name, password)) {
                    is AuthResult.Success -> onAuthenticated()
                    is AuthResult.Invalid -> authError = result.message
                    AuthResult.UserExists -> authError = "Ese usuario ya existe en este dispositivo."
                    AuthResult.UserNotFound, AuthResult.WrongPassword -> Unit
                }
            } catch (_: Throwable) {
                authError = "No se pudo crear la cuenta. Inténtalo de nuevo."
            } finally {
                authLoading = false
            }
        }
    }

    fun logout() {
        searchJob?.cancel()
        loadMoreJob?.cancel()
        playJob?.cancel()
        store.logout()
        currentUser = null
        isLoggedIn = false
        query = ""
        selectedSource = null
        results = emptyList()
        error = null
        playing = null
        videoDetails = null
        streams = emptyList()
        playerError = null
        favorites = emptyList()
        history = emptyList()
        favoritesHidden = false
    }

    private fun onAuthenticated() {
        currentUser = store.currentUser()
        isLoggedIn = true
        favorites = store.favorites()
        history = store.history()
        favoritesHidden = false
        authError = null
    }

    /** Aplica una categoría/subcategoría y lanza la búsqueda. */
    fun selectQuery(value: String) {
        query = value
        search()
    }

    /** Cambia la fuente activa (o `null` para combinar todas) y recarga. */
    fun selectSource(source: Source?) {
        if (selectedSource == source) return
        selectedSource = source
        search()
    }

    fun search() {
        val requested = query
        searchJob?.cancel()
        loadMoreJob?.cancel()
        isLoading = true
        isRefreshing = false
        loadingMore = false
        error = null
        hasMore = true
        page = 0
        feedRotation = 0
        results = emptyList()

        offlineMessage()?.let { message ->
            isLoading = false
            error = message
            hasMore = false
            return
        }

        searchJob = viewModelScope.launch {
            try {
                val result = fetchPage(requested, 0)
                if (query == requested) {
                    results = result.videos
                    error = result.error
                    hasMore = result.videos.isNotEmpty()
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                if (query == requested) {
                    error = friendlyError(throwable)
                    hasMore = false
                }
            } finally {
                if (query == requested) isLoading = false
            }
        }
    }

    /** Recarga los resultados actuales sin vaciar la lista (pull-to-refresh). */
    fun refresh() {
        if (isLoading || isRefreshing) return
        val requested = query
        searchJob?.cancel()
        loadMoreJob?.cancel()
        isLoading = false
        isRefreshing = true
        loadingMore = false
        error = null
        hasMore = true

        // En la portada cada refresco avanza de página y rota el orden de las
        // fuentes, para que el feed no muestre siempre los mismos videos.
        val rotate = requested.isBlank() && results.isNotEmpty()
        val startPage = if (rotate) {
            feedRotation = (feedRotation + 1) % REFRESH_PAGES
            feedRotation
        } else {
            0
        }
        page = startPage

        offlineMessage()?.let { message ->
            isRefreshing = false
            if (results.isEmpty()) error = message
            return
        }

        searchJob = viewModelScope.launch {
            try {
                val result = fetchPage(requested, startPage, rotateSources = rotate)
                if (query == requested) {
                    if (result.videos.isNotEmpty()) {
                        results = result.videos
                        error = result.error
                        hasMore = true
                    } else {
                        // Conserva lo que ya se veía si el refresco no trae nada.
                        if (results.isEmpty()) error = result.error
                        hasMore = results.isNotEmpty()
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                if (query == requested && results.isEmpty()) {
                    error = friendlyError(throwable)
                }
            } finally {
                if (query == requested) isRefreshing = false
            }
        }
    }

    fun loadMore() {
        if (isLoading || isRefreshing || loadingMore || !hasMore) return
        if (!Network.isOnline(app)) return
        val requested = query
        val nextPage = page + 1
        loadingMore = true

        loadMoreJob = viewModelScope.launch {
            try {
                val result = fetchPage(requested, nextPage)
                if (query == requested) {
                    val items = result.videos
                    if (items.isEmpty()) {
                        hasMore = false
                    } else {
                        page = nextPage
                        results = results + items.filter { new ->
                            results.none { it.url == new.url }
                        }
                        hasMore = items.isNotEmpty()
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Throwable) {
                if (query == requested) hasMore = false
            } finally {
                if (query == requested) loadingMore = false
            }
        }
    }

    private suspend fun fetchPage(
        requested: String,
        page: Int,
        rotateSources: Boolean = false,
    ): PageResult = coroutineScope {
        val sources = selectedSource?.let { listOf(it) } ?: run {
            val all = Source.all
            if (rotateSources) {
                val shift = feedRotation % all.size
                all.drop(shift) + all.take(shift)
            } else {
                all
            }
        }
        val responses = sources.map { source ->
            async {
                try {
                    source to api.search(source, requested, page)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Throwable) {
                    source to null
                }
            }
        }.awaitAll()

        val successes = responses.mapNotNull { it.second }
        val videos = interleave(successes)
        val error = if (successes.isEmpty()) {
            "No se pudo conectar con las fuentes. Comprueba tu conexión."
        } else {
            null
        }
        PageResult(videos, error)
    }

    private fun interleave(lists: List<List<Video>>): List<Video> {
        if (lists.isEmpty()) return emptyList()
        val longest = lists.maxOf { it.size }
        val merged = ArrayList<Video>()
        val seen = HashSet<String>()
        for (index in 0 until longest) {
            for (list in lists) {
                val video = list.getOrNull(index) ?: continue
                if (seen.add(video.url)) merged.add(video)
            }
        }
        return merged
    }

    fun isFavorite(url: String): Boolean = favorites.any { it.url == url }

    fun toggleFavorite(video: Video) {
        favorites = if (isFavorite(video.url)) {
            favorites.filterNot { it.url == video.url }
        } else {
            listOf(video) + favorites
        }
        store.saveFavorites(favorites)
    }

    fun removeFavorite(video: Video) {
        favorites = favorites.filterNot { it.url == video.url }
        store.saveFavorites(favorites)
    }

    fun play(video: Video) {
        playJob?.cancel()
        playing = video
        streams = emptyList()
        videoDetails = null
        playerError = null
        playerLoading = false

        playbackBlockedMessage()?.let { message ->
            playerError = message
            return
        }

        recordHistory(video)
        playerLoading = true

        playJob = viewModelScope.launch {
            try {
                val details = api.details(video.source, video.url, video.title)
                if (playing?.url == video.url) {
                    videoDetails = details
                    streams = details.streams
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                if (playing?.url == video.url) {
                    playerError = friendlyError(throwable)
                }
            } finally {
                if (playing?.url == video.url) playerLoading = false
            }
        }
    }

    /** Limpia el estado del reproductor al salir de la pantalla de vídeo. */
    fun closePlayer() {
        playJob?.cancel()
        playing = null
        videoDetails = null
        streams = emptyList()
        playerError = null
        playerLoading = false
    }

    fun clearHistory() {
        history = emptyList()
        store.saveHistory(history)
    }

    private fun recordHistory(video: Video) {
        val updated = (listOf(video) + history.filterNot { it.url == video.url })
            .take(MAX_HISTORY)
        history = updated
        store.saveHistory(updated)
    }

    private fun offlineMessage(): String? =
        if (!Network.isOnline(app)) {
            "Sin conexión a internet. Conéctate a Wi-Fi o activa los datos móviles."
        } else {
            null
        }

    private fun playbackBlockedMessage(): String? {
        val type = Network.type(app)
        return when {
            type == ConnectionType.NONE ->
                "Sin conexión a internet. Conéctate a Wi-Fi o activa los datos móviles."

            wifiOnly && type == ConnectionType.CELLULAR ->
                "Estás usando datos móviles y «Solo Wi-Fi» está activo. " +
                    "Conéctate a Wi-Fi o desactívalo en el menú."

            else -> null
        }
    }

    private fun friendlyError(throwable: Throwable): String = when (throwable) {
        is UnknownHostException ->
            "No se pudo conectar. Revisa tu conexión o el bloqueo de DNS/operador."

        is SocketTimeoutException ->
            "La conexión tardó demasiado. Revisa tu red e inténtalo de nuevo."

        is SSLException -> "No se pudo establecer una conexión segura (SSL)."
        is IOException -> "Error de red. Comprueba tu conexión a internet."
        else -> throwable.message ?: "No se pudo completar la operación."
    }

    private data class PageResult(
        val videos: List<Video>,
        val error: String?,
    )

    companion object {
        private const val MAX_HISTORY = 100
        private const val REFRESH_PAGES = 4
    }
}
