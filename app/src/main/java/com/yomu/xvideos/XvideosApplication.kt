package com.yomu.xvideos

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.util.concurrent.TimeUnit

class XvideosApplication : Application(), ImageLoaderFactory {

    private val imageClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(ThumbnailInterceptor())
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(imageClient)
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
}

/**
 * Añade cabeceras de navegador y Referer a las miniaturas para evitar el
 * bloqueo por hotlink de los CDN. Reintenta una vez si el CDN responde 403/429.
 */
private class ThumbnailInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = original.newBuilder()
            .header("User-Agent", USER_AGENT)
            .header("Accept", "image/webp,image/png,image/jpeg,image/*;q=0.8")
            .apply { refererFor(original.url.host)?.let { header("Referer", it) } }
            .build()

        var response = chain.proceed(request)
        when (response.code) {
            403 -> {
                response.close()
                val retry = request.newBuilder().removeHeader("Referer").build()
                response = chain.proceed(retry)
            }

            429 -> {
                response.close()
                response = chain.proceed(request)
            }
        }
        return response
    }

    private fun refererFor(host: String): String? = when {
        host.contains("xhcdn", true) || host.contains("xhamster", true) ->
            "https://es.xhamster.com/"

        host.contains("xvideos", true) ->
            "https://www.xvideos.es/"

        host.contains("ok.xxx", true) ||
            host.contains("okxxx", true) ||
            host.contains("okcdn", true) ->
            "https://es.ok.xxx/"

        host.contains("muyzorras", true) ->
            "https://www.muyzorras.com/"

        else -> null
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    }
}
