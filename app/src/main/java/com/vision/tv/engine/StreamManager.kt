package com.vision.tv.engine

import androidx.media3.exoplayer.ExoPlayer
import android.content.Context

class StreamManager(private val context: Context) {
    private var player: ExoPlayer? = null

    fun initializePlayer() {
        player = ExoPlayer.Builder(context).build()
    }

    fun release() {
        player?.release()
        player = null
    }
}
