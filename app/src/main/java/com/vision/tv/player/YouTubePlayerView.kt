package com.vision.tv.player

import android.annotation.SuppressLint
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    private const val APP_ORIGIN = "https://velotv.app"
    const val DESKTOP_CHROME_UA =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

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
            val desktopUrl = rawUrl
                .replace("https://m.youtube.com/", "https://www.youtube.com/")
                .replace("http://www.youtube.com/", "https://www.youtube.com/")
            val conn = (URL(desktopUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 4500
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", DESKTOP_CHROME_UA)
                setRequestProperty("Cookie", "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVzIAEaBgiA_LyaBg")
            }
            val html = conn.inputStream.bufferedReader().use { it.readText() }
            val resolvedId = canonicalRegex.find(html)?.groupValues?.getOrNull(1)
                ?: htmlVideoIdRegex.find(html)?.groupValues?.getOrNull(1)
            if (resolvedId != null) {
                YouTubeTarget.EmbedVideo(resolvedId)
            } else {
                YouTubeTarget.DirectWeb(desktopUrl)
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
                  src="https://www.youtube.com/embed/$safeId?autoplay=1&playsinline=1&controls=1&rel=0&fs=1&hd=1&vq=hd1080&iv_load_policy=3&modestbranding=1&cc_load_policy=0&enablejsapi=1&origin=$APP_ORIGIN"
                  referrerpolicy="strict-origin-when-cross-origin"
                  allow="autoplay; encrypted-media; picture-in-picture; fullscreen; accelerometer; gyroscope"
                  allowfullscreen
                ></iframe>
              </div>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var ytPlayer = null;
                var fallbackTriggered = false;
                var lockTicks = 0;

                function triggerFallback(code) {
                  if (fallbackTriggered) return;
                  fallbackTriggered = true;
                  if (window.AndroidBridge && window.AndroidBridge.onEmbedError) {
                    window.AndroidBridge.onEmbedError(String(code || "embed_error"));
                  }
                }

                function enforceHd(p) {
                  if (!p) return;
                  try {
                    if (p.setPlaybackQualityRange) {
                      p.setPlaybackQualityRange('hd720', 'hd1080');
                    }
                    if (p.getAvailableQualityLevels) {
                      var levels = p.getAvailableQualityLevels() || [];
                      if (levels.indexOf('hd1080') !== -1) {
                        p.setPlaybackQuality('hd1080');
                      } else if (levels.indexOf('hd720') !== -1) {
                        p.setPlaybackQuality('hd720');
                      } else if (levels.indexOf('large') !== -1) {
                        p.setPlaybackQuality('large');
                      }
                    } else if (p.setPlaybackQuality) {
                      p.setPlaybackQuality('hd1080');
                    }
                  } catch (e) {}
                }

                function onYouTubeIframeAPIReady() {
                  try {
                    ytPlayer = new YT.Player('ytplayer', {
                      events: {
                        onReady: function(event) {
                          enforceHd(event.target);
                          try { event.target.playVideo(); } catch (e) {}
                          var iv = setInterval(function() {
                            lockTicks++;
                            enforceHd(ytPlayer);
                            if (lockTicks >= 12) clearInterval(iv);
                          }, 2500);
                        },
                        onStateChange: function(event) {
                          if (event && (event.data === 1 || event.data === 3)) {
                            enforceHd(event.target);
                          }
                        },
                        onPlaybackQualityChange: function(event) {
                          var q = event && event.data;
                          if (q === 'tiny' || q === 'small' || q === 'medium') {
                            setTimeout(function() { enforceHd(event.target); }, 350);
                          }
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
    channelGroup: String = "",
    canZap: Boolean = false,
    onPrevChannel: () -> Unit = {},
    onNextChannel: () -> Unit = {},
    onBack: () -> Unit
) {
    var resolvedTarget by remember(url) { mutableStateOf<YouTubeTarget?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var showControls by remember(url) { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(url, showControls, interactionTick) {
        if (showControls) {
            delay(2800)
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
                color = VisionColors.Gold,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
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
                                val watchUrl = "https://www.youtube.com/watch?v=$fallbackVideoId&vq=hd1080"
                                wv.loadUrl(watchUrl, mapOf("Referer" to "https://www.youtube.com/"))
                            }
                        }

                        wv = WebView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            setBackgroundColor(android.graphics.Color.BLACK)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            settings.userAgentString = YouTubeHelper.DESKTOP_CHROME_UA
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
                                    val reqUrl = request?.url?.toString().orEmpty()
                                    if (reqUrl.startsWith("http://") || reqUrl.startsWith("https://")) {
                                        return false
                                    }
                                    return true
                                }

                                override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                    super.onPageFinished(view, loadedUrl)
                                    view?.evaluateJavascript(
                                        """
                                        (function() {
                                          try {
                                            // Ocultar cartel superior "Abrir en YouTube" y marcas flotantes
                                            var styleId = 'velo-yt-clean-style';
                                            if (!document.getElementById(styleId)) {
                                              var st = document.createElement('style');
                                              st.id = styleId;
                                              st.textContent = [
                                                '.ytp-chrome-top, .ytp-show-cards-title, .ytp-title, .ytp-title-channel, .ytp-share-button, .ytp-watch-later-button, .ytp-copylink-button, .ytp-youtube-button, .ytp-watermark, a.ytp-watermark { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',
                                                'ytd-masthead, #masthead-container, #related, #secondary, #comments, #below { display: none !important; }',
                                                'html, body { overflow: hidden !important; background: #000 !important; }'
                                              ].join(' ');
                                              document.head.appendChild(st);
                                            }
                                            // Preferir calidad HD en localStorage de YouTube
                                            localStorage.setItem('yt-player-quality', JSON.stringify({
                                              data: 'hd1080',
                                              expiration: Date.now() + 31536000000,
                                              creation: Date.now()
                                            }));
                                          } catch(e) {}

                                          function lockPlayer() {
                                            var v = document.querySelector('video');
                                            if (v) {
                                              v.muted = false;
                                              if (v.paused) { try { v.play(); } catch(e) {} }
                                            }
                                            var mp = document.querySelector('#movie_player');
                                            if (mp) {
                                              try {
                                                if (mp.setPlaybackQualityRange) mp.setPlaybackQualityRange('hd720', 'hd1080');
                                                if (mp.setPlaybackQuality) mp.setPlaybackQuality('hd1080');
                                              } catch(e) {}
                                            }
                                            var btn = document.querySelector('.ytp-large-play-button, button[aria-label*="Reproducir"], button[aria-label*="Play"]');
                                            if (btn && (!v || v.paused)) {
                                              try { btn.click(); } catch(e) {}
                                            }
                                            if (location.hostname === 'www.youtube.com' && location.pathname === '/watch') {
                                              var wrap = document.querySelector('#player, ytd-player, #movie_player');
                                              if (wrap) {
                                                wrap.style.position = 'fixed';
                                                wrap.style.top = '0';
                                                wrap.style.left = '0';
                                                wrap.style.width = '100vw';
                                                wrap.style.height = '100vh';
                                                wrap.style.zIndex = '99999';
                                                wrap.style.background = '#000';
                                              }
                                            }
                                          }
                                          lockPlayer();
                                          setTimeout(lockPlayer, 800);
                                          setTimeout(lockPlayer, 2500);
                                          setTimeout(lockPlayer, 6000);
                                          setTimeout(lockPlayer, 10000);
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
                                        "https://velotv.app/",
                                        YouTubeHelper.buildEmbedHtml(target.videoId),
                                        "text/html",
                                        "utf-8",
                                        null
                                    )
                                }

                                is YouTubeTarget.DirectWeb -> {
                                    loadUrl(target.url, mapOf("Referer" to "https://www.youtube.com/"))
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

        // Barra superior cinematográfica auto-ocultable (desaparece sola a los 2.8s)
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
                        onClick = onBack,
                        shape = RoundedCornerShape(10.dp),
                        color = VisionColors.SurfaceElevated.copy(alpha = 0.84f),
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
                            Surface(
                                color = VisionColors.Gold.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(5.dp),
                                border = BorderStroke(0.5.dp, VisionColors.Gold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "HD 1080p",
                                    color = VisionColors.Gold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            if (channelGroup.isNotBlank()) {
                                Text(
                                    text = channelGroup,
                                    color = VisionColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (canZap) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = {
                                interactionTick++
                                onPrevChannel()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = VisionColors.SurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, VisionColors.Border.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Anterior",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .size(18.dp)
                            )
                        }
                        Surface(
                            onClick = {
                                interactionTick++
                                onNextChannel()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = VisionColors.Primary.copy(alpha = 0.92f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Siguiente",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
