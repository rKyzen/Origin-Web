package com.origin.browser.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import androidx.activity.compose.BackHandler

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.origin.browser.R
import com.origin.browser.data.adblock.AdBlocker
import com.origin.browser.ui.theme.*
import java.io.ByteArrayInputStream

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(
    urlToLoad: String,
    isAdBlockEnabled: Boolean,
    isStealthMode: Boolean,
    isBookmarked: Boolean,
    tabsCount: Int = 0,
    onSearch: (String) -> Unit,
    onPageLoaded: (title: String, url: String) -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleAdBlock: () -> Unit,
    onToggleStealthMode: () -> Unit,
    onGoHome: () -> Unit
) {
    var currentUrl by remember { mutableStateOf(urlToLoad) }
    var pageTitle by remember { mutableStateOf("") }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var lastRequestedUrl by remember { mutableStateOf("") }

    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    // Desktop Site state
    var isDesktopSite by remember { mutableStateOf(false) }

    // Fullscreen video state
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Find in Page state
    var isFindInPageOpen by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findMatchOrdinal by remember { mutableIntStateOf(0) }
    var findMatchCount by remember { mutableIntStateOf(0) }

    // Page loading progress state
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }

    // Desktop mode state
    var isDesktopMode by remember { mutableStateOf(false) }

    var bottomSearchText by remember { mutableStateOf("") }
    var isMoreMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(isDesktopMode) {
        webViewInstance?.settings?.userAgentString = if (isDesktopMode) {
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        } else {
            null
        }
    }

    LaunchedEffect(urlToLoad) {
        if (urlToLoad.isBlank()) {
            lastRequestedUrl = ""
            webViewInstance?.stopLoading()
            webViewInstance?.onPause()
        }
    }

    BackHandler(enabled = urlToLoad.isNotBlank()) {
        if (canGoBack) {
            webViewInstance?.goBack()
        } else {
            onGoHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OriginDarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {

            // ==================== LOADING PROGRESS BAR ====================
            if (isLoading) {
                LinearProgressIndicator(
                    progress = { loadProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = OriginWhite,
                    trackColor = Color.Transparent
                )
            }

            // ==================== FIND IN PAGE BAR ====================
            if (isFindInPageOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OriginSurface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = findQuery,
                        onValueChange = { query ->
                            findQuery = query
                            webViewInstance?.findAllAsync(query)
                        },
                        placeholder = { Text("Find in page...", color = OriginMutedText, fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OriginWhite,
                            unfocusedBorderColor = OriginOutline,
                            focusedTextColor = OriginWhite,
                            unfocusedTextColor = OriginWhite,
                            focusedContainerColor = OriginDarkBackground,
                            unfocusedContainerColor = OriginDarkBackground
                        ),
                        textStyle = TextStyle(fontSize = 13.sp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (findQuery.isNotEmpty()) {
                        Text(
                            text = if (findMatchCount > 0) "${findMatchOrdinal + 1}/$findMatchCount" else "0/0",
                            color = OriginMutedText,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = { webViewInstance?.findNext(false) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("▲", color = OriginWhite, fontSize = 12.sp)
                    }

                    IconButton(
                        onClick = { webViewInstance?.findNext(true) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("▼", color = OriginWhite, fontSize = 12.sp)
                    }

                    IconButton(
                        onClick = {
                            isFindInPageOpen = false
                            findQuery = ""
                            webViewInstance?.clearMatches()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("✕", color = OriginMutedText, fontSize = 14.sp)
                    }
                }
            }

            // ==================== MAIN WEBVIEW VIEWPORT ====================
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        // General settings
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        @Suppress("DEPRECATION")
                        settings.databaseEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        overScrollMode = WebView.OVER_SCROLL_NEVER

                        // Credential Management (Autofill Framework)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                        }

                        // Cookie Persistence
                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        // Force Dark Mode setup
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                            WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, true)
                        } else if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                            @Suppress("DEPRECATION")
                            WebSettingsCompat.setForceDark(settings, WebSettingsCompat.FORCE_DARK_ON)
                        }

                        // Find in page listener
                        setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                            findMatchOrdinal = activeMatchOrdinal
                            findMatchCount = numberOfMatches
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                loadProgress = newProgress
                                isLoading = newProgress < 100
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                if (!title.isNullOrBlank()) {
                                    pageTitle = title
                                }
                            }

                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                super.onShowCustomView(view, callback)
                                customView = view
                                customViewCallback = callback
                            }

                            override fun onHideCustomView() {
                                super.onHideCustomView()
                                customViewCallback?.onCustomViewHidden()
                                customViewCallback = null
                                customView = null
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                url?.let {
                                    currentUrl = it
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.let { wv ->
                                    canGoBack = wv.canGoBack()
                                    canGoForward = wv.canGoForward()

                                    val finalUrl = url ?: wv.url ?: ""
                                    val finalTitle = wv.title ?: pageTitle
                                    if (finalUrl.isNotBlank()) {
                                        onPageLoaded(finalTitle, finalUrl)
                                    }

                                    // Cookie flush
                                    CookieManager.getInstance().flush()
                                }
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                if (isAdBlockEnabled && request != null) {
                                    val reqUrl = request.url.toString()
                                    if (AdBlocker.shouldBlock(reqUrl)) {
                                        return WebResourceResponse(
                                            "text/plain",
                                            "utf-8",
                                            ByteArrayInputStream("".toByteArray())
                                        )
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }
                        }

                        webViewInstance = this
                    }
                },
                update = { webView ->
                    webViewInstance = webView
                    if (urlToLoad.isNotBlank() && urlToLoad != lastRequestedUrl) {
                        lastRequestedUrl = urlToLoad
                        if (webView.url != urlToLoad) {
                            webView.loadUrl(urlToLoad)
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        // ==================== BOTTOM SEARCH PILL BAR ====================
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(OriginBlack.copy(alpha = 0.5f))
                    .border(1.dp, OriginWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Search",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = bottomSearchText,
                        onValueChange = { bottomSearchText = it },
                        placeholder = {
                            Text(
                                text = "Search here...",
                                color = OriginWhite.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = OriginWhite,
                            fontSize = 14.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = OriginWhite
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (bottomSearchText.isNotBlank()) {
                                onSearch(bottomSearchText.trim())
                            }
                        }),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(OriginBlack.copy(alpha = 0.5f))
                    .border(1.dp, OriginWhite, CircleShape)
                    .clickable { onOpenTabs() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_tabs),
                    contentDescription = "Tabs",
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(OriginBlack.copy(alpha = 0.5f))
                    .border(1.dp, OriginWhite, CircleShape)
                    .clickable { isMoreMenuOpen = true },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(4.dp, 20.dp)) {
                    val dotRadius = 2.dp.toPx()
                    val dotSpacing = 8.dp.toPx()
                    val startY = (size.height - (dotRadius * 2 + dotSpacing * 2)) / 2 + dotRadius
                    drawCircle(color = Color.White, radius = dotRadius, center = Offset(size.width / 2, startY))
                    drawCircle(color = Color.White, radius = dotRadius, center = Offset(size.width / 2, startY + dotSpacing))
                    drawCircle(color = Color.White, radius = dotRadius, center = Offset(size.width / 2, startY + dotSpacing * 2))
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
        ) {
            DropdownMenu(
                expanded = isMoreMenuOpen,
                onDismissRequest = { isMoreMenuOpen = false },
                modifier = Modifier
                    .background(OriginDarkBackground.copy(alpha = 0.95f))
                    .border(1.dp, OriginOutline, RoundedCornerShape(8.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("Home", color = OriginWhite) },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_home), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        onGoHome()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Previous Page", color = if (canGoBack) OriginWhite else OriginWhite.copy(alpha = 0.35f)) },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_nav_back), contentDescription = null, modifier = Modifier.size(20.dp), alpha = if (canGoBack) 1.0f else 0.35f) },
                    onClick = {
                        if (canGoBack) {
                            isMoreMenuOpen = false
                            webViewInstance?.goBack()
                        }
                    }
                )
                DropdownMenuItem(
                    text = { Text("Next Page", color = if (canGoForward) OriginWhite else OriginWhite.copy(alpha = 0.35f)) },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_nav_forward), contentDescription = null, modifier = Modifier.size(20.dp), alpha = if (canGoForward) 1.0f else 0.35f) },
                    onClick = {
                        if (canGoForward) {
                            isMoreMenuOpen = false
                            webViewInstance?.goForward()
                        }
                    }
                )
                DropdownMenuItem(
                    text = { Text("Bookmarks", color = OriginWhite) },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_bookmark), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        onOpenBookmarks()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isBookmarked) "Remove Bookmark" else "Add Bookmark",
                            color = OriginWhite
                        )
                    },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_bookmerked), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        onToggleBookmark()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Find in Page", color = OriginWhite) },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_find_in_page), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        isFindInPageOpen = true
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isAdBlockEnabled) "Ad Blocker: ON" else "Ad Blocker: OFF",
                            color = if (isAdBlockEnabled) Color(0xFF6BFFB8) else OriginWhite
                        )
                    },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_ad_blocker), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        onToggleAdBlock()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isStealthMode) "Stealth Mode: ON" else "Stealth Mode: OFF",
                            color = if (isStealthMode) Color(0xFF6BFFB8) else OriginWhite
                        )
                    },
                    leadingIcon = { Image(painter = painterResource(id = R.drawable.ic_stealth_mode), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        isMoreMenuOpen = false
                        onToggleStealthMode()
                    }
                )
            }
        }

        // Fullscreen video overlay
        if (customView != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.FrameLayout(ctx).also { fl ->
                            fl.addView(customView)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
