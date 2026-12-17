package com.vision.tv.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels",
    indices = [Index(value = ["tvgId"], unique = true)]
)
data class Channel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tvgId: String,
    val name: String,
    val url: String,
    val logo: String?,
    val language: String?,
    val playlistId: Long?,
    val urlParams: String?
)