package com.vision.tv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.pow

sealed class PlayerState {
    data object Idle : PlayerState()
    data object Buffering : PlayerState()
    data object Ready : PlayerState()
    data object Ended : PlayerState()
    data class Retrying(val attempt: Int, val max: Int) : PlayerState()
    data class Error(val code: String) : PlayerState()
}

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var exoPlayer: ExoPlayer? = null
    private var retryJob: Job? = null
    private var currentUrl: String? = null
    private var retryCount = 0
    private val maxRetries = 3

    private val _state = MutableStateFlow<PlayerState>(PlayerState.Idle)
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private fun buildPlayer(): ExoPlayer {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(
                "Mozilla/5.0 (Android 14; Mobile) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
            )
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(10_000)
            .setReadTimeoutMs(10_000)

        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        Timber.e(error, "Error: ${error.errorCodeName}")
                        handleError(error)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        _state.value = when (playbackState) {
                            Player.STATE_IDLE -> PlayerState.Idle
                            Player.STATE_BUFFERING -> PlayerState.Buffering
                            Player.STATE_READY -> {
                                if (retryCount > 0) retryCount = 0
                                PlayerState.Ready
                            }
                            Player.STATE_ENDED -> PlayerState.Ended
                            else -> PlayerState.Idle
                        }
                    }
                })
            }
    }

    fun getPlayer(): ExoPlayer {
        if (exoPlayer == null) exoPlayer = buildPlayer()
        return exoPlayer!!
    }

    fun play(url: String) {
        if (url.isBlank()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            _state.value = PlayerState.Error("URL inválida")
            return
        }
        currentUrl = url
        retryCount = 0
        retryJob?.cancel()
        _state.value = PlayerState.Buffering

        val player = getPlayer()
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    fun stop() {
        retryJob?.cancel()
        retryCount = 0
        exoPlayer?.stop()
        _state.value = PlayerState.Idle
    }

    fun release() {
        retryJob?.cancel()
        scope.coroutineContext[Job]?.cancel()
        exoPlayer?.release()
        exoPlayer = null
        _state.value = PlayerState.Idle
    }

    @OptIn(UnstableApi::class)
    private fun handleError(error: PlaybackException) {
        val url = currentUrl ?: return
        if (retryCount >= maxRetries) {
            _state.value = PlayerState.Error(error.errorCodeName)
            return
        }

        retryCount++
        val backoffMs = min(30_000L, 1_000L * 2.0.pow(retryCount - 1).toLong())
        _state.value = PlayerState.Retrying(retryCount, maxRetries)

        retryJob?.cancel()
        retryJob = scope.launch {
            delay(backoffMs)
            if (currentUrl == url) {
                val player = getPlayer()
                player.stop()
                player.clearMediaItems()
                player.setMediaItem(MediaItem.fromUri(url))
                player.prepare()
                player.playWhenReady = true
            }
        }
    }
}
