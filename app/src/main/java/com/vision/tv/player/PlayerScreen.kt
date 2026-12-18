package com.vision.tv.player

import android.view.KeyEvent as NativeKeyEvent
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.vision.tv.data.model.Channel
import com.vision.tv.ui.theme.VisionColors
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    playlist: List<Channel>,
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PlayerViewModel
) {
    val channel = playlist.getOrNull(currentIndex)
    val url = channel?.url.orEmpty()
    val channelTitle = channel?.name.orEmpty()
    val canZap = playlist.size > 1

    val isYouTube = remember(url) { YouTubeHelper.isYouTubeUrl(url) }
    val controllerState by viewModel.playerState.collectAsState()
    val playerFocusRequester = remember { FocusRequester() }
    var showControls by remember(url) { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }

    BackHandler {
        viewModel.stop()
        onBack()
    }

    // Oculta automáticamente la barra/botón Volver tras 3.2 segundos
    LaunchedEffect(url, showControls, interactionTick) {
        if (showControls) {
            delay(3200)
            showControls = false
        }
    }

    if (isYouTube) {
        LaunchedEffect(url) {
            viewModel.stop()
        }
        YouTubePlayerView(
            url = url,
            channelTitle = channelTitle,
            canZap = canZap,
            onPrevChannel = { onSelectIndex(currentIndex - 1) },
            onNextChannel = { onSelectIndex(currentIndex + 1) },
            onBack = {
                viewModel.stop()
                onBack()
            }
        )
        return
    }

    LaunchedEffect(url) {
        if (url.isNotBlank()) {
            viewModel.play(url)
        }
        runCatching { playerFocusRequester.requestFocus() }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stop()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(playerFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == NativeKeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        NativeKeyEvent.KEYCODE_BACK,
                        NativeKeyEvent.KEYCODE_ESCAPE -> {
                            viewModel.stop()
                            onBack()
                            true
                        }
                        NativeKeyEvent.KEYCODE_DPAD_UP,
                        NativeKeyEvent.KEYCODE_CHANNEL_UP -> {
                            if (canZap) {
                                onSelectIndex(currentIndex - 1)
                                true
                            } else false
                        }
                        NativeKeyEvent.KEYCODE_DPAD_DOWN,
                        NativeKeyEvent.KEYCODE_CHANNEL_DOWN -> {
                            if (canZap) {
                                onSelectIndex(currentIndex + 1)
                                true
                            } else false
                        }
                        NativeKeyEvent.KEYCODE_DPAD_CENTER,
                        NativeKeyEvent.KEYCODE_ENTER,
                        NativeKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                            showControls = !showControls
                            interactionTick++
                            true
                        }
                        else -> {
                            showControls = true
                            interactionTick++
                            false
                        }
                    }
                } else {
                    false
                }
            }
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                PlayerView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                    controllerAutoShow = false
                    controllerShowTimeoutMs = 3000
                    keepScreenOn = true
                    isFocusable = false
                    isFocusableInTouchMode = false
                    player = viewModel.getPlayer()
                    setOnTouchListener { _, event ->
                        if (event.action == MotionEvent.ACTION_DOWN) {
                            showControls = !showControls
                            interactionTick++
                        }
                        false
                    }
                }
            },
            update = { playerView ->
                if (playerView.player !== viewModel.getPlayer()) {
                    playerView.player = viewModel.getPlayer()
                }
            }
        )

        // Barra superior auto-ocultable (desaparece sola a los 3.2s)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Button(
                        onClick = {
                            viewModel.stop()
                            onBack()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black.copy(alpha = 0.78f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("← Volver", fontWeight = FontWeight.SemiBold)
                    }

                    if (channelTitle.isNotBlank()) {
                        Text(
                            text = channelTitle,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (canZap) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                interactionTick++
                                onSelectIndex(currentIndex - 1)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VisionColors.SurfaceCard.copy(alpha = 0.9f),
                                contentColor = Color.White
                            )
                        ) {
                            Text("◀ Anterior")
                        }
                        Button(
                            onClick = {
                                interactionTick++
                                onSelectIndex(currentIndex + 1)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VisionColors.Primary.copy(alpha = 0.9f),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Siguiente ▶")
                        }
                    }
                }
            }
        }

        when (val state = controllerState) {
            is PlayerState.Buffering -> {
                Surface(
                    color = Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Cargando señal...",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            is PlayerState.Retrying -> {
                Surface(
                    color = Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Reconectando (${state.attempt}/${state.max})...",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            is PlayerState.Error -> {
                Surface(
                    color = Color(0xCC1F1F1F),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Error al reproducir el canal",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = state.code,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { viewModel.play(url) }) {
                                Text("Reintentar")
                            }
                            if (canZap) {
                                Button(onClick = { onSelectIndex(currentIndex + 1) }) {
                                    Text("Siguiente ▶")
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.stop()
                                    onBack()
                                }
                            ) {
                                Text("Volver")
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}
