package com.vision.tv.player

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vision.tv.ui.theme.VisionColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object YouTubeHelper {
    private val watchIdRegex = Regex("[?&]v=([a-zA-Z0-9_-]{11})")
    private val shortIdRegex = Regex("""youtu\.be/([a-zA-Z0-9_-]{11})""")
    private val embedIdRegex = Regex("""youtube\.com/embed/([a-zA-Z0-9_-]{11})""")
    private val htmlVideoIdRegex = Regex("\"videoId\":\"([a-zA-Z0-9_-]{11})\"")

    fun isYouTubeUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("youtube.com/") || lower.contains("youtu.be/")
    }

    suspend fun resolvePlayableUrl(rawUrl: String): String = withContext(Dispatchers.IO) {
        runCatching {
            val directId = watchIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)
                ?: shortIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)
                ?: embedIdRegex.find(rawUrl)?.groupValues?.getOrNull(1)

            val targetFetch = if (directId != null) {
                "https://www.youtube.com/watch?v=$directId"
            } else {
                rawUrl
            }

            val conn = (URL(targetFetch).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                instanceFollowRedirects = true
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 Chrome/128.0.0.0 Mobile Safari/537.36"
                )
                setRequestProperty("Cookie", "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVzIAEaBgiA_LyaBg")
            }

            val html = conn.inputStream.bufferedReader().use { it.readText() }
            val resolvedId = directId ?: htmlVideoIdRegex.find(html)?.groupValues?.getOrNull(1)
            val embeddable = html.contains("\"playableInEmbed\":true")

            when {
                resolvedId != null && embeddable ->
                    "https://www.youtube.com/embed/$resolvedId?autoplay=1&playsinline=1&rel=0&fs=1"
                resolvedId != null ->
                    "https://m.youtube.com/watch?v=$resolvedId"
                else -> rawUrl
            }
        }.getOrElse { rawUrl }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerView(
    url: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var resolvedUrl by remember(url) { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(url) {
        resolvedUrl = null
        resolvedUrl = YouTubeHelper.resolvePlayableUrl(url)
    }

    DisposableEffect(Unit) {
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
    ) {
        val targetUrl = resolvedUrl
        if (targetUrl == null) {
            CircularProgressIndicator(
                color = VisionColors.Primary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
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
                    val wv = WebView(ctx).apply {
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

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.evaluateJavascript(
                                    """
                                    (function(){
                                      var v = document.querySelector('video');
                                      if(v){ v.muted = false; v.play().catch(function(){}); }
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

                        loadUrl(targetUrl)
                    }
                    webViewRef = wv
                    container.addView(wv)
                    container
                },
                update = { _ -> }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black.copy(alpha = 0.72f),
                    contentColor = Color.White
                )
            ) {
                Text("← Volver", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VisionColors.Primary.copy(alpha = 0.88f),
                    contentColor = Color.White
                )
            ) {
                Text("▶ Abrir en YouTube", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
