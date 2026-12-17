package com.vision.tv.data

import com.vision.tv.data.dao.ChannelDao
import com.vision.tv.data.dao.ContinueWatchingDao
import com.vision.tv.data.dao.FavoriteDao
import com.vision.tv.data.dao.PlaylistDao
import com.vision.tv.data.dao.WatchHistoryDao
import com.vision.tv.data.model.Channel
import com.vision.tv.data.model.ContinueWatching
import com.vision.tv.data.model.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChannelRepository @Inject constructor(
    private val channelDao: ChannelDao,
    private val playlistDao: PlaylistDao,
    private val favoriteDao: FavoriteDao,
    private val watchHistoryDao: WatchHistoryDao,
    private val continueWatchingDao: ContinueWatchingDao,
    private val apiService: ApiService
) {
    fun getChannels(): Flow<List<Channel>> = channelDao.getAll()

    fun searchChannels(query: String): Flow<List<Channel>> = channelDao.search(query)

    suspend fun addPlaylist(url: String, name: String): Result<Int> = runCatching {
        withContext(Dispatchers.IO) {
            val content = apiService.getPlaylist(url).use { it.string() }
            val channels = M3UParser.parse(content)
            require(channels.isNotEmpty()) {
                "No se encontraron canales válidos en la lista M3U."
            }
            channelDao.insertAll(channels)
            playlistDao.insert(
                Playlist(
                    name = name,
                    url = url,
                    lastRefreshed = System.currentTimeMillis(),
                    enabled = true
                )
            )
            channels.size
        }
    }

    suspend fun toggleFavorite(channelId: String) {
        if (favoriteDao.isFavorite(channelId)) {
            favoriteDao.remove(channelId)
        } else {
            favoriteDao.add(channelId)
        }
    }

    fun getFavoriteIds(): Flow<List<String>> = favoriteDao.getChannelIds()

    suspend fun getContinueWatching(limit: Int = 20): List<ContinueWatching> = continueWatchingDao.getRecent(limit)

    fun getWatchHistory() = watchHistoryDao.getAll()

    suspend fun markFinished(channelId: String) = watchHistoryDao.markFinished(channelId)
}
