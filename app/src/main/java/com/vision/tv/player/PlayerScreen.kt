package com.vision.tv.player

import android.view.KeyEvent as NativeKeyEvent
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val channelGroup = channel?.group.orEmpty()
    val canZap = playlist.size > 1
    val isYouTube = remember(url) { YouTubeHelper.isYouTubeUrl(url) }
    val controllerState by viewModel.playerState.collectAsState()
    val playerFocusRequester = remember { FocusRequester() }
    var showControls by remember(url) { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }

    val qualityLabel = (controllerState as? PlayerState.Ready)?.qualityLabel.orEmpty()

    BackHandler {
        viewModel.stop()
        onBack()
    }

    LaunchedEffect(url, showControls, interactionTick) {
        if (showControls) {
            delay(2800)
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
            channelGroup = channelGroup,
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
                    controllerShowTimeoutMs = 2800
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

        // Barra superior cinematográfica auto-ocultable (desaparece a los 2.8s)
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
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = {
                            viewModel.stop()
                            onBack()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = VisionColors.SurfaceElevated.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, VisionColors.Border.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Volver",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(VisionColors.LiveRed, CircleShape)
                            )
                            Text(
                                text = if (channelGroup.isNotBlank()) "EN VIVO · $channelGroup" else "EN VIVO",
                                color = VisionColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            if (qualityLabel.isNotBlank()) {
                                Surface(
                                    color = VisionColors.Gold.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(5.dp),
                                    border = BorderStroke(0.5.dp, VisionColors.Gold.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = qualityLabel,
                                        color = VisionColors.Gold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (canZap) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = {
                                interactionTick++
                                onSelectIndex(currentIndex - 1)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = VisionColors.SurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, VisionColors.Border.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Anterior",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Ant.", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            onClick = {
                                interactionTick++
                                onSelectIndex(currentIndex + 1)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = VisionColors.Primary.copy(alpha = 0.92f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Sig.", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Siguiente",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        when (val state = controllerState) {
            is PlayerState.Buffering -> {
                if (state.isInitialLoad) {
                    // Indicador minimalista al cambiar de canal (sin cartel gigante)
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, VisionColors.Gold.copy(alpha = 0.3f)),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = VisionColors.Gold,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = channelTitle.ifBlank { "Sincronizando" },
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    // Micro-indicador discreto en esquina durante micro-rebuffers (no tapa la imagen)
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(20.dp)
                            .size(18.dp),
                        color = VisionColors.Gold.copy(alpha = 0.85f),
                        strokeWidth = 2.dp
                    )
                }
            }

            is PlayerState.Retrying -> {
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, VisionColors.Primary.copy(alpha = 0.45f)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = VisionColors.Primary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Reconectando (${state.attempt}/${state.max})",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            is PlayerState.Error -> {
                Surface(
                    color = VisionColors.SurfaceElevated.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, VisionColors.Border),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = VisionColors.Primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Señal no disponible en este momento",
                            color = VisionColors.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.code,
                            color = VisionColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { viewModel.play(url) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VisionColors.Gold, contentColor = Color.Black)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reintentar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            if (canZap) {
                                Button(
                                    onClick = { onSelectIndex(currentIndex + 1) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = VisionColors.Primary, contentColor = Color.White)
                                ) {
                                    Text("Siguiente", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.stop()
                                    onBack()
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VisionColors.SurfaceCard, contentColor = Color.White)
                            ) {
                                Text("Volver", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}
