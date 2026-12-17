package com.vision.tv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(UnstableApi::class)
@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exoPlayer: ExoPlayer
) {
    sealed class PlayerState {
        object Idle : PlayerState()
        object Buffering : PlayerState()
        object Ready : PlayerState()
        data class Error(val message: String) : PlayerState()
    }

    private val _state = MutableStateFlow<PlayerState>(PlayerState.Idle)
    val state: StateFlow<PlayerState> = _state

    private var retryCount = 0
    private val maxRetries = 3
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        _state.value = PlayerState.Ready
                        retryCount = 0
                    }
                    Player.STATE_BUFFERING -> _state.value = PlayerState.Buffering
                    Player.STATE_IDLE -> _state.value = PlayerState.Idle
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Timber.e(error, "Player error")
                handleError()
            }
        })
    }

    private fun handleError() {
        if (retryCount < maxRetries) {
            retryCount++
            scope.launch {
                delay(2000L * retryCount)
                exoPlayer.prepare()
            }
        } else {
            _state.value = PlayerState.Error("Error de reproducción")
        }
    }

    fun play(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun stop() {
        exoPlayer.stop()
    }

    fun release() {
        exoPlayer.release()
        scope.cancel()
    }
}
