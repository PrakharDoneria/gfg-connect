package com.example.ui.pulse

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.FeedFilter
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgAvatar
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgHashtagPill
import com.example.ui.feed.FeedViewModel
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PulseReelsScreen(
    viewModel: FeedViewModel,
    onOpenPost: (Long) -> Unit,
    onOpenUser: (String) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedPostIds.collectAsStateWithLifecycle()
    val posts = state.filteredPosts
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GfgCanvas),
    ) {
        when {
            state.isLoading && posts.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = GfgGreenMint, strokeWidth = 2.5.dp)
                        Text("Loading Pulse deck…", style = MaterialTheme.typography.bodyMedium, color = GfgTextSecondary)
                    }
                }
            }
            state.error != null && posts.isEmpty() -> {
                ErrorStateView(
                    title = "Unable to reach GeeksforGeeks",
                    message = state.error ?: "Check your connection and retry.",
                    onRetry = { viewModel.loadFeed(isRefresh = false) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            posts.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Rounded.LocalFireDepartment,
                    title = "No cards in this filter",
                    subtitle = "Switch filters above to keep swiping.",
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            else -> {
                val pagerState = rememberPagerState(pageCount = { posts.size })
                val flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.22f,
                )

                // Prefetch well before reaching the end of the deck (never loop on isLoadingMore flips)
                LaunchedEffect(pagerState.currentPage, posts.size) {
                    if (
                        pagerState.currentPage >= (posts.size - 6).coerceAtLeast(0) &&
                        state.hasMore &&
                        !state.isLoadingMore &&
                        state.loadMoreError == null
                    ) {
                        viewModel.loadMore()
                    }
                }

                val progressFraction by animateFloatAsState(
                    targetValue = if (posts.isEmpty()) 0f else ((pagerState.currentPage + 1).toFloat() / posts.size.toFloat()).coerceIn(0f, 1f),
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "pulse_progress",
                )

                VerticalPager(
                    state = pagerState,
                    flingBehavior = flingBehavior,
                    beyondViewportPageCount = 1,
                    key = { index -> posts.getOrNull(index)?.let { "reel_${it.id}_$index" } ?: "reel_idx_$index" },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .testTag("pulse_vertical_pager"),
                ) { page ->
                    val post = posts.getOrNull(page) ?: return@VerticalPager
                    // Drive transforms directly from pager offset for smooth 60/120fps gesture-locked motion.
                    // Keep translationY strictly 0f at rest (0f) and at adjacent page edges (±1f)
                    // so the next card can never peek over "Read full story", "Swipe", or "Share".
                    val signedOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                    val absOffset = signedOffset.absoluteValue
                    val isDragging = absOffset > 0.005f
                    val cardCornerDp = (absOffset * 24f).dp
                    val cardShape = RoundedCornerShape(cardCornerDp)
                    val outgoingLift = if (signedOffset > 0f) signedOffset * (1f - signedOffset) * 4f else 0f

                    ReelPostPage(
                        post = post,
                        index = page,
                        totalLoaded = posts.size,
                        isBookmarked = post.id in bookmarkedIds,
                        isLoadingMore = state.isLoadingMore && page >= (posts.lastIndex - 1).coerceAtLeast(0),
                        signedOffset = signedOffset,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f - absOffset)
                            .graphicsLayer {
                                val scale = lerp(1f, 0.92f, absOffset)
                                scaleX = scale
                                scaleY = scale
                                translationY = outgoingLift * size.height * 0.04f
                                rotationX = (signedOffset * -5f).coerceIn(-6f, 6f)
                                cameraDistance = 14f * density
                                alpha = lerp(1f, 0.55f, absOffset)
                                shape = cardShape
                                clip = isDragging
                            }
                            .then(
                                if (isDragging) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = GfgGreenMint.copy(alpha = (absOffset * 0.35f).coerceAtMost(0.35f)),
                                        shape = cardShape,
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        onOpenPost = { onOpenPost(post.id) },
                        onOpenUser = onOpenUser,
                        onToggleBookmark = {
                            val wasSaved = post.id in bookmarkedIds
                            viewModel.toggleBookmark(post)
                            Toast.makeText(
                                context,
                                if (wasSaved) "Removed from saved" else "Saved locally for offline reading",
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, "${post.title}\n${post.shareUrl}")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(intent, "Share GfG Post"))
                        },
                        onOpenMedia = {
                            if (post.imagesList.isNotEmpty()) {
                                onOpenMedia(post.imagesList, 0)
                            }
                        },
                    )
                }

                // Vertical swipe progress indicator along the right edge
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .width(3.dp)
                        .height(110.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(GfgBorderHairline.copy(alpha = 0.5f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(progressFraction)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(GfgGreenMint, GfgGreenPrimary)
                                )
                            ),
                    )
                }
            }
        }

        // Floating Top Overlay Bar with Official Logo + Filter Chips + About
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GfgCanvas.copy(alpha = 0.92f),
                            GfgCanvas.copy(alpha = 0.45f),
                            Color.Transparent,
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.CenterStart),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = GfgGreenMint,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Pulse",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GfgTextPrimary,
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.img_gfg_official_logo),
                    contentDescription = "GeeksforGeeks logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(26.dp)
                        .align(Alignment.Center),
                )

                IconButton(
                    onClick = onOpenAbout,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("pulse_about_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "About app",
                        tint = GfgTextPrimary,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FeedFilter.entries.forEach { filter ->
                    val selected = state.selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) GfgGreenPrimary else GfgSurfaceCard.copy(alpha = 0.78f)
                            )
                            .border(
                                1.dp,
                                if (selected) GfgGreenMint.copy(alpha = 0.5f) else GfgBorderHairline,
                                RoundedCornerShape(20.dp),
                            )
                            .clickable { viewModel.selectFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = if (selected) Color.White else GfgTextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReelPostPage(
    post: CommunityPost,
    index: Int,
    totalLoaded: Int,
    isBookmarked: Boolean,
    isLoadingMore: Boolean,
    signedOffset: Float,
    modifier: Modifier = Modifier,
    onOpenPost: () -> Unit,
    onOpenUser: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onOpenMedia: () -> Unit,
) {
    val absOffset = signedOffset.absoluteValue
    val coverUrl = remember(post.imagesList) { post.imagesList.firstOrNull()?.let { HtmlUtils.cleanUrl(it) } }
    val hashtags = remember(post.content) { HtmlUtils.extractHashtags(post.content).take(4) }
    val excerpt = remember(post.postExcerpt, post.content) {
        val raw = post.content.ifBlank { post.postExcerpt.orEmpty() }
        HtmlUtils.htmlToPlainText(raw).take(380)
    }
    val handle = post.authorHandle

    // Animated floating bounce for the swipe chevron hint
    val infiniteTransition = rememberInfiniteTransition(label = "swipe_hint")
    val swipeBounceY by infiniteTransition.animateFloat(
        initialValue = 2f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "swipe_bounce_y",
    )

    // Pop animation on bookmark toggle
    val bookmarkScale by animateFloatAsState(
        targetValue = if (isBookmarked) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bookmark_scale",
    )

    // Subtle varied dark emerald backdrop gradients when no cover image exists
    val gradientColors = remember(post.id) {
        when ((post.id % 4L).toInt()) {
            0 -> listOf(Color(0xFF0E291B), Color(0xFF0B1512), Color(0xFF070C0A))
            1 -> listOf(Color(0xFF0D2129), Color(0xFF0B1416), Color(0xFF080D0C))
            2 -> listOf(Color(0xFF152916), Color(0xFF0C1510), Color(0xFF070B09))
            else -> listOf(Color(0xFF112620), Color(0xFF0B1412), Color(0xFF070B0A))
        }
    }

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(gradientColors))
            .clickable { onOpenPost() },
    ) {
        // Cover media backdrop OR decorative emerald artwork with parallax motion
        if (!coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(coverUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .align(Alignment.Center)
                    .padding(bottom = 120.dp)
                    .graphicsLayer {
                        translationY = signedOffset * 56f
                        val mediaScale = 1f + (absOffset * 0.08f)
                        scaleX = mediaScale
                        scaleY = mediaScale
                    }
                    .clickable { onOpenMedia() },
                alpha = 0.86f,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to GfgCanvas.copy(alpha = 0.85f),
                                0.25f to Color.Transparent,
                                0.56f to GfgCanvas.copy(alpha = 0.78f),
                                1.0f to GfgCanvas.copy(alpha = 0.98f),
                            )
                        )
                    )
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_gfg_hero_banner_1798305474837),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = signedOffset * 44f
                        val bgScale = 1.04f + (absOffset * 0.06f)
                        scaleX = bgScale
                        scaleY = bgScale
                    },
                alpha = 0.26f,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                GfgCanvas.copy(alpha = 0.55f),
                                GfgCanvas.copy(alpha = 0.96f),
                            )
                        )
                    )
            )
        }

        // Right-side Reels Action Rail with staggered horizontal/vertical glide
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 36.dp)
                .graphicsLayer {
                    translationX = absOffset * 42f
                    translationY = signedOffset * -24f
                    alpha = lerp(1f, 0.2f, absOffset)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Author Avatar
            GfgAvatar(
                imageUrl = post.userDetails?.profileImg,
                name = post.authorName,
                size = 48.dp,
                isAnonymous = post.isUserAnonymous,
                onClick = if (handle != null) ({ onOpenUser(handle) }) else null,
            )

            ReelRailAction(
                icon = Icons.Outlined.FavoriteBorder,
                label = post.likeCount.toString(),
                contentDesc = "Likes",
                tint = GfgTextPrimary,
                onClick = onOpenPost,
            )

            ReelRailAction(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = post.commentCount.toString(),
                contentDesc = "Comments",
                tint = GfgTextPrimary,
                onClick = onOpenPost,
            )

            ReelRailAction(
                icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                label = if (isBookmarked) "Saved" else "Save",
                contentDesc = "Save locally",
                tint = if (isBookmarked) GfgGreenMint else GfgTextPrimary,
                iconModifier = Modifier.graphicsLayer {
                    scaleX = bookmarkScale
                    scaleY = bookmarkScale
                },
                onClick = onToggleBookmark,
            )

            if (!coverUrl.isNullOrBlank()) {
                ReelRailAction(
                    icon = Icons.Rounded.Fullscreen,
                    label = "Zoom",
                    contentDesc = "Open media full screen",
                    tint = GfgGreenMint,
                    onClick = onOpenMedia,
                )
            }

            ReelRailAction(
                icon = Icons.Outlined.Share,
                label = "Share",
                contentDesc = "Share post",
                tint = GfgTextPrimary,
                onClick = onShare,
            )
        }

        // Bottom Content Story Overlay with smooth opposite parallax
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 78.dp, bottom = 26.dp)
                .graphicsLayer {
                    translationY = signedOffset * -36f
                    alpha = lerp(1f, 0.18f, absOffset)
                },
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GfgBadge(
                    text = if (post.isInterviewExperience) "Interview Exp" else "Community",
                    containerColor = if (post.isInterviewExperience) GfgGreenTint else GfgHashtagBlueTint,
                    contentColor = if (post.isInterviewExperience) GfgGreenMint else GfgHashtagBlueLight,
                )
                Text(
                    text = "${index + 1} / $totalLoaded",
                    style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    color = GfgTextMuted,
                )
            }

            if (post.title.isNotBlank()) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 25.sp),
                    color = GfgTextPrimary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (excerpt.isNotBlank()) {
                Text(
                    text = excerpt,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = GfgTextSecondary,
                    maxLines = if (coverUrl != null) 4 else 8,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (hashtags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    hashtags.forEach { GfgHashtagPill(it) }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.then(
                    if (handle != null) Modifier.clickable { onOpenUser(handle) } else Modifier
                ),
            ) {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GfgTextPrimary,
                    maxLines = 1,
                )
                val date = HtmlUtils.formatRelativeDate(post.displayDate)
                if (date.isNotBlank()) {
                    Text("• $date", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                }
            }

            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GfgGreenPrimary)
                        .clickable { onOpenPost() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Read full story", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (isLoadingMore) {
                    CircularProgressIndicator(
                        color = GfgGreenMint,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = null,
                            tint = GfgGreenMint.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { translationY = swipeBounceY },
                        )
                        Text("Swipe", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelRailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    contentDesc: String,
    tint: Color,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(GfgSurfaceCard.copy(alpha = 0.72f))
                .border(1.dp, GfgBorderHairline.copy(alpha = 0.8f), CircleShape),
        ) {
            Icon(
                icon,
                contentDescription = contentDesc,
                tint = tint,
                modifier = Modifier.size(22.dp).then(iconModifier),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
            color = GfgTextPrimary,
        )
    }
}
