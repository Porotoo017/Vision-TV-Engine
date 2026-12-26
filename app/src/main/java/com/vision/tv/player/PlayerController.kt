package com.vision.tv.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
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
import okhttp3.OkHttpClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.pow

sealed class PlayerState {
    data object Idle : PlayerState()
    data class Buffering(val isInitialLoad: Boolean) : PlayerState()
    data class Ready(val qualityLabel: String = "") : PlayerState()
    data object Ended : PlayerState()
    data class Retrying(val attempt: Int, val max: Int) : PlayerState()
    data class Error(val code: String) : PlayerState()
}

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var exoPlayer: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null
    private var retryJob: Job? = null
    private var currentUrl: String? = null
    private var hasRenderedFirstFrame = false
    private var currentQualityLabel = ""
    private var retryCount = 0
    private val maxRetries = 2

    private val _state = MutableStateFlow<PlayerState>(PlayerState.Idle)
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    @OptIn(UnstableApi::class)
    private fun createDataSourceFactory(): OkHttpDataSource.Factory {
        return OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            )
    }

    @OptIn(UnstableApi::class)
    private fun buildMediaSource(url: String) =
        if (url.contains(".m3u8", ignoreCase = true) || url.contains("/play/", ignoreCase = true)) {
            HlsMediaSource.Factory(createDataSourceFactory())
                .setAllowChunklessPreparation(true)
                .createMediaSource(MediaItem.fromUri(Uri.parse(url)))
        } else {
            DefaultMediaSourceFactory(createDataSourceFactory())
                .createMediaSource(MediaItem.fromUri(Uri.parse(url)))
        }

    @OptIn(UnstableApi::class)
    private fun buildPlayer(): ExoPlayer {
        val dataSourceFactory = createDataSourceFactory()
        val selector = DefaultTrackSelector(context)
        trackSelector = selector
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                8_000,  // minBufferMs
                20_000, // maxBufferMs
                250,    // bufferForPlaybackMs -> arranque rapido (~0.25s)
                800     // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(2_000, false)
            .build()

        return ExoPlayer.Builder(context)
            .setTrackSelector(selector)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        hasRenderedFirstFrame = true
                        _state.value = PlayerState.Ready(currentQualityLabel)
                    }

                    override fun onVideoSizeChanged(videoSize: VideoSize) {
                        val h = videoSize.height
                        currentQualityLabel = when {
                            h >= 1000 -> "1080p FHD"
                            h >= 700 -> "720p HD"
                            h >= 460 -> "480p SD"
                            h > 0 -> "${h}p"
                            else -> ""
                        }
                        if (_state.value is PlayerState.Ready) {
                            _state.value = PlayerState.Ready(currentQualityLabel)
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        Timber.e(error, "Error: ${error.errorCodeName}")
                        handleError(error)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (currentUrl == null && playbackState == Player.STATE_IDLE) {
                            _state.value = PlayerState.Idle
                            return
                        }
                        _state.value = when (playbackState) {
                            Player.STATE_IDLE -> PlayerState.Idle
                            Player.STATE_BUFFERING -> PlayerState.Buffering(isInitialLoad = !hasRenderedFirstFrame)
                            Player.STATE_READY -> {
                                if (retryCount > 0) retryCount = 0
                                PlayerState.Ready(currentQualityLabel)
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

    @OptIn(UnstableApi::class)
    fun setQuality(height: Int) {
        val selector = trackSelector ?: return
        if (height <= 0) {
            selector.setParameters(selector.buildUponParameters().clearVideoSizeConstraints())
        } else {
            selector.setParameters(selector.buildUponParameters().setMaxVideoSize(1920, height))
        }
    }

    @OptIn(UnstableApi::class)
    fun play(url: String, startPositionMs: Long = 0L) {
        if (url.isBlank()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            _state.value = PlayerState.Error("URL invalida")
            return
        }
        retryJob?.cancel()
        retryCount = 0
        currentUrl = url
        hasRenderedFirstFrame = false
        currentQualityLabel = ""
        _state.value = PlayerState.Buffering(isInitialLoad = true)

        val player = getPlayer()
        player.stop()
        player.clearMediaItems()
        player.setMediaSource(buildMediaSource(url))
        if (startPositionMs > 0L) {
            player.seekTo(startPositionMs)
        }
        player.prepare()
        player.playWhenReady = true
    }

    fun stop() {
        retryJob?.cancel()
        retryCount = 0
        currentUrl = null
        hasRenderedFirstFrame = false
        currentQualityLabel = ""
        exoPlayer?.apply {
            playWhenReady = false
            stop()
            clearMediaItems()
        }
        _state.value = PlayerState.Idle
    }

    fun release() {
        retryJob?.cancel()
        currentUrl = null
        scope.coroutineContext[Job]?.cancel()
        exoPlayer?.release()
        exoPlayer = null
        trackSelector = null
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
        val backoffMs = min(2_000L, 400L * 2.0.pow(retryCount - 1).toLong())
        _state.value = PlayerState.Retrying(retryCount, maxRetries)
        retryJob?.cancel()
        retryJob = scope.launch {
            delay(backoffMs)
            if (currentUrl == url) {
                hasRenderedFirstFrame = false
                val player = getPlayer()
                player.stop()
                player.clearMediaItems()
                player.setMediaSource(buildMediaSource(url))
                player.prepare()
                player.playWhenReady = true
            }
        }
    }
}
