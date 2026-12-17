package com.vision.tv.data

import com.vision.tv.data.dao.ChannelDao
import com.vision.tv.data.dao.ContinueWatchingDao
import com.vision.tv.data.dao.FavoriteDao
import com.vision.tv.data.dao.PlaylistDao
import com.vision.tv.data.dao.WatchHistoryDao
import com.vision.tv.data.model.Channel
import kotlinx.coroutines.flow.Flow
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
        val content = apiService.getPlaylist(url).string()
        val channels = M3UParser.parse(content)
        channelDao.insertAll(channels)
        channels.size
    }

    suspend fun toggleFavorite(channelId: String) {
        if (favoriteDao.isFavorite(channelId)) {
            favoriteDao.remove(channelId)
        } else {
            favoriteDao.add(channelId)
        }
    }

    fun getFavoriteIds(): Flow<List<String>> = favoriteDao.getChannelIds()

    fun getContinueWatching(limit: Int = 20) = continueWatchingDao.getRecent(limit)

    fun getWatchHistory() = watchHistoryDao.getAll()

    suspend fun markFinished(channelId: String) = watchHistoryDao.markFinished(channelId)
}
