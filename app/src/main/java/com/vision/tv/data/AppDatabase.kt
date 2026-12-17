package com.vision.tv.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vision.tv.data.dao.ChannelDao
import com.vision.tv.data.dao.ContinueWatchingDao
import com.vision.tv.data.dao.FavoriteDao
import com.vision.tv.data.dao.PlaylistDao
import com.vision.tv.data.dao.WatchHistoryDao
import com.vision.tv.data.model.Channel
import com.vision.tv.data.model.ContinueWatching
import com.vision.tv.data.model.Favorite
import com.vision.tv.data.model.Playlist
import com.vision.tv.data.model.WatchHistory

@Database(
    entities = [
        Channel::class,
        Playlist::class,
        Favorite::class,
        WatchHistory::class,
        ContinueWatching::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun continueWatchingDao(): ContinueWatchingDao
}
