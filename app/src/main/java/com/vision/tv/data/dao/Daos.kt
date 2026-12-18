package com.vision.tv.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vision.tv.data.model.Channel
import com.vision.tv.data.model.ContinueWatching
import com.vision.tv.data.model.Favorite
import com.vision.tv.data.model.Playlist
import com.vision.tv.data.model.WatchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels")
    fun getAll(): Flow<List<Channel>>

    @Query("SELECT * FROM channels WHERE name LIKE '%' || :query || '%' OR `group` LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<Channel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<Channel>)

    @Query("DELETE FROM channels")
    suspend fun deleteAll()
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists")
    fun getAll(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: Playlist)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun getAll(): Flow<List<Favorite>>

    @Query("SELECT channelId FROM favorites")
    fun getChannelIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE channelId = :channelId)")
    suspend fun isFavorite(channelId: String): Boolean

    @Query("INSERT OR REPLACE INTO favorites(channelId) VALUES(:channelId)")
    suspend fun add(channelId: String)

    @Query("DELETE FROM favorites WHERE channelId = :channelId")
    suspend fun remove(channelId: String)
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history")
    fun getAll(): Flow<List<WatchHistory>>

    @Query("UPDATE watch_history SET timestamp = :timestamp WHERE channelId = :channelId")
    suspend fun markFinished(channelId: String, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface ContinueWatchingDao {
    @Query("SELECT * FROM continue_watching LIMIT :limit")
    suspend fun getRecent(limit: Int): List<ContinueWatching>
}
