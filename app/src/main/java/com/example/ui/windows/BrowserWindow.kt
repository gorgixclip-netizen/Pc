package com.example.ui.windows

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

private val QuickBookmarks = listOf(
    "Google" to "https://www.google.com",
    "Wikipedia" to "https://www.wikipedia.org",
    "GitHub" to "https://github.com",
    "DuckDuckGo" to "https://duckduckgo.com",
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWindow(
    initialUrl: String,
    onUrlChanged: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var addressInput by remember(initialUrl) { mutableStateOf(initialUrl) }
    var progress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }

    val navigateTo: (String) -> Unit = { raw ->
        val trimmed = raw.trim()
        val finalUrl = when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            trimmed.contains('.') && !trimmed.contains(' ') -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${Uri.encode(trimmed)}"
        }
        addressInput = finalUrl
        rendererCrashed = false
        onUrlChanged(finalUrl)
        webViewRef?.loadUrl(finalUrl)
    }

    // Properly pause/resume WebView timers with Activity lifecycle to avoid orphan frame releases.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Address Bar Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() }) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.browser_back),
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = { if (webViewRef?.canGoForward() == true) webViewRef?.goForward() }) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = stringResource(R.string.browser_forward),
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = {
                rendererCrashed = false
                webViewRef?.reload()
            }) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.browser_reload),
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = { navigateTo("https://www.google.com") }) {
                Icon(
                    Icons.Rounded.Home,
                    contentDescription = stringResource(R.string.browser_home),
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x44000000))
                    .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(
                        color = WinTextPrimary,
                        fontFamily = MonoFontFamily,
                    ),
                    cursorBrush = SolidColor(WinAccentCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { navigateTo(addressInput) }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            IconButton(
                onClick = {
                    val safeUri = runCatching { Uri.parse(addressInput) }.getOrNull()
                    if (safeUri != null && (safeUri.scheme == "https" || safeUri.scheme == "http")) {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, safeUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    }
                },
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = stringResource(R.string.browser_external),
                    tint = WinAccentCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Compact Bookmark Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E1522))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickBookmarks.forEach { (label, url) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x18FFFFFF))
                        .clickable { navigateTo(url) }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = WinTextSecondary,
                    )
                }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = WinAccentCyan,
                trackColor = Color.Transparent,
            )
        }

        if (rendererCrashed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF0E1522)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Web renderer stopped — tap Reload to recover.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WinTextSecondary,
                )
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        setBackgroundColor(AndroidColor.parseColor("#FF0E1522"))
                        overScrollMode = View.OVER_SCROLL_NEVER
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = false
                            allowContentAccess = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            cacheMode = WebSettings.LOAD_DEFAULT
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                offscreenPreRaster = false
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val scheme = request?.url?.scheme ?: return false
                                return scheme != "https"
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (!url.isNullOrBlank() && url != "about:blank") {
                                    addressInput = url
                                    onUrlChanged(url)
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?,
                            ): Boolean {
                                rendererCrashed = true
                                webViewRef = null
                                return true
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }

                        loadUrl(initialUrl)
                        webViewRef = this
                    }
                },
                onRelease = { webView ->
                    // Detach and flush gracefully before destroy to prevent FrameEvents orphan frame releases.
                    runCatching {
                        webView.stopLoading()
                        webView.onPause()
                        webView.loadUrl("about:blank")
                        webView.clearHistory()
                        webView.webChromeClient = WebChromeClient()
                        webView.webViewClient = WebViewClient()
                        (webView.parent as? ViewGroup)?.removeView(webView)
                        webView.removeAllViews()
                        webView.destroy()
                    }
                    if (webViewRef === webView) {
                        webViewRef = null
                    }
                },
            )
        }
    }
}
