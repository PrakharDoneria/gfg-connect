package com.example.ui.feed

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.FeedFilter
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgCenterTopBar
import com.example.ui.components.PostCardSkeleton
import com.example.ui.components.PostFeedCard
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FeedViewModel,
    onOpenPost: (Long) -> Unit,
    onOpenUser: (String) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedPostIds.collectAsStateWithLifecycle()
    val counts by viewModel.filteredCountByTab.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            // Start fetching well before the user reaches the end.
            total > 0 && lastVisible >= (total - 8).coerceAtLeast(0)
        }
    }

    LaunchedEffect(shouldLoadMore, state.filteredPosts.size) {
        if (shouldLoadMore && state.hasMore && !state.isLoadingMore && !state.isLoading && state.loadMoreError == null) {
            viewModel.loadMore()
        }
    }

    Column(modifier = modifier.fillMaxSize().background(GfgCanvas)) {
        GfgCenterTopBar(
            leadingLabel = "Feed",
            onOpenAbout = onOpenAbout,
            aboutTestTag = "feed_about_button",
        )
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(GfgCanvas),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("feed_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "hero") {
                        FeedHeroHeader(
                            totalPosts = state.allPosts.size,
                            totalAvailable = state.totalAvailableCount,
                        )
                    }

                item(key = "filters") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(FeedFilter.entries, key = { it.name }) { filter ->
                            val selected = state.selectedFilter == filter
                            val count = counts[filter] ?: 0
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) GfgGreenPrimary else GfgSurfaceCard)
                                    .border(
                                        1.dp,
                                        if (selected) GfgGreenMint.copy(alpha = 0.4f) else GfgBorderHairline,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { viewModel.selectFilter(filter) }
                                    .testTag("feed_filter_${filter.name.lowercase()}")
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else GfgTextSecondary,
                                )
                                if (count > 0) {
                                    Text(
                                        text = count.toString(),
                                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                                        color = if (selected) Color.White.copy(alpha = 0.85f) else GfgGreenMint,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (selected) Color.Black.copy(alpha = 0.2f) else GfgGreenTint)
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                when {
                    state.isLoading -> {
                        items(4, key = { "skeleton_$it" }) {
                            PostCardSkeleton()
                        }
                    }
                    state.error != null && state.allPosts.isEmpty() -> {
                        item(key = "error") {
                            ErrorStateView(
                                title = "Unable to reach GeeksforGeeks",
                                message = state.error ?: "Please check your connection and try again.",
                                onRetry = { viewModel.loadFeed(isRefresh = false) },
                            )
                        }
                    }
                    state.filteredPosts.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.Rounded.Forum,
                                title = "No posts in this category",
                                subtitle = "Try loading more posts or switching filter tabs.",
                                actionLabel = if (state.hasMore) "Load more posts" else null,
                                onAction = if (state.hasMore) ({ viewModel.loadMore() }) else null,
                            )
                        }
                    }
                    else -> {
                        items(state.filteredPosts, key = { it.id }) { post ->
                            PostFeedCard(
                                post = post,
                                isBookmarked = post.id in bookmarkedIds,
                                onOpenPost = { onOpenPost(post.id) },
                                onOpenUser = onOpenUser,
                                onOpenMedia = onOpenMedia,
                                onToggleBookmark = {
                                    val wasSaved = post.id in bookmarkedIds
                                    viewModel.toggleBookmark(post)
                                    Toast.makeText(
                                        context,
                                        if (wasSaved) "Removed from saved" else "Saved locally for offline reading",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            color = GfgGreenMint,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(
                                            text = "Loading more posts…",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GfgTextSecondary,
                                        )
                                    }
                                }
                            }
                        } else if (state.hasMore) {
                            item(key = "load_more_button") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    state.loadMoreError?.let { msg ->
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                    Button(
                                        onClick = { viewModel.loadMore(isManualRetry = true) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GfgSurfaceElevated,
                                            contentColor = GfgGreenMint,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("feed_load_more_button"),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(if (state.loadMoreError != null) "Retry loading posts" else "Load more posts")
                                    }
                                }
                            }
                        } else if (!state.hasMore && state.filteredPosts.isNotEmpty()) {
                            item(key = "end_of_feed") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "You're all caught up",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GfgTextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
    }
}

@Composable
private fun FeedHeroHeader(
    totalPosts: Int,
    totalAvailable: Int,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(98.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(18.dp))
            .background(GfgSurfaceCard),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_gfg_hero_banner_1798305474837),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.7f,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            GfgCanvas.copy(alpha = 0.94f),
                            GfgCanvas.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Community & Interviews",
                style = MaterialTheme.typography.titleLarge,
                color = GfgTextPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Curated stories, prep tips & real experiences",
                style = MaterialTheme.typography.bodySmall,
                color = GfgTextSecondary,
            )
            if (totalPosts > 0) {
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GfgGreenMint)
                    )
                    val countLabel = if (totalAvailable > totalPosts) {
                        "$totalPosts quality posts • ${totalAvailable}+ total"
                    } else {
                        "$totalPosts quality posts loaded"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = GfgGreenMint,
                    )
                }
            }
        }
    }
}
