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
        private const val KEY_PRELOADED = "preloaded_defaults_v2_magis"

        val DEFAULT_PLAYLISTS = listOf(
            "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/plutotv_ar.m3u" to "Pluto TV Argentina",
            "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/plutotv_mx.m3u" to "Pluto TV Latinoamérica",
            "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/plutotv_es.m3u" to "Pluto TV España"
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

    suspend fun preloadAll(clearOld: Boolean = true): Int = withContext(Dispatchers.IO) {
        var total = 0

        if (clearOld) {
            runCatching { repository.clearChannels() }
        }

        // 1. Inyección inmediata de canales principales verificados de Argentina + Cine 24hs
        val arMain = CuratedCatalog.argentinaMainChannels()
        runCatching {
            repository.insertCuratedChannels(arMain)
            total += arMain.size
        }.onFailure { err ->
            Timber.w(err, "Error al insertar canales principales de Argentina")
        }

        // 2. Pluto TV AR / Latam / ES (Películas, Series, Deportes, Comedia, Anime, Kids)
        DEFAULT_PLAYLISTS.forEach { (url, name) ->
            val result = repository.addPlaylist(url, name, filterProvincial = true)
            result.onSuccess { count ->
                total += count
            }.onFailure { err ->
                Timber.w(err, "No se pudo precargar %s", name)
            }
        }

        // 3. Películas y Series completas en Español vía YouTube RSS oficial (siempre al día)
        CuratedCatalog.YOUTUBE_VOD_FEEDS.forEach { (feedUrl, name) ->
            val result = repository.addYouTubeRssFeed(feedUrl, name)
            result.onSuccess { count ->
                total += count
            }.onFailure { err ->
                Timber.w(err, "No se pudo cargar YouTube VOD %s", name)
            }
        }

        total
    }
}
