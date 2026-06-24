package com.example

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CustomWebView(
    viewModel: BrowserViewModel,
    url: String,
    zoomLevel: Float,
    isDesktopMode: Boolean,
    isIncognito: Boolean,
    isJavascriptEnabled: Boolean,
    isCookiesEnabled: Boolean,
    tabIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    val webView = remember {
        WebView(context).apply {
            settings.apply {
                javaScriptEnabled = isJavascriptEnabled
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                
                // Aggressive Cache
                cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
                databaseEnabled = true
            }
            
            android.webkit.CookieManager.getInstance().setAcceptCookie(isCookiesEnabled)
            
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = android.view.View.OVER_SCROLL_NEVER
            
            webChromeClient = object : android.webkit.WebChromeClient() {
                override fun onPermissionRequest(request: android.webkit.PermissionRequest) {
                    request.grant(request.resources)
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String,
                    callback: android.webkit.GeolocationPermissions.Callback
                ) {
                    callback.invoke(origin, true, false)
                }
            }
            
            webViewClient = object : WebViewClient() {
                private val adPattern = Regex(".*(ads|doubleclick|googleads|analytics|popunder|adservice).*")

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    // Hijack URL request and load it inside this exact webview.
                    view.loadUrl(request.url.toString())
                    return true 
                }

                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): android.webkit.WebResourceResponse? {
                    if (viewModel.state.value.isAdBlockerEnabled) {
                        val requestUrl = request.url.toString()
                        if (adPattern.containsMatchIn(requestUrl)) {
                            viewModel.incrementBlockedCount()
                            return android.webkit.WebResourceResponse(
                                "text/plain",
                                "UTF-8",
                                java.io.ByteArrayInputStream(ByteArray(0))
                            )
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    val title = view.title ?: ""
                    viewModel.addHistoryEntry(url, title)
                    viewModel.updateTabUrl(tabIndex, url)

                    if (viewModel.state.value.isAdBlockerEnabled) {
                        val styleScript = """
                            const style = document.createElement('style');
                            style.innerHTML = '.ad, .ads, [id*="google_ads"], [class*="ad-"], .banner { display: none !important; }';
                            document.head.appendChild(style);
                        """.trimIndent()
                        view.evaluateJavascript(styleScript, null)
                    }

                    if (viewModel.state.value.isForceDarkModeEnabled) {
                        val darkScript = """
                            (function() {
                                const style = document.createElement('style');
                                style.id = 'dark-mode-override';
                                style.innerHTML = 'html, body, div, p, span, h1, h2, h3, h4, h5, h6, section, article, header, footer, nav, aside { background-color: #121212 !important; color: #e2e8f0 !important; } a { color: #38bdf8 !important; } input, textarea, select { background-color: #1e293b !important; color: #ffffff !important; border-color: #475569 !important; }';
                                document.head.appendChild(style);
                            })();
                        """.trimIndent()
                        view.evaluateJavascript(darkScript, null)
                    }
                }
            }
        }
    }

    LaunchedEffect(tabIndex) {
        viewModel.webViewActions.collect { action ->
            val isSingleActive = viewModel.state.value.gridMode == GridMode.SINGLE && tabIndex == viewModel.state.value.activeTabIndex
            val isGridActive = viewModel.state.value.gridMode != GridMode.SINGLE
            if (isSingleActive || isGridActive) {
                when (action) {
                    WebViewAction.GO_BACK -> if (webView.canGoBack()) webView.goBack()
                    WebViewAction.GO_FORWARD -> if (webView.canGoForward()) webView.goForward()
                    WebViewAction.RELOAD -> webView.reload()
                }
            }
        }
    }

    LaunchedEffect(url) {
        if (webView.url != url) {
            if (isIncognito) {
                webView.clearHistory()
                webView.clearCache(true)
                android.webkit.CookieManager.getInstance().removeAllCookies(null)
                android.webkit.WebStorage.getInstance().deleteAllData()
            }
            webView.loadUrl(url)
        }
    }
    
    androidx.compose.runtime.DisposableEffect(isIncognito) {
        onDispose {
            if (isIncognito) {
                android.webkit.CookieManager.getInstance().removeAllCookies(null)
                android.webkit.WebStorage.getInstance().deleteAllData()
            }
        }
    }

    LaunchedEffect(isDesktopMode) {
        val desktopUA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        val mobileUA = android.webkit.WebSettings.getDefaultUserAgent(context)
        webView.settings.userAgentString = if (isDesktopMode) desktopUA else mobileUA
        if (webView.url != null) {
            webView.reload()
        }
    }

    LaunchedEffect(isJavascriptEnabled) {
        webView.settings.javaScriptEnabled = isJavascriptEnabled
    }
    
    LaunchedEffect(isCookiesEnabled) {
        android.webkit.CookieManager.getInstance().setAcceptCookie(isCookiesEnabled)
    }

    LaunchedEffect(zoomLevel) {
        val script = "document.body.style.zoom = '${zoomLevel}';"
        webView.evaluateJavascript(script, null)
    }

    val forceDarkState = viewModel.state.value.isForceDarkModeEnabled
    LaunchedEffect(forceDarkState) {
        if (webView.url != null) {
            webView.reload()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier.fillMaxSize()
    )
}
