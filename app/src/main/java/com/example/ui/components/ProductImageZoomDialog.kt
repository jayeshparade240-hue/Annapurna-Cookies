package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Locale

private const val MIN_ZOOM_SCALE = 1f
private const val MAX_ZOOM_SCALE = 4f
private const val DOUBLE_TAP_ZOOM_SCALE = 2.5f
private const val BUTTON_ZOOM_STEP = 0.5f

@Composable
fun ProductImageZoomDialog(
    productName: String,
    images: List<String>,
    initialPage: Int = 0,
    onDismiss: () -> Unit
) {
    if (images.isEmpty()) return

    val safeInitialPage = initialPage.coerceIn(0, images.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitialPage, pageCount = { images.size })

    var scale by remember { mutableFloatStateOf(MIN_ZOOM_SCALE) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = 150),
        label = "product_zoom_scale"
    )

    // Reset zoom & pan cleanly when user swipes to another item image
    LaunchedEffect(pagerState.currentPage) {
        scale = MIN_ZOOM_SCALE
        offsetX = 0f
        offsetY = 0f
    }

    fun applyZoom(targetScale: Float) {
        val clampedScale = targetScale.coerceIn(MIN_ZOOM_SCALE, MAX_ZOOM_SCALE)
        scale = clampedScale
        if (clampedScale <= 1.01f) {
            scale = MIN_ZOOM_SCALE
            offsetX = 0f
            offsetY = 0f
        } else {
            val maxX = (containerSize.width * (clampedScale - 1f)) / 2f
            val maxY = (containerSize.height * (clampedScale - 1f)) / 2f
            offsetX = offsetX.coerceIn(-maxX, maxX)
            offsetY = offsetY.coerceIn(-maxY, maxY)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF51B1410))
                .testTag("zoom_dialog_container")
        ) {
            // Swipeable & Zoomable Item Image Canvas
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = scale <= 1.02f && images.size > 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val isCurrentPage = page == pagerState.currentPage
                val pageScale = if (isCurrentPage) animatedScale else MIN_ZOOM_SCALE
                val pageOffsetX = if (isCurrentPage) offsetX else 0f
                val pageOffsetY = if (isCurrentPage) offsetY else 0f

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { containerSize = it }
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.05f) {
                                        applyZoom(MIN_ZOOM_SCALE)
                                    } else {
                                        applyZoom(DOUBLE_TAP_ZOOM_SCALE)
                                    }
                                }
                            )
                        }
                        .pointerInput(page) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                do {
                                    val event = awaitPointerEvent()
                                    val pressedCount = event.changes.count { it.pressed }
                                    if (pressedCount >= 2 || scale > 1.02f) {
                                        val zoomChange = event.calculateZoom()
                                        val panChange = event.calculatePan()
                                        val nextScale = (scale * zoomChange).coerceIn(MIN_ZOOM_SCALE, MAX_ZOOM_SCALE)
                                        if (nextScale <= 1.01f) {
                                            scale = MIN_ZOOM_SCALE
                                            offsetX = 0f
                                            offsetY = 0f
                                        } else {
                                            val maxX = (containerSize.width * (nextScale - 1f)) / 2f
                                            val maxY = (containerSize.height * (nextScale - 1f)) / 2f
                                            scale = nextScale
                                            offsetX = (offsetX + panChange.x).coerceIn(-maxX, maxX)
                                            offsetY = (offsetY + panChange.y).coerceIn(-maxY, maxY)
                                        }
                                        event.changes.forEach { change ->
                                            if (change.positionChanged()) {
                                                change.consume()
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    CarePointAsyncImage(
                        imageUrl = images[page],
                        contentDescription = "$productName zoomed image ${page + 1}",
                        contentScale = ContentScale.Fit,
                        allowDownsampling = false,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 88.dp)
                            .graphicsLayer {
                                scaleX = pageScale
                                scaleY = pageScale
                                translationX = pageOffsetX
                                translationY = pageOffsetY
                            }
                            .let { mod ->
                                if (isCurrentPage) mod.testTag("zoomable_item_image") else mod
                            }
                    )
                }
            }

            // Top Header Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = productName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (images.size > 1) {
                            "Image ${pagerState.currentPage + 1} of ${images.size} • Pinch or double-tap to zoom"
                        } else {
                            "Pinch, double-tap, or use controls to zoom"
                        },
                        color = Color(0xFFEADFD4),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .testTag("zoom_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close zoom view",
                        tint = Color.White
                    )
                }
            }

            // Bottom Zoom Controls (+ / Reset / -)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(Color(0xCC2E1D15))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(9999.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { applyZoom(scale - BUTTON_ZOOM_STEP) },
                    enabled = scale > MIN_ZOOM_SCALE + 0.01f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("zoom_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomOut,
                        contentDescription = "Zoom out",
                        tint = if (scale > MIN_ZOOM_SCALE + 0.01f) Color.White else Color(0xFF8C7A70)
                    )
                }

                TextButton(
                    onClick = { applyZoom(MIN_ZOOM_SCALE) },
                    modifier = Modifier.testTag("zoom_reset_button")
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1fx", scale),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { applyZoom(scale + BUTTON_ZOOM_STEP) },
                    enabled = scale < MAX_ZOOM_SCALE - 0.01f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("zoom_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom in",
                        tint = if (scale < MAX_ZOOM_SCALE - 0.01f) Color.White else Color(0xFF8C7A70)
                    )
                }
            }
        }
    }
}
