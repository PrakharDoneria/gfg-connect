package com.example.ui.profile

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.BookmarkMentor
import com.example.data.model.BookmarkPost
import com.example.data.model.SolvedProblem
import com.example.data.model.UserArticle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgAvatar
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgCard
import com.example.ui.components.GfgLanguagePill
import com.example.ui.components.PostCardSkeleton
import com.example.ui.components.PostFeedCard
import com.example.ui.components.ShimmerBox
import com.example.ui.components.SubmissionHeatmapCard
import com.example.ui.theme.DiffBasic
import com.example.ui.theme.DiffEasy
import com.example.ui.theme.DiffHard
import com.example.ui.theme.DiffMedium
import com.example.ui.theme.DiffSchool
import com.example.ui.theme.GfgAmberTint
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenBright
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgStarAmber
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileActivityContent(
    viewModel: UserProfileViewModel,
    isOwnProfile: Boolean,
    onEditHandle: (() -> Unit)?,
    onOpenPost: (Long) -> Unit,
    onOpenMentor: (String) -> Unit,
    onOpenUser: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenMedia: ((List<String>, Int) -> Unit)? = null,
    onOpenAbout: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarkedPostIds by viewModel.bookmarkedPostIds.collectAsStateWithLifecycle()
    val bookmarkedPosts by viewModel.bookmarkedPosts.collectAsStateWithLifecycle()
    val bookmarkedMentors by viewModel.bookmarkedMentors.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val tabs = remember(isOwnProfile) {
        if (isOwnProfile) listOf("Posts", "Articles", "Practice", "Saved")
        else listOf("Posts", "Articles", "Practice")
    }
    var selectedTab by remember { mutableIntStateOf(0) }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = modifier
            .fillMaxSize()
            .background(GfgCanvas),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("profile_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Profile Header Card
                item(key = "header") {
                    ProfileHeaderCard(
                        state = state,
                        isOwnProfile = isOwnProfile,
                        onEditHandle = onEditHandle,
                        onOpenAbout = onOpenAbout,
                    )
                }

                // Segmented Tabs
                item(key = "tabs") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GfgSurfaceCard)
                            .border(1.dp, GfgBorderHairline, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) GfgGreenPrimary else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .testTag("profile_tab_${label.lowercase()}")
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (active) Color.White else GfgTextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                when (tabs.getOrNull(selectedTab)) {
                    "Posts" -> {
                        when {
                            state.isLoadingPosts -> {
                                items(3, key = { "p_skel_$it" }) { PostCardSkeleton() }
                            }
                            state.postsError != null && state.posts.isEmpty() -> {
                                item(key = "p_err") {
                                    ErrorStateView(
                                        title = "Couldn't load posts",
                                        message = state.postsError ?: "",
                                        onRetry = { viewModel.refresh() },
                                    )
                                }
                            }
                            state.posts.isEmpty() -> {
                                item(key = "p_empty") {
                                    EmptyStateView(
                                        icon = Icons.Outlined.Forum,
                                        title = "No community posts yet",
                                        subtitle = "No public community posts were found for @${state.handle}.",
                                    )
                                }
                            }
                            else -> {
                                items(state.posts, key = { "upost_${it.id}" }) { post ->
                                    PostFeedCard(
                                        post = post,
                                        isBookmarked = post.id in bookmarkedPostIds,
                                        onOpenPost = { onOpenPost(post.id) },
                                        onOpenUser = if (isOwnProfile) onOpenUser else null,
                                        onOpenMedia = onOpenMedia,
                                        onToggleBookmark = { viewModel.toggleBookmarkPost(post) },
                                    )
                                }
                                if (state.postsNextPage != null) {
                                    item(key = "load_more_posts") {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (state.isLoadingMorePosts) {
                                                CircularProgressIndicator(
                                                    color = GfgGreenMint,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(24.dp),
                                                )
                                            } else {
                                                Button(
                                                    onClick = { viewModel.loadMorePosts() },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = GfgSurfaceElevated,
                                                        contentColor = GfgGreenMint,
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                ) {
                                                    Text("Load more posts")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Articles" -> {
                        when {
                            state.isLoadingArticles -> {
                                items(3, key = { "a_skel_$it" }) {
                                    GfgCard {
                                        ShimmerBox(Modifier.fillMaxWidth(0.85f).height(16.dp))
                                        Spacer(Modifier.height(8.dp))
                                        ShimmerBox(Modifier.fillMaxWidth(0.4f).height(12.dp))
                                    }
                                }
                            }
                            state.articlesError != null && state.articles.isEmpty() -> {
                                item(key = "a_err") {
                                    ErrorStateView(
                                        title = "Couldn't load articles",
                                        message = state.articlesError ?: "",
                                        onRetry = { viewModel.refresh() },
                                    )
                                }
                            }
                            state.articles.isEmpty() -> {
                                item(key = "a_empty") {
                                    EmptyStateView(
                                        icon = Icons.Outlined.Article,
                                        title = "No published articles",
                                        subtitle = "@${state.handle} hasn't published any GeeksforGeeks articles yet.",
                                    )
                                }
                            }
                            else -> {
                                item(key = "a_count") {
                                    Text(
                                        text = "${state.articlesTotalCount} published article${if (state.articlesTotalCount == 1) "" else "s"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GfgGreenMint,
                                    )
                                }
                                items(state.articles, key = { "art_${it.postId}" }) { article ->
                                    ArticleCard(
                                        article = article,
                                        onOpen = {
                                            val url = HtmlUtils.cleanUrl(article.url) ?: return@ArticleCard
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    "Practice" -> {
                        // Heatmap (API #7)
                        item(key = "heatmap") {
                            SubmissionHeatmapCard(
                                heatmap = state.heatmap,
                                selectedYear = state.selectedYear,
                                selectedMonth = state.selectedMonth,
                                availableYears = state.availableYears,
                                isLoading = state.isLoadingHeatmap,
                                onYearSelected = { viewModel.selectYear(it) },
                                onMonthSelected = { viewModel.selectMonth(it) },
                            )
                        }

                        // Solved Problems Summary (API #6)
                        when {
                            state.isLoadingProblems -> {
                                item(key = "prob_skel") {
                                    GfgCard {
                                        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(16.dp))
                                        Spacer(Modifier.height(10.dp))
                                        ShimmerBox(Modifier.fillMaxWidth().height(54.dp), 10.dp)
                                    }
                                }
                            }
                            state.problemsError != null -> {
                                item(key = "prob_err") {
                                    ErrorStateView(
                                        title = "Couldn't load practice stats",
                                        message = state.problemsError ?: "",
                                        onRetry = { viewModel.refresh() },
                                    )
                                }
                            }
                            state.solvedSummary == null || state.solvedSummary!!.totalSolved == 0 -> {
                                item(key = "prob_empty") {
                                    EmptyStateView(
                                        icon = Icons.Outlined.Code,
                                        title = "No solved problems found",
                                        subtitle = "This profile has no public Practice submissions yet.",
                                    )
                                }
                            }
                            else -> {
                                val summary = state.solvedSummary!!
                                item(key = "diff_breakdown") {
                                    GfgCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text("Difficulty Breakdown", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                            Text(
                                                text = "${summary.totalSolved} solved",
                                                style = TabularNumberStyle.copy(fontSize = 14.sp),
                                                color = GfgGreenMint,
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            summary.countsByDifficulty.forEach { (diff, count) ->
                                                val ratio = (count.toFloat() / summary.totalSolved.coerceAtLeast(1)).coerceIn(0.03f, 1f)
                                                val color = difficultyColor(diff)
                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                    ) {
                                                        Text(diff, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = color)
                                                        Text(
                                                            text = count.toString(),
                                                            style = TabularNumberStyle.copy(fontSize = 12.sp),
                                                            color = GfgTextPrimary,
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(7.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(GfgSurfaceElevated),
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth(ratio)
                                                                .height(7.dp)
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(color),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (summary.countsByLanguage.isNotEmpty()) {
                                            Spacer(Modifier.height(14.dp))
                                            Text("Top Languages", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                                            Spacer(Modifier.height(6.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                summary.countsByLanguage.take(6).forEach { (lang, count) ->
                                                    GfgLanguagePill(lang = "$lang ($count)")
                                                }
                                            }
                                        }
                                    }
                                }

                                // Difficulty filter chips
                                item(key = "prob_filters") {
                                    val filterKeys = listOf("All") + summary.countsByDifficulty.keys.toList()
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        filterKeys.forEach { key ->
                                            val active = state.selectedDifficultyFilter == key
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (active) GfgGreenPrimary else GfgSurfaceElevated)
                                                    .border(1.dp, if (active) GfgGreenMint.copy(alpha = 0.4f) else GfgBorderHairline, RoundedCornerShape(10.dp))
                                                    .clickable { viewModel.selectDifficultyFilter(key) }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                            ) {
                                                Text(
                                                    text = key,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                    color = if (active) Color.White else GfgTextSecondary,
                                                )
                                            }
                                        }
                                    }
                                }

                                val shownProblems = if (state.selectedDifficultyFilter == "All") {
                                    summary.problems
                                } else {
                                    summary.problems.filter { it.difficulty == state.selectedDifficultyFilter }
                                }
                                items(shownProblems, key = { "prob_${it.difficulty}_${it.id}" }) { problem ->
                                    SolvedProblemCard(
                                        problem = problem,
                                        onOpen = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, problem.problemUrl.toUri()))
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    "Saved" -> {
                        if (bookmarkedPosts.isEmpty() && bookmarkedMentors.isEmpty()) {
                            item(key = "saved_empty") {
                                EmptyStateView(
                                    icon = Icons.Outlined.BookmarkBorder,
                                    title = "No saved items yet",
                                    subtitle = "Bookmark posts or mentors while exploring to keep them handy here.",
                                )
                            }
                        } else {
                            if (bookmarkedMentors.isNotEmpty()) {
                                item(key = "saved_mentors_hdr") {
                                    Text("Saved Mentors (${bookmarkedMentors.size})", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                }
                                items(bookmarkedMentors, key = { "bm_${it.handle}" }) { bm ->
                                    SavedMentorCard(
                                        mentor = bm,
                                        onOpen = { onOpenMentor(bm.handle) },
                                        onRemove = { viewModel.removeBookmarkedMentor(bm) },
                                    )
                                }
                            }
                            if (bookmarkedPosts.isNotEmpty()) {
                                item(key = "saved_posts_hdr") {
                                    Text("Saved Posts (${bookmarkedPosts.size})", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                }
                                items(bookmarkedPosts, key = { "bp_${it.id}" }) { bp ->
                                    SavedPostCard(
                                        post = bp,
                                        onOpen = {
                                            viewModel.cacheBookmarkPost(bp)
                                            onOpenPost(bp.id)
                                        },
                                        onRemove = { viewModel.removeBookmarkedPost(bp) },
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

@Composable
private fun ProfileHeaderCard(
    state: UserProfileUiState,
    isOwnProfile: Boolean,
    onEditHandle: (() -> Unit)?,
    onOpenAbout: (() -> Unit)?,
) {
    val header = state.profileHeader
    val displayName = header?.name?.ifBlank { state.handle } ?: state.handle.ifBlank { "GfG User" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GfgSurfaceCard)
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(18.dp)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_gfg_hero_banner_1798305474837),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            alpha = 0.55f,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, GfgSurfaceCard.copy(alpha = 0.95f))
                    )
                ),
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                GfgAvatar(
                    imageUrl = header?.profileImg,
                    name = displayName,
                    size = 64.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GfgTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "@${state.handle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GfgGreenMint,
                    )
                }
                if (isOwnProfile) {
                    Row {
                        if (onEditHandle != null) {
                            IconButton(
                                onClick = onEditHandle,
                                modifier = Modifier.testTag("edit_handle_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Change GfG handle",
                                    tint = GfgGreenMint,
                                )
                            }
                        }
                        if (onOpenAbout != null) {
                            IconButton(
                                onClick = onOpenAbout,
                                modifier = Modifier.testTag("profile_about_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "About GfG Connect",
                                    tint = GfgTextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            if (!header?.userHeadline.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = header!!.userHeadline!!,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = GfgTextPrimary,
                )
            }
            if (!header?.bioSnippet.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = HtmlUtils.htmlToPlainText(header!!.bioSnippet!!),
                    style = MaterialTheme.typography.bodySmall,
                    color = GfgTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileStatChip("POSTS", state.postsTotalCount.toString(), Modifier.weight(1f))
                ProfileStatChip("ARTICLES", state.articlesTotalCount.toString(), Modifier.weight(1f))
                ProfileStatChip("SOLVED", (state.solvedSummary?.totalSolved ?: 0).toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(GfgSurfaceElevated)
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = TabularNumberStyle.copy(fontSize = 17.sp), color = GfgGreenMint)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GfgTextMuted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArticleCard(article: UserArticle, onOpen: () -> Unit) {
    GfgCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = GfgTextPrimary,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open article",
                tint = GfgGreenMint,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!article.lastUpdatedAt.isNullOrBlank()) {
                Text(article.lastUpdatedAt.take(10), style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(14.dp))
                Text(article.viewCount.toString(), style = TabularNumberStyle.copy(fontSize = 11.sp), color = GfgTextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(14.dp))
                Text(article.likeCount.toString(), style = TabularNumberStyle.copy(fontSize = 11.sp), color = GfgTextSecondary)
            }
        }
        if (article.articleTags.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                article.articleTags.take(4).forEach { tag ->
                    GfgBadge(
                        text = tag.tagName,
                        containerColor = GfgHashtagBlueTint,
                        contentColor = GfgHashtagBlueLight,
                    )
                }
            }
        }
    }
}

@Composable
private fun SolvedProblemCard(problem: SolvedProblem, onOpen: () -> Unit) {
    val diffColor = difficultyColor(problem.difficulty)
    GfgCard(onClick = onOpen, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = problem.pname,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GfgTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = problem.difficulty,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = diffColor,
                    )
                    GfgLanguagePill(lang = problem.lang)
                    if (problem.userSubtime.isNotBlank()) {
                        Text(
                            text = problem.userSubtime.take(10),
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgTextMuted,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open problem",
                tint = GfgTextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SavedMentorCard(
    mentor: BookmarkMentor,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    GfgCard(onClick = onOpen, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GfgAvatar(imageUrl = mentor.profileImageUrl, name = mentor.name, size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(mentor.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GfgTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (mentor.isVerified) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = GfgGreenBright, modifier = Modifier.size(14.dp))
                    }
                }
                Text(mentor.headline.ifBlank { "@${mentor.handle}" }, style = MaterialTheme.typography.bodySmall, color = GfgTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (mentor.rating != null && mentor.rating > 0.0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(GfgAmberTint).padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = GfgStarAmber, modifier = Modifier.size(11.dp))
                            Text(String.format(java.util.Locale.US, "%.1f", mentor.rating), style = TabularNumberStyle.copy(fontSize = 10.sp), color = GfgStarAmber)
                        }
                    }
                    Text(mentor.priceDisplay, style = TabularNumberStyle.copy(fontSize = 11.sp), color = GfgGreenMint)
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.Bookmark, contentDescription = "Remove saved mentor", tint = GfgGreenMint)
            }
        }
    }
}

@Composable
private fun SavedPostCard(
    post: BookmarkPost,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    GfgCard(onClick = onOpen, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                GfgBadge(
                    text = if (post.isInterview) "Interview Exp" else "Community",
                    containerColor = if (post.isInterview) GfgGreenTint else GfgHashtagBlueTint,
                    contentColor = if (post.isInterview) GfgGreenMint else GfgHashtagBlueLight,
                )
                Spacer(Modifier.height(6.dp))
                Text(post.title.ifBlank { "Community post" }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GfgTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${post.authorName} • ${HtmlUtils.formatRelativeDate(post.publishedAt)}", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.Bookmark, contentDescription = "Remove saved post", tint = GfgGreenMint)
            }
        }
    }
}

private fun difficultyColor(diff: String): Color = when (diff.lowercase()) {
    "school" -> DiffSchool
    "basic" -> DiffBasic
    "easy" -> DiffEasy
    "medium" -> DiffMedium
    "hard" -> DiffHard
    else -> GfgGreenMint
}
