package com.vision.tv.data.dao

import androidx.room.*
import com.vision.tv.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels")
    fun getAllChannels(): Flow<List<Channel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<Channel>)
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists")
    fun getAllPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: Playlist)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: Favorite)
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history")
    fun getHistory(): Flow<List<WatchHistory>>
}

@Dao
interface ContinueWatchingDao {
    @Query("SELECT * FROM continue_watching")
    fun getList(): Flow<List<ContinueWatching>>
}