package com.vision.tv.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val updatedAt: Long
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val channelId: Long
)

@Entity(tableName = "watch_history")
data class WatchHistory(
    @PrimaryKey val channelId: Long,
    val timestamp: Long
)

@Entity(tableName = "continue_watching")
data class ContinueWatching(
    @PrimaryKey val channelId: Long,
    val progress: Long,
    val duration: Long
)