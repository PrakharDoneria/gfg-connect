package com.example.ui.media

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils
import com.example.util.MediaSaver
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaViewerScreen(
    urls: List<String>,
    initialIndex: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cleanUrls = remember(urls) { urls.mapNotNull { HtmlUtils.cleanUrl(it) } }
    if (cleanUrls.isEmpty()) {
        onBack()
        return
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, cleanUrls.lastIndex),
        pageCount = { cleanUrls.size },
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }

    // Per-page zoom state controlled from both gestures and toolbar buttons
    var currentScale by remember(pagerState.currentPage) { mutableFloatStateOf(1f) }
    var currentOffset by remember(pagerState.currentPage) { mutableStateOf(Offset.Zero) }

    val activeUrl = cleanUrls[pagerState.currentPage]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = currentScale <= 1.02f,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val pageUrl = cleanUrls[page]
            var scale by remember(page) { mutableFloatStateOf(1f) }
            var offset by remember(page) { mutableStateOf(Offset.Zero) }

            val activeScale = if (page == pagerState.currentPage) currentScale else scale
            val activeOffset = if (page == pagerState.currentPage) currentOffset else offset

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(page) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (currentScale > 1.2f) {
                                    currentScale = 1f
                                    currentOffset = Offset.Zero
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    currentScale = 2.5f
                                    scale = 2.5f
                                }
                            }
                        )
                    }
                    .pointerInput(page) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (currentScale * zoom).coerceIn(1f, 5f)
                            currentScale = newScale
                            scale = newScale
                            if (newScale > 1f) {
                                val next = currentOffset + pan
                                val maxOffset = (newScale - 1f) * 650f
                                val clamped = Offset(
                                    x = next.x.coerceIn(-maxOffset, maxOffset),
                                    y = next.y.coerceIn(-maxOffset, maxOffset),
                                )
                                currentOffset = clamped
                                offset = clamped
                            } else {
                                currentOffset = Offset.Zero
                                offset = Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(pageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Full screen media ${page + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = activeScale
                            scaleY = activeScale
                            translationX = activeOffset.x
                            translationY = activeOffset.y
                        },
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GfgGreenMint, strokeWidth = 2.5.dp)
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Could not load image",
                                color = GfgTextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    },
                )
            }
        }

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GfgSurfaceCard.copy(alpha = 0.85f))
                    .border(1.dp, GfgBorderHairline, CircleShape)
                    .testTag("media_close_button"),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close media viewer", tint = GfgTextPrimary)
            }

            if (cleanUrls.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${cleanUrls.size}",
                    style = TabularNumberStyle.copy(fontSize = 13.sp),
                    color = GfgTextPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GfgSurfaceCard.copy(alpha = 0.85f))
                        .border(1.dp, GfgBorderHairline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, activeUrl)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(intent, "Share media link"))
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GfgSurfaceCard.copy(alpha = 0.85f))
                        .border(1.dp, GfgBorderHairline, CircleShape)
                        .testTag("media_share_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share image link", tint = GfgTextPrimary)
                }

                IconButton(
                    enabled = !isDownloading,
                    onClick = {
                        isDownloading = true
                        scope.launch {
                            MediaSaver.downloadImageToGallery(context, activeUrl)
                                .onSuccess { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                                .onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        "Download failed: ${err.localizedMessage ?: "error"}",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            isDownloading = false
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GfgGreenPrimary)
                        .testTag("media_download_button"),
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = "Download image", tint = Color.White)
                    }
                }
            }
        }

        // Bottom Zoom Control Pill
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(GfgSurfaceCard.copy(alpha = 0.9f))
                .border(1.dp, GfgBorderHairline, RoundedCornerShape(28.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val next = (currentScale - 0.5f).coerceAtLeast(1f)
                    currentScale = next
                    if (next == 1f) currentOffset = Offset.Zero
                },
                modifier = Modifier.testTag("media_zoom_out"),
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = GfgTextPrimary)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${(currentScale * 100).toInt()}%",
                style = TabularNumberStyle.copy(fontSize = 13.sp),
                color = GfgGreenMint,
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = { currentScale = (currentScale + 0.5f).coerceAtMost(5f) },
                modifier = Modifier.testTag("media_zoom_in"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = GfgTextPrimary)
            }
        }
    }
}
