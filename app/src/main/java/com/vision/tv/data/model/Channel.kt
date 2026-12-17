package com.vision.tv.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels",
    indices = [Index("groupName"), Index("playlistId"), Index("name")]
)
data class Channel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val groupName: String,
    val logo: String?,
    val tvgId: String?,
    val playlistId: String,
    val urlParams: Map<String, String> = emptyMap()
)
