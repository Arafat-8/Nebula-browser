package com.example

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun FloatingBubble(
    onQuickActionTap: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onRefresh: () -> Unit,
    onLongPress: () -> Unit,
    isMenuOpen: Boolean
) {
    if (isMenuOpen) return
    
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    
    val bubbleWidth = 180.dp
    val bubbleHeight = 56.dp
    val bubbleWidthPx = with(density) { bubbleWidth.toPx() }
    val bubbleHeightPx = with(density) { bubbleHeight.toPx() }
    
    var offset by remember { mutableStateOf(Offset(screenWidthPx - bubbleWidthPx - 32f, 32f)) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
 
    LaunchedEffect(screenWidthPx, screenHeightPx) {
        // Snap to top-right sector on bounds change
        offset = Offset(screenWidthPx - bubbleWidthPx - 32f, 32f)
    }
 
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlphaMultiplier by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
 
    Box(
        modifier = Modifier
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .size(width = bubbleWidth, height = bubbleHeight)
            .drawBehind {
                val r = size.height / 2f
                val glowColor = Color.White
                // Layer 1: Core glow
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.18f * glowAlphaMultiplier),
                    topLeft = Offset(-1.5f.dp.toPx(), -1.5f.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width + 3.dp.toPx(), size.height + 3.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + 1.5f.dp.toPx(), r + 1.5f.dp.toPx()),
                    style = Stroke(width = 1.5f.dp.toPx())
                )
                // Layer 2: Medium glow
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.10f * glowAlphaMultiplier),
                    topLeft = Offset(-4.dp.toPx(), -4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + 4.dp.toPx(), r + 4.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx())
                )
                // Layer 3: Soft outer glow
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.05f * glowAlphaMultiplier),
                    topLeft = Offset(-8.dp.toPx(), -8.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width + 16.dp.toPx(), size.height + 16.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + 8.dp.toPx(), r + 8.dp.toPx()),
                    style = Stroke(width = 8.dp.toPx())
                )
            }
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.2.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { lastTapTime = System.currentTimeMillis() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        var newX = offset.x + dragAmount.x
                        var newY = offset.y + dragAmount.y
                        newX = newX.coerceIn(0f, screenWidthPx - bubbleWidthPx)
                        newY = newY.coerceIn(0f, screenHeightPx - bubbleHeightPx)
                        offset = Offset(newX, newY)
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.IconButton(onClick = onSwipeLeft, modifier = Modifier.size(38.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            androidx.compose.material3.IconButton(onClick = onSwipeRight, modifier = Modifier.size(38.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            androidx.compose.material3.IconButton(onClick = onRefresh, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onQuickActionTap() },
                            onLongPress = { onLongPress() }
                        )
                    }
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}
