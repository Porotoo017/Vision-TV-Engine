package com.vision.tv.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val logoUrl: String? = null,
    val group: String? = null
)
