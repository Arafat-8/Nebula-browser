package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel



@Composable
fun GridBrowserScreen(viewModel: BrowserViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    val permissionsLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionsLauncher.launch(permissions.toTypedArray())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Dark canvas background
            .clipToBounds()
    ) {
        val targetWidth = screenWidth * state.viewportWidthPercent

        Box(
            modifier = Modifier
                .width(targetWidth)
                .fillMaxHeight()
                .align(Alignment.Center)
                .background(Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (state.gridMode == GridMode.SINGLE) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        state.tabs.forEachIndexed { index, tabUrl ->
                            val isActive = index == state.activeTabIndex
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = if (isActive) 1f else 0f
                                        translationX = if (isActive) 0f else 10000f
                                    }
                            ) {
                                CustomWebView(
                                    viewModel = viewModel,
                                    url = tabUrl,
                                    zoomLevel = state.zoomLevel,
                                    isDesktopMode = state.isDesktopMode,
                                    isIncognito = state.isIncognito,
                                    isJavascriptEnabled = state.isJavascriptEnabled,
                                    isCookiesEnabled = state.isCookiesEnabled,
                                    tabIndex = index
                                )
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        val weight = 1f / 4f
                        when (state.gridMode) {
                            GridMode.SPLIT -> {
                                Box(modifier = Modifier.weight(0.5f).fillMaxHeight().graphicsLayer()) {
                                    CustomWebView(viewModel = viewModel, url = state.urls[0], zoomLevel = state.zoomLevel, isDesktopMode = state.isDesktopMode, isIncognito = state.isIncognito, isJavascriptEnabled = state.isJavascriptEnabled, isCookiesEnabled = state.isCookiesEnabled, tabIndex = 0)
                                }
                                Box(modifier = Modifier.weight(0.5f).fillMaxHeight().graphicsLayer()) {
                                    CustomWebView(viewModel = viewModel, url = state.urls[2], zoomLevel = state.zoomLevel, isDesktopMode = state.isDesktopMode, isIncognito = state.isIncognito, isJavascriptEnabled = state.isJavascriptEnabled, isCookiesEnabled = state.isCookiesEnabled, tabIndex = 2)
                                }
                            }
                            GridMode.QUAD -> {
                                for (i in 0..3) {
                                    Box(modifier = Modifier.weight(weight).fillMaxHeight().graphicsLayer()) {
                                        CustomWebView(viewModel = viewModel, url = state.urls[i], zoomLevel = state.zoomLevel, isDesktopMode = state.isDesktopMode, isIncognito = state.isIncognito, isJavascriptEnabled = state.isJavascriptEnabled, isCookiesEnabled = state.isCookiesEnabled, tabIndex = i)
                                    }
                                }
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
        
        FloatingBubble(
            onQuickActionTap = { viewModel.toggleMenu() },
            onSwipeLeft = { viewModel.dispatchWebViewAction(WebViewAction.GO_BACK) },
            onSwipeRight = { viewModel.dispatchWebViewAction(WebViewAction.GO_FORWARD) },
            onRefresh = { viewModel.dispatchWebViewAction(WebViewAction.RELOAD) },
            onLongPress = { viewModel.dispatchWebViewAction(WebViewAction.RELOAD) },
            isMenuOpen = state.isMenuOpen || state.isSettingsOpen || state.isHistoryOpen
        )

        if (state.isMenuOpen) {
            QuickMenuPanel(
                 viewModel = viewModel,
                 onSettingsClick = { viewModel.toggleSettings() },
                 onClose = { viewModel.toggleMenu() }
            )
        }
        
        if (state.isSettingsOpen) {
            SettingsPanel(
                viewModel = viewModel,
                onClose = { viewModel.toggleSettings() }
            )
        }
        
        if (state.isHistoryOpen) {
            HistoryPanel(
                viewModel = viewModel,
                onClose = { viewModel.toggleHistory() }
            )
        }
    }
}
