package com.vision.tv.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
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
    data class Ready(val qualityLabel: String = "", val tracks: List<String> = emptyList()) : PlayerState()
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
    private var retryJob: Job? = null
    private var currentUrl: String? = null
    private var hasRenderedFirstFrame = false
    private var currentQualityLabel = ""
    private var retryCount = 0
    private val maxRetries = 2
    private lateinit var trackSelector: DefaultTrackSelector

    private val _state = MutableStateFlow<PlayerState>(PlayerState.Idle)
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    @OptIn(UnstableApi::class)
    private fun createDataSourceFactory(): OkHttpDataSource.Factory {
        return OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent("AuraTV/1.0 (Android TV)")
    }

    @OptIn(UnstableApi::class)
    private fun buildPlayer(): ExoPlayer {
        trackSelector = DefaultTrackSelector(context)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(8_000, 20_000, 250, 800)
            .build()

        return ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        hasRenderedFirstFrame = true
                        _state.value = PlayerState.Ready(currentQualityLabel)
                    }

                    override fun onVideoSizeChanged(videoSize: VideoSize) {
                        currentQualityLabel = "${videoSize.height}p"
                        _state.value = PlayerState.Ready(currentQualityLabel)
                    }

                    override fun onPlayerError(error: PlaybackException) = handleError(error)
                })
            }
    }

    fun setQuality(height: Int) {
        if (height == -1) {
            trackSelector.setParameters(trackSelector.buildUponParameters().clearVideoSizeConstraints())
        } else {
            trackSelector.setParameters(trackSelector.buildUponParameters().setMaxVideoSize(1920, height))
        }
    }

    fun play(url: String, startPosition: Long = 0) {
        currentUrl = url
        val player = getPlayer()
        player.stop()
        player.setMediaItem(MediaItem.Builder().setUri(url).setStartPositionMs(startPosition).build())
        player.prepare()
        player.play()
    }
    
    fun getPlayer(): ExoPlayer {
        if (exoPlayer == null) exoPlayer = buildPlayer()
        return exoPlayer!!
    }

    fun stop() { exoPlayer?.stop() }
    fun release() { exoPlayer?.release(); exoPlayer = null }

    private fun handleError(error: PlaybackException) { /* Implementación simplificada para brevedad */ }
}
