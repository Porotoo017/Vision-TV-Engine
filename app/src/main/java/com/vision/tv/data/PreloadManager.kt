package com.vision.tv.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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
        private const val KEY_PRELOADED = "preloaded_defaults_v4_velo_cinema"

        val DEFAULT_PLAYLISTS = listOf(
            "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/samsungtvplus_es.m3u" to "Samsung TV Plus Español",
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

        // 1. Catálogo curado instantáneo (Argentina, Deportes, Noticias, Docs, Cine, Series, Kids, Animé)
        val curated = CuratedCatalog.argentinaMainChannels()
        runCatching {
            repository.insertCuratedChannels(curated)
            total += curated.size
        }.onFailure { err ->
            Timber.w(err, "Error al insertar catálogo curado")
        }

        // 2 & 3. Descarga paralela de listas FAST (Samsung TV Plus + Pluto TV) y feeds HD de YouTube
        val fetchedTotal = coroutineScope {
            val playlistDeferreds = DEFAULT_PLAYLISTS.map { (url, name) ->
                async {
                    repository.addPlaylist(url, name, filterProvincial = true)
                        .onFailure { err -> Timber.w(err, "No se pudo precargar %s", name) }
                        .getOrDefault(0)
                }
            }
            val rssDeferreds = CuratedCatalog.YOUTUBE_VOD_FEEDS.map { feed ->
                async {
                    repository.addYouTubeRssFeed(
                        feedUrl = feed.url,
                        sourceName = feed.name,
                        groupOverride = feed.groupOverride
                    )
                        .onFailure { err -> Timber.w(err, "No se pudo cargar YouTube VOD %s", feed.name) }
                        .getOrDefault(0)
                }
            }
            (playlistDeferreds + rssDeferreds).awaitAll().sum()
        }

        total + fetchedTotal
    }
}
