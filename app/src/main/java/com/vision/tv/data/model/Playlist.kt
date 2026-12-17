package com.vision.tv.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val lastRefreshed: Long = 0,
    val enabled: Boolean = true
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val channelId: String
)

@Entity(tableName = "watch_history")
data class WatchHistory(
    @PrimaryKey val channelId: String,
    val lastPositionMs: Long = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "continue_watching")
data class ContinueWatching(
    @PrimaryKey val channelId: String,
    val lastPositionMs: Long = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
