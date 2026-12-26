package com.example.ui.post

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.PostComment
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgAvatar
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgCard
import com.example.ui.components.GfgHashtagPill
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.GfgAmberTint
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgStarAmber
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostDetailScreen(
    viewModel: PostDetailViewModel,
    onBack: () -> Unit,
    onOpenUser: (String) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isBookmarked by viewModel.isBookmarked.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GfgCanvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GfgSurfaceNav,
                    titleContentColor = GfgTextPrimary,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("post_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GfgTextPrimary,
                        )
                    }
                },
                title = {
                    Text(
                        text = if (state.post?.isInterviewExperience == true) "Interview Experience" else "Post Details",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveOfflineCopy(context) { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("post_detail_save_local"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = "Save locally",
                            tint = GfgGreenMint,
                        )
                    }
                    IconButton(
                        onClick = {
                            val wasSaved = isBookmarked
                            viewModel.toggleBookmark()
                            Toast.makeText(
                                context,
                                if (wasSaved) "Removed from saved" else "Saved to bookmarks",
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        modifier = Modifier.testTag("post_detail_bookmark"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark",
                            tint = if (isBookmarked) GfgGreenMint else GfgTextSecondary,
                        )
                    }
                    state.post?.let { post ->
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "${post.title}\n${post.shareUrl}")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share GfG Post"))
                            },
                            modifier = Modifier.testTag("post_detail_share"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share post",
                                tint = GfgTextSecondary,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val post = state.post
                if (post != null) {
                    item(key = "post_body") {
                        val bodyAnnotated = remember(post.content) {
                            HtmlUtils.htmlToAnnotatedString(
                                html = post.content.ifBlank { post.postExcerpt.orEmpty() },
                                headingColor = GfgTextPrimary,
                            )
                        }
                        val hashtags = remember(post.content) { HtmlUtils.extractHashtags(post.content) }
                        val handle = post.authorHandle

                        GfgCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                GfgAvatar(
                                    imageUrl = post.userDetails?.profileImg,
                                    name = post.authorName,
                                    size = 44.dp,
                                    isAnonymous = post.isUserAnonymous,
                                    onClick = if (handle != null) ({ onOpenUser(handle) }) else null,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(if (handle != null) Modifier.clickable { onOpenUser(handle) } else Modifier),
                                ) {
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GfgTextPrimary,
                                    )
                                    val meta = listOfNotNull(
                                        handle?.let { "@$it" },
                                        HtmlUtils.formatRelativeDate(post.displayDate).takeIf { it.isNotBlank() },
                                    ).joinToString(" • ")
                                    if (meta.isNotBlank()) {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GfgTextMuted,
                                        )
                                    }
                                }
                                GfgBadge(
                                    text = if (post.isInterviewExperience) "Interview Exp" else "Community",
                                    containerColor = if (post.isInterviewExperience) GfgGreenTint else GfgHashtagBlueTint,
                                    contentColor = if (post.isInterviewExperience) GfgGreenMint else GfgHashtagBlueLight,
                                )
                            }

                            if (post.title.isNotBlank()) {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = GfgTextPrimary,
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = bodyAnnotated,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                color = GfgTextSecondary,
                            )

                            val cleanImages = post.imagesList.mapNotNull { HtmlUtils.cleanUrl(it) }
                            cleanImages.forEachIndexed { idx, imgUrl ->
                                Spacer(Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, GfgBorderHairline, RoundedCornerShape(12.dp))
                                        .clickable { onOpenMedia(cleanImages, idx) },
                                ) {
                                    SubcomposeAsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(imgUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Post attachment ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        loading = { ShimmerBox(Modifier.fillMaxSize(), 12.dp) },
                                    )
                                    Text(
                                        text = "Tap to zoom",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = androidx.compose.ui.graphics.Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.62f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            if (hashtags.isNotEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    hashtags.forEach { tag -> GfgHashtagPill(tag) }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = GfgBorderHairline)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${post.likeCount} likes",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                        color = GfgTextSecondary,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${maxOf(post.commentCount, state.comments.size)} comments",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                        color = GfgTextSecondary,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "post_loading") {
                        GfgCard {
                            ShimmerBox(Modifier.fillMaxWidth(0.7f).height(20.dp))
                            Spacer(Modifier.height(10.dp))
                            ShimmerBox(Modifier.fillMaxWidth().height(14.dp))
                            Spacer(Modifier.height(8.dp))
                            ShimmerBox(Modifier.fillMaxWidth(0.85f).height(14.dp))
                        }
                    }
                }

                item(key = "comments_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Comments",
                            style = MaterialTheme.typography.titleLarge,
                            color = GfgTextPrimary,
                        )
                        if (!state.isLoadingComments) {
                            Text(
                                text = state.comments.size.toString(),
                                style = TabularNumberStyle.copy(fontSize = 12.sp),
                                color = GfgGreenMint,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GfgGreenTint)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                when {
                    state.isLoadingComments -> {
                        items(3, key = { "comment_skel_$it" }) {
                            GfgCard {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ShimmerBox(Modifier.size(34.dp), 17.dp)
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        ShimmerBox(Modifier.width(120.dp).height(12.dp))
                                        ShimmerBox(Modifier.width(80.dp).height(10.dp))
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                ShimmerBox(Modifier.fillMaxWidth(0.9f).height(12.dp))
                            }
                        }
                    }
                    state.commentsError != null -> {
                        item(key = "comments_err") {
                            ErrorStateView(
                                title = "Couldn't load comments",
                                message = state.commentsError ?: "",
                                onRetry = { viewModel.loadComments() },
                            )
                        }
                    }
                    state.comments.isEmpty() -> {
                        item(key = "comments_empty") {
                            EmptyStateView(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                title = "No comments yet",
                                subtitle = "Start the conversation on GeeksforGeeks.",
                            )
                        }
                    }
                    else -> {
                        items(state.comments, key = { it.id.ifBlank { it.hashCode().toString() } }) { comment ->
                            CommentItemCard(comment = comment, onOpenUser = onOpenUser)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentItemCard(
    comment: PostComment,
    onOpenUser: (String) -> Unit,
) {
    val handle = comment.userHandle?.takeIf { it.isNotBlank() }
    val commentBody = remember(comment.text) {
        HtmlUtils.htmlToAnnotatedString(comment.text, headingColor = GfgTextPrimary)
    }

    GfgCard(
        borderColor = if (comment.isHighlighted) GfgGreenPrimary.copy(alpha = 0.65f) else GfgBorderHairline,
        backgroundColor = if (comment.isHighlighted) GfgSurfaceCard else GfgSurfaceCard,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            GfgAvatar(
                imageUrl = comment.avatarUrl,
                name = comment.userName ?: handle ?: "Member",
                size = 34.dp,
                onClick = if (handle != null) ({ onOpenUser(handle) }) else null,
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (handle != null) Modifier.clickable { onOpenUser(handle) } else Modifier),
            ) {
                Text(
                    text = comment.userName?.ifBlank { handle ?: "Member" } ?: handle ?: "Member",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GfgTextPrimary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (handle != null) {
                        Text(
                            text = "@$handle",
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgGreenMint,
                        )
                    }
                    val date = HtmlUtils.formatRelativeDate(comment.createdAt)
                    if (date.isNotBlank()) {
                        Text(
                            text = if (handle != null) "• $date" else date,
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgTextMuted,
                        )
                    }
                }
            }
            if (comment.isPinned) {
                GfgBadge(
                    text = "Pinned",
                    icon = Icons.Rounded.PushPin,
                    containerColor = GfgAmberTint,
                    contentColor = GfgStarAmber,
                )
            } else if (comment.byModerator) {
                GfgBadge(
                    text = "Mod",
                    icon = Icons.Rounded.Shield,
                    containerColor = GfgGreenTint,
                    contentColor = GfgGreenMint,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = commentBody,
            style = MaterialTheme.typography.bodyMedium,
            color = GfgTextSecondary,
        )

        if (comment.votes != 0 || comment.upVotes > 0 || comment.totalReplies > 0) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.ThumbUp, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(14.dp))
                    Text(
                        text = maxOf(comment.votes, comment.upVotes).toString(),
                        style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = GfgTextMuted,
                    )
                }
                if (comment.totalReplies > 0) {
                    Text(
                        text = "${comment.totalReplies} replies",
                        style = MaterialTheme.typography.labelSmall,
                        color = GfgTextMuted,
                    )
                }
            }
        }
    }
}
