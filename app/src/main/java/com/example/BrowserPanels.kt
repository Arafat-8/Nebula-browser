package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SegmentedGridModeSelector(currentMode: GridMode, onModeSelected: (GridMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val modes = listOf(
            GridMode.SINGLE to "1x1 Single",
            GridMode.SPLIT to "2x1 Split",
            GridMode.QUAD to "4x1 Quad"
        )
        modes.forEach { (mode, label) ->
            val isSelected = currentMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                    .clickable { onModeSelected(mode) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (isSelected) Color.White else Color.Gray, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun QuickMenuPanel(viewModel: BrowserViewModel, onSettingsClick: () -> Unit, onClose: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable { onClose() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Color(0xFF09090B).copy(alpha = 0.85f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { /* absorb taps on panel */ }
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search or type URL...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White.copy(0.2f),
                        unfocusedBorderColor = Color.White.copy(0.05f),
                        focusedContainerColor = Color.White.copy(0.03f),
                        unfocusedContainerColor = Color.White.copy(0.03f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = {
                        viewModel.globalSearch(searchQuery)
                        onClose()
                    }),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color.White)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            SegmentedGridModeSelector(currentMode = state.gridMode, onModeSelected = { viewModel.setGridMode(it) })
            
            if (state.gridMode == GridMode.SINGLE) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Open Tabs",
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(state.tabs.size) { index ->
                        val tabUrl = state.tabs[index]
                        val isSelected = index == state.activeTabIndex
                        val displayTitle = try {
                            val uri = java.net.URI(tabUrl)
                            val host = uri.host ?: ""
                            val cleanHost = host.removePrefix("www.").ifEmpty { "New Tab" }
                            if (cleanHost.length > 15) cleanHost.take(13) + ".." else cleanHost
                        } catch (e: Exception) {
                            "New Tab"
                        }
                        
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF1E293B) else Color(0xFF1E293B).copy(alpha = 0.4f))
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.selectChromeTab(index)
                                    onClose()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = displayTitle,
                                color = if (isSelected) Color.White else Color.Gray,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                maxLines = 1,
                                modifier = Modifier.widthIn(max = 120.dp)
                            )
                            
                            IconButton(
                                onClick = { viewModel.closeChromeTab(index) },
                                modifier = Modifier.size(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close Tab",
                                    tint = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Gray,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                    
                    item {
                        IconButton(
                            onClick = { viewModel.newChromeTab() },
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "New Tab",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(icon = Icons.Outlined.Add, label = "New Tab", onClick = { viewModel.newTab() })
                QuickActionButton(icon = Icons.Outlined.Bookmarks, label = "Bookmarks", onClick = { })
                QuickActionButton(icon = Icons.Outlined.History, label = "History", onClick = { viewModel.toggleHistory() })
                QuickActionButton(icon = Icons.Outlined.Download, label = "Download", onClick = { })
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(
                    icon = if (state.isDesktopMode) Icons.Outlined.Monitor else Icons.Outlined.PhoneAndroid,
                    label = "Desktop",
                    onClick = { viewModel.toggleDesktopMode() },
                    tint = if (state.isDesktopMode) Color.Cyan else Color.White
                )
                QuickActionButton(
                    icon = Icons.Outlined.VisibilityOff,
                    label = "Incognito",
                    onClick = { viewModel.toggleIncognito() },
                    tint = if (state.isIncognito) Color.Cyan else Color.White
                )
                QuickActionButton(icon = Icons.Outlined.Refresh, label = "Refresh", onClick = { viewModel.loadUrl(0, state.urls[0]); onClose() })
                QuickActionButton(icon = Icons.AutoMirrored.Outlined.ExitToApp, label = "Exit", onClick = { android.os.Process.killProcess(android.os.Process.myPid()) }, tint = Color.Red)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun HistoryPanel(viewModel: BrowserViewModel, onClose: () -> Unit) {
    val historyList by viewModel.history.collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable { onClose() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .width(400.dp)
                .fillMaxHeight(0.8f)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF09090B).copy(alpha = 0.85f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(32.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { /* absorb */ }
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("History", color = Color.White, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(historyList.size) { index ->
                    val entry = historyList[index]
                    Column(modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.loadUrl(0, entry.url)
                        onClose()
                    }.padding(vertical = 8.dp)) {
                        Text(entry.title.ifEmpty { entry.url }, color = Color.White, maxLines = 1)
                        Text(entry.url, color = Color.Gray, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    HorizontalDivider(color = Color.DarkGray)
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, tint: Color = Color.White) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label="scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(80.dp)
            .height(80.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = tint, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String = "",
    onClick: () -> Unit,
    alpha: Float,
    offsetY: Float,
    isExpanded: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha; translationY = offsetY }
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.width(8.dp))
        }
        val rotation by animateFloatAsState(if (isExpanded) 90f else 0f, label = "chevronRotation")
        Icon(
            Icons.Filled.KeyboardArrowRight,
            contentDescription = "Toggle Section",
            tint = Color.Gray,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String, alpha: Float, offsetY: Float) {
    Text(
        text = title,
        color = Color.Gray,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .graphicsLayer { this.alpha = alpha; translationY = offsetY }
    )
}

@Composable
fun SettingsPanel(viewModel: BrowserViewModel, onClose: () -> Unit) {
    val state by viewModel.state.collectAsState()
    var expandedSection by remember { mutableStateOf<String?>(null) }
    
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    val offsetX by animateFloatAsState(
        targetValue = if (isVisible) 0f else 1000f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 300, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "PanelSlide"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12))
            .graphicsLayer { translationX = offsetX }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.statusBars.asPaddingValues())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Settings", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = { }) {
                    Icon(Icons.Outlined.HelpOutline, contentDescription = "Help", tint = Color.Gray)
                }
            }

            // Staggered list items
            val alphas = List(15) { index ->
                animateFloatAsState(
                    targetValue = if (isVisible) 1f else 0f,
                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 300, delayMillis = index * 40, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    label = "StaggeredAlpha$index"
                )
            }
            val offsets = List(15) { index ->
                animateFloatAsState(
                    targetValue = if (isVisible) 0f else 30f,
                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 300, delayMillis = index * 40, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    label = "StaggeredOffset$index"
                )
            }

            androidx.compose.foundation.rememberScrollState().let { scrollState ->
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).padding(vertical = 8.dp)) {
                    // Summary Dashboard Card (Ad-Blocker & Trackers Intercepted)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF1E293B).copy(alpha = 0.6f),
                                        Color(0xFF0F172A).copy(alpha = 0.8f)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = if (state.isAdBlockerEnabled) Color(0xFF38BDF8) else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SHIELD ENGINE STATUS",
                                        color = if (state.isAdBlockerEnabled) Color(0xFF38BDF8) else Color.Gray,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (state.isAdBlockerEnabled) "Ad-Blocker Active" else "Ad-Blocker Disabled",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Intercepting advertising networks, cookie popups & analytics trackers in real-time.",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                Text(
                                    text = "${state.blockedCount}",
                                    color = if (state.isAdBlockerEnabled) Color(0xFF38BDF8) else Color.Gray,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        fontSize = 36.sp
                                    )
                                )
                                Text(
                                    text = "Blocked",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingsSectionHeader("Basics", alphas[0].value, offsets[0].value)
                    
                    SettingsRow(
                        icon = Icons.Outlined.Search,
                        label = "Search engine",
                        value = if (state.searchEngine == SearchEngine.GOOGLE) "Google" else "Bing",
                        onClick = { expandedSection = if (expandedSection == "search") null else "search" },
                        alpha = alphas[1].value,
                        offsetY = offsets[1].value,
                        isExpanded = expandedSection == "search"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "search") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val engines = listOf(SearchEngine.GOOGLE to "Google", SearchEngine.BING to "Bing")
                            engines.forEach { (engine, name) ->
                                val isSel = state.searchEngine == engine
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSel) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { viewModel.setSearchEngine(engine) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name, color = if (isSel) Color.White else Color.Gray, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    SettingsRow(
                        icon = Icons.Outlined.AspectRatio,
                        label = "Screen width",
                        value = "${(state.viewportWidthPercent * 100).toInt()}%",
                        onClick = { expandedSection = if (expandedSection == "width") null else "width" },
                        alpha = alphas[2].value,
                        offsetY = offsets[2].value,
                        isExpanded = expandedSection == "width"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "width") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val widths = listOf(0.6f to "60%", 0.7f to "70%", 0.8f to "80%", 1.0f to "100%")
                            widths.forEach { (pct, label) ->
                                val isSel = kotlin.math.abs(state.viewportWidthPercent - pct) < 0.01f
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSel) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { viewModel.setViewportWidth(pct) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = if (isSel) Color.White else Color.Gray, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { 
                                this.alpha = alphas[3].value
                                translationY = offsets[3].value 
                            }
                            .clickable { viewModel.setAdBlockerEnabled(!state.isAdBlockerEnabled) }
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ad-Blocker", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                            Text("Block ads and analytics scripts", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = state.isAdBlockerEnabled,
                            onCheckedChange = { viewModel.setAdBlockerEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF1E293B),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color(0xFF0F172A)
                            )
                        )
                    }
                    
                    SettingsRow(
                        icon = Icons.Outlined.Lock,
                        label = "Privacy and security",
                        onClick = { expandedSection = if (expandedSection == "privacy") null else "privacy" },
                        alpha = alphas[4].value,
                        offsetY = offsets[4].value,
                        isExpanded = expandedSection == "privacy"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "privacy") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Incognito Mode", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    Text("Clears session data on exit", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = state.isIncognito,
                                    onCheckedChange = { viewModel.toggleIncognito() }
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Force Dark Mode", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    Text("Force a dark theme on loaded sites", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = state.isForceDarkModeEnabled,
                                    onCheckedChange = { viewModel.setForceDarkModeEnabled(it) }
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            var isCleared by remember { mutableStateOf(false) }
                            Button(
                                onClick = {
                                    viewModel.clearData()
                                    isCleared = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isCleared) Color(0xFF10B981) else Color(0xFFEF4444)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(if (isCleared) Icons.Filled.Check else Icons.Filled.Delete, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isCleared) "History & Cache Cleared!" else "Clear History & Cache", color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    SettingsSectionHeader("Advanced", alphas[5].value, offsets[5].value)

                    SettingsRow(
                        icon = Icons.Outlined.TextFields,
                        label = "Accessibility",
                        onClick = { expandedSection = if (expandedSection == "accessibility") null else "accessibility" },
                        alpha = alphas[6].value,
                        offsetY = offsets[6].value,
                        isExpanded = expandedSection == "accessibility"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "accessibility") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Text(text = "Unrestricted Zoom Level: ${(state.zoomLevel * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = { viewModel.setZoom(state.zoomLevel - 0.1f) },
                                    modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Zoom Out", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                Slider(
                                    value = state.zoomLevel,
                                    onValueChange = { viewModel.setZoom(it) },
                                    valueRange = 0.5f..2.0f,
                                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.setZoom(state.zoomLevel + 0.1f) },
                                    modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Zoom In", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    SettingsRow(
                        icon = Icons.Outlined.Monitor,
                        label = "Site settings",
                        onClick = { expandedSection = if (expandedSection == "sites") null else "sites" },
                        alpha = alphas[7].value,
                        offsetY = offsets[7].value,
                        isExpanded = expandedSection == "sites"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "sites") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Enable JavaScript", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    Text("Allow websites to run JS code", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = state.isJavascriptEnabled,
                                    onCheckedChange = { viewModel.setJavascriptEnabled(it) }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Enable Cookies", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    Text("Allow websites to save preferences", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = state.isCookiesEnabled,
                                    onCheckedChange = { viewModel.setCookiesEnabled(it) }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Desktop Site Mode", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    Text("Request desktop variant of sites", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = state.isDesktopMode,
                                    onCheckedChange = { viewModel.toggleDesktopMode() }
                                )
                            }
                        }
                    }

                    SettingsRow(
                        icon = Icons.Outlined.Language,
                        label = "Languages",
                        value = state.language,
                        onClick = { expandedSection = if (expandedSection == "languages") null else "languages" },
                        alpha = alphas[8].value,
                        offsetY = offsets[8].value,
                        isExpanded = expandedSection == "languages"
                    )
                    
                    AnimatedVisibility(visible = expandedSection == "languages") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(8.dp)
                        ) {
                            listOf("English", "Spanish", "French", "German").forEach { lang ->
                                val isSel = state.language == lang
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { viewModel.setLanguage(lang) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(lang, color = if (isSel) Color.White else Color.Gray, style = MaterialTheme.typography.bodyMedium)
                                    if (isSel) {
                                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.loadUrl(state.activeSlotIndex, "https://sharafatportfolio.vercel.app/")
                                onClose()
                            }
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "BUILD WITH SHARAFAT",
                            color = Color(0xFF38BDF8),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "https://sharafatportfolio.vercel.app",
                            color = Color.Gray.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
