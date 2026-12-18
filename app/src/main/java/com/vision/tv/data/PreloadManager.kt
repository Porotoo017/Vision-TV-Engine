package com.vision.tv.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreloadManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ChannelRepository
) {
    companion object {
        private const val PREFS_NAME = "vision_tv_prefs"
        private const val KEY_PRELOADED = "preloaded_defaults_v1"

        val DEFAULT_PLAYLISTS = listOf(
            "https://iptv-org.github.io/iptv/countries/ar.m3u" to "Argentina (IPTV-org)",
            "https://iptv-org.github.io/iptv/categories/movies.m3u" to "Películas (IPTV-org)",
            "https://iptv-org.github.io/iptv/categories/series.m3u" to "Series (IPTV-org)",
            "https://iptv-org.github.io/iptv/categories/sports.m3u" to "Deportes (IPTV-org)",
            "https://iptv-org.github.io/iptv/categories/news.m3u" to "Noticias (IPTV-org)",
            "https://iptv-org.github.io/iptv/categories/kids.m3u" to "Infantil (IPTV-org)"
        )
    }

    fun wasPreloaded(): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PRELOADED, false)
    }

    fun markPreloaded() {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PRELOADED, true)
            .apply()
    }

    suspend fun preloadAll(): Int = withContext(Dispatchers.IO) {
        var total = 0
        DEFAULT_PLAYLISTS.forEach { (url, name) ->
            val result = repository.addPlaylist(url, name)
            result.onSuccess { count ->
                total += count
            }.onFailure { err ->
                Timber.w(err, "No se pudo precargar %s", name)
            }
        }
        total
    }
}
