package com.vision.tv.player

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent as NativeKeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vision.tv.ui.theme.VisionColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

sealed interface YouTubeTarget {
    data class EmbedVideo(val videoId: String) : YouTubeTarget
    data class DirectWeb(val url: String) : YouTubeTarget
}

object YouTubeHelper {
    private val watchIdRegex = Regex("[?&]v=([a-zA-Z0-9_-]{11})")
    private val shortIdRegex = Regex("""youtu\.be/([a-zA-Z0-9_-]{11})""")
    private val embedIdRegex = Regex("""youtube\.com/embed/([a-zA-Z0-9_-]{11})""")
    private val canonicalRegex = Regex("""rel="canonical"\s+href="https://(?:www|m)\.youtube\.com/watch\?v=([a-zA-Z0-9_-]{11})"""")
    private val htmlVideoIdRegex = Regex("\"videoId\":\"([a-zA-Z0-9_-]{11})\"")

    private const val APP_ORIGIN = "https://visiontv.app"

    fun isYouTubeUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("youtube.com/") || lower.contains("youtu.be/")
    }

    fun extractDirectVideoId(rawUrl: String): String? {
        return watchIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)
            ?: shortIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)
            ?: embedIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)
    }

    suspend fun resolveTarget(rawUrl: String): YouTubeTarget = withContext(Dispatchers.IO) {
        val directId = extractDirectVideoId(rawUrl)
        if (directId != null) {
            return@withContext YouTubeTarget.EmbedVideo(directId)
        }

        runCatching {
            val mobileUrl = rawUrl
                .replace("https://www.youtube.com/", "https://m.youtube.com/")
                .replace("http://www.youtube.com/", "https://m.youtube.com/")

            val conn = (URL(mobileUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                instanceFollowRedirects = true
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                )
                setRequestProperty("Cookie", "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVzIAEaBgiA_LyaBg")
            }

            val html = conn.inputStream.bufferedReader().use { it.readText() }
            val resolvedId = canonicalRegex.find(html)?.groupValues?.getOrNull(1)
                ?: htmlVideoIdRegex.find(html)?.groupValues?.getOrNull(1)

            if (resolvedId != null) {
                YouTubeTarget.EmbedVideo(resolvedId)
            } else {
                YouTubeTarget.DirectWeb(mobileUrl)
            }
        }.getOrElse {
            YouTubeTarget.DirectWeb(rawUrl)
        }
    }

    fun buildEmbedHtml(videoId: String): String {
        val safeId = videoId.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
              <meta name="referrer" content="strict-origin-when-cross-origin" />
              <style>
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100%;
                  height: 100%;
                  background: #000000;
                  overflow: hidden;
                }
                #player-wrap, #ytplayer {
                  position: fixed;
                  inset: 0;
                  width: 100%;
                  height: 100%;
                  border: 0;
                }
              </style>
            </head>
            <body>
              <div id="player-wrap">
                <iframe
                  id="ytplayer"
                  src="https://www.youtube.com/embed/$safeId?autoplay=1&playsinline=1&controls=1&rel=0&fs=1&modestbranding=1&enablejsapi=1&origin=$APP_ORIGIN"
                  referrerpolicy="strict-origin-when-cross-origin"
                  allow="autoplay; encrypted-media; picture-in-picture; fullscreen; accelerometer; gyroscope"
                  allowfullscreen
                ></iframe>
              </div>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var ytPlayer = null;
                var fallbackTriggered = false;
                function triggerFallback(code) {
                  if (fallbackTriggered) return;
                  fallbackTriggered = true;
                  if (window.AndroidBridge && window.AndroidBridge.onEmbedError) {
                    window.AndroidBridge.onEmbedError(String(code || "embed_error"));
                  }
                }
                function onYouTubeIframeAPIReady() {
                  try {
                    ytPlayer = new YT.Player('ytplayer', {
                      events: {
                        onReady: function(event) {
                          try { event.target.playVideo(); } catch (e) {}
                        },
                        onError: function(event) {
                          triggerFallback(event && event.data);
                        }
                      }
                    });
                  } catch (e) {}
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }
}

private class YouTubeJsBridge(
    private val onFallbackNeeded: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onEmbedError(code: String) {
        mainHandler.post {
            onFallbackNeeded()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface", "ClickableViewAccessibility")
@Composable
fun YouTubePlayerView(
    url: String,
    channelTitle: String = "",
    canZap: Boolean = false,
    onPrevChannel: () -> Unit = {},
    onNextChannel: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var resolvedTarget by remember(url) { mutableStateOf<YouTubeTarget?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var showControls by remember(url) { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(url, showControls, interactionTick) {
        if (showControls) {
            delay(3200)
            showControls = false
        }
    }

    LaunchedEffect(url) {
        resolvedTarget = null
        resolvedTarget = YouTubeHelper.resolveTarget(url)
    }

    DisposableEffect(url) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                onPause()
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == NativeKeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        NativeKeyEvent.KEYCODE_BACK,
                        NativeKeyEvent.KEYCODE_ESCAPE -> {
                            onBack()
                            true
                        }
                        NativeKeyEvent.KEYCODE_DPAD_UP,
                        NativeKeyEvent.KEYCODE_CHANNEL_UP -> {
                            if (canZap) {
                                onPrevChannel()
                                true
                            } else false
                        }
                        NativeKeyEvent.KEYCODE_DPAD_DOWN,
                        NativeKeyEvent.KEYCODE_CHANNEL_DOWN -> {
                            if (canZap) {
                                onNextChannel()
                                true
                            } else false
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
        val target = resolvedTarget
        if (target == null) {
            CircularProgressIndicator(
                color = VisionColors.Primary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            key(url) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val container = FrameLayout(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }

                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setCookie(
                        "https://www.youtube.com",
                        "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVzIAEaBgiA_LyaBg"
                    )
                    cookieManager.setCookie(
                        "https://m.youtube.com",
                        "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVzIAEaBgiA_LyaBg"
                    )

                    var customView: View? = null
                    lateinit var wv: WebView
                    var loadedWatchFallback = false

                    val fallbackVideoId = (target as? YouTubeTarget.EmbedVideo)?.videoId
                    val switchToWatchPage = {
                        if (!loadedWatchFallback && fallbackVideoId != null) {
                            loadedWatchFallback = true
                            val watchUrl = "https://m.youtube.com/watch?v=$fallbackVideoId"
                            wv.loadUrl(watchUrl, mapOf("Referer" to "https://m.youtube.com/"))
                        }
                    }

                    wv = WebView(ctx).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                        keepScreenOn = true
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        setOnTouchListener { _, event ->
                            if (event.action == MotionEvent.ACTION_DOWN) {
                                showControls = true
                                interactionTick++
                            }
                            false
                        }

                        addJavascriptInterface(
                            YouTubeJsBridge(onFallbackNeeded = switchToWatchPage),
                            "AndroidBridge"
                        )

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val next = request?.url?.toString().orEmpty()
                                return !(next.contains("youtube.com") || next.contains("youtu.be") || next.contains("googlevideo.com"))
                            }

                            override fun onPageFinished(view: WebView?, pageUrl: String?) {
                                super.onPageFinished(view, pageUrl)
                                view?.evaluateJavascript(
                                    """
                                    (function(){
                                      function prepMobilePlayer() {
                                        var v = document.querySelector('video');
                                        if (v) {
                                          v.muted = false;
                                          if (v.paused) { v.play().catch(function(){}); }
                                        }
                                        var btn = document.querySelector('.ytp-large-play-button, button[aria-label*="Reproducir"], button[aria-label*="Play"]');
                                        if (btn && (!v || v.paused)) {
                                          try { btn.click(); } catch(e) {}
                                        }
                                        if (location.hostname === 'm.youtube.com') {
                                          var playerBox = document.querySelector('#player-container-id, .player-container, ytm-player');
                                          if (playerBox) {
                                            playerBox.style.position = 'fixed';
                                            playerBox.style.top = '0';
                                            playerBox.style.left = '0';
                                            playerBox.style.width = '100vw';
                                            playerBox.style.height = '100vh';
                                            playerBox.style.zIndex = '9999';
                                            playerBox.style.background = '#000';
                                          }
                                          window.scrollTo(0, 0);
                                        }
                                      }
                                      prepMobilePlayer();
                                      setTimeout(prepMobilePlayer, 600);
                                      setTimeout(prepMobilePlayer, 1500);
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                if (view == null) return
                                customView?.let { container.removeView(it) }
                                customView = view
                                container.addView(
                                    view,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                )
                            }

                            override fun onHideCustomView() {
                                customView?.let { container.removeView(it) }
                                customView = null
                            }
                        }

                        when (target) {
                            is YouTubeTarget.EmbedVideo -> {
                                loadDataWithBaseURL(
                                    "https://visiontv.app/",
                                    YouTubeHelper.buildEmbedHtml(target.videoId),
                                    "text/html",
                                    "utf-8",
                                    null
                                )
                            }
                            is YouTubeTarget.DirectWeb -> {
                                loadUrl(target.url, mapOf("Referer" to "https://m.youtube.com/"))
                            }
                        }
                    }

                    webViewRef = wv
                    container.addView(wv)
                    container
                },
                update = { _ -> }
            )
            }
        }

        // Barra superior auto-ocultable (desaparece sola a los 3.2s para ver limpio)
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
                    .background(Color.Black.copy(alpha = 0.56f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Button(
                        onClick = onBack,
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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canZap) {
                        Button(
                            onClick = {
                                interactionTick++
                                onPrevChannel()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VisionColors.SurfaceCard.copy(alpha = 0.9f),
                                contentColor = Color.White
                            )
                        ) {
                            Text("◀")
                        }
                        Button(
                            onClick = {
                                interactionTick++
                                onNextChannel()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VisionColors.SurfaceCard.copy(alpha = 0.9f),
                                contentColor = Color.White
                            )
                        ) {
                            Text("▶")
                        }
                    }

                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VisionColors.Primary.copy(alpha = 0.82f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("YouTube", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
