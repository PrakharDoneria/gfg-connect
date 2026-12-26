package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.CommunityPost
import com.example.data.model.MentorProfile
import com.example.ui.theme.GfgAmberTint
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlue
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgStarAmber
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils

@Composable
fun GfgCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    borderColor: Color = GfgBorderHairline,
    backgroundColor: Color = GfgSurfaceCard,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GfgBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = GfgGreenTint,
    contentColor: Color = GfgGreenMint,
    icon: ImageVector? = null,
    useMono: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.dp, contentColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = text,
            color = contentColor,
            style = if (useMono) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall.copy(
                fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GfgHashtagPill(
    tag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GfgHashtagBlueTint)
            .border(1.dp, GfgHashtagBlue.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = "#${tag.removePrefix("#")}",
            color = GfgHashtagBlueLight,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GfgLanguagePill(
    lang: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(GfgSurfaceElevated)
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = lang.lowercase(),
            color = GfgGreenMint,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

@Composable
fun GfgAvatar(
    imageUrl: String?,
    name: String,
    size: Dp = 40.dp,
    isAnonymous: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val cleanUrl = remember(imageUrl, isAnonymous) {
        if (isAnonymous) null
        else HtmlUtils.cleanUrl(imageUrl)?.takeUnless { HtmlUtils.isUnsupportedAvatarUrl(it) }
    }
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "G" }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GfgSurfaceElevated)
            .border(1.dp, GfgBorderHairline, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (isAnonymous || cleanUrl.isNullOrBlank()) {
            AvatarFallback(isAnonymous = isAnonymous, initials = initials, size = size)
        } else {
            val context = LocalContext.current
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(cleanUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { AvatarFallback(isAnonymous = false, initials = initials, size = size) },
                error = { AvatarFallback(isAnonymous = false, initials = initials, size = size) },
            )
        }
    }
}

@Composable
private fun AvatarFallback(isAnonymous: Boolean, initials: String, size: Dp) {
    if (isAnonymous) {
        Icon(
            imageVector = Icons.Rounded.PersonOff,
            contentDescription = "Anonymous user",
            tint = GfgTextMuted,
            modifier = Modifier.size(size * 0.5f),
        )
    } else {
        Text(
            text = initials,
            color = GfgGreenMint,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp,
        )
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer_alpha",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(GfgSurfaceElevated.copy(alpha = alpha)),
    )
}

@Composable
fun PostCardSkeleton(modifier: Modifier = Modifier) {
    GfgCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerBox(modifier = Modifier.size(40.dp), cornerRadius = 20.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(13.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.28f).height(10.dp))
            }
            ShimmerBox(modifier = Modifier.width(72.dp).height(22.dp), cornerRadius = 8.dp)
        }
        Spacer(Modifier.height(14.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.9f).height(16.dp))
        Spacer(Modifier.height(8.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(12.dp))
        Spacer(Modifier.height(6.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.75f).height(12.dp))
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ShimmerBox(modifier = Modifier.width(48.dp).height(14.dp))
            ShimmerBox(modifier = Modifier.width(48.dp).height(14.dp))
        }
    }
}

@Composable
fun MentorCardSkeleton(modifier: Modifier = Modifier) {
    GfgCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerBox(modifier = Modifier.size(56.dp), cornerRadius = 28.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.5f).height(15.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.85f).height(12.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.35f).height(11.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShimmerBox(modifier = Modifier.width(76.dp).height(22.dp))
            ShimmerBox(modifier = Modifier.width(86.dp).height(22.dp))
            ShimmerBox(modifier = Modifier.width(64.dp).height(22.dp))
        }
    }
}

@Composable
fun ErrorStateView(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(GfgSurfaceElevated)
                .border(1.dp, GfgBorderHairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = GfgTextSecondary,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GfgTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = GfgTextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.testTag("retry_button"),
            colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Retry")
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(GfgSurfaceElevated)
                .border(1.dp, GfgBorderHairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GfgTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = GfgTextSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostFeedCard(
    post: CommunityPost,
    isBookmarked: Boolean,
    onOpenPost: () -> Unit,
    onOpenUser: ((String) -> Unit)?,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenMedia: ((List<String>, Int) -> Unit)? = null,
) {
    val hashtags = remember(post.content) { HtmlUtils.extractHashtags(post.content).take(4) }
    val excerptText = remember(post.postExcerpt, post.content) {
        val raw = post.postExcerpt?.takeIf { it.isNotBlank() } ?: post.content
        HtmlUtils.htmlToPlainText(raw).take(220)
    }
    val coverImage = remember(post.imagesList) {
        post.imagesList.firstOrNull()?.let { HtmlUtils.cleanUrl(it) }
    }
    val relativeDate = remember(post.publishedAt, post.createdAt) {
        HtmlUtils.formatRelativeDate(post.displayDate)
    }
    val handle = post.authorHandle

    GfgCard(
        modifier = modifier.testTag("post_card_${post.id}"),
        onClick = onOpenPost,
    ) {
        // Header row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            GfgAvatar(
                imageUrl = post.userDetails?.profileImg,
                name = post.authorName,
                size = 38.dp,
                isAnonymous = post.isUserAnonymous,
                onClick = if (handle != null && onOpenUser != null) ({ onOpenUser(handle) }) else null,
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (handle != null && onOpenUser != null) {
                            Modifier.clickable { onOpenUser(handle) }
                        } else {
                            Modifier
                        }
                    )
            ) {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GfgTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (handle != null) {
                        Text(
                            text = "@$handle",
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (relativeDate.isNotBlank()) {
                        Text(
                            text = if (handle != null) "• $relativeDate" else relativeDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgTextMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            GfgBadge(
                text = if (post.isInterviewExperience) "Interview Exp" else "Community",
                containerColor = if (post.isInterviewExperience) GfgGreenTint else GfgHashtagBlueTint,
                contentColor = if (post.isInterviewExperience) GfgGreenMint else GfgHashtagBlueLight,
            )
        }

        if (post.title.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                color = GfgTextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (excerptText.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = excerptText,
                style = MaterialTheme.typography.bodyMedium,
                color = GfgTextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!coverImage.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, GfgBorderHairline, RoundedCornerShape(12.dp))
                    .then(
                        if (onOpenMedia != null) Modifier.clickable { onOpenMedia(post.imagesList, 0) }
                        else Modifier
                    ),
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(coverImage)
                        .crossfade(true)
                        .build(),
                    contentDescription = post.title.ifBlank { "Post image" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { ShimmerBox(modifier = Modifier.fillMaxSize(), cornerRadius = 12.dp) },
                )
                if (onOpenMedia != null && post.imagesList.size > 1) {
                    Text(
                        text = "1/${post.imagesList.size}",
                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }

        if (hashtags.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                hashtags.forEach { tag -> GfgHashtagPill(tag = tag) }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = "Likes",
                    tint = GfgTextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = post.likeCount.toString(),
                    style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    color = GfgTextSecondary,
                )
            }
            Spacer(Modifier.width(18.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = GfgTextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = post.commentCount.toString(),
                    style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    color = GfgTextSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_post_${post.id}"),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark post",
                    tint = if (isBookmarked) GfgGreenMint else GfgTextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MentorListCard(
    mentor: MentorProfile,
    isBookmarked: Boolean,
    onOpenMentor: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GfgCard(
        modifier = modifier.testTag("mentor_card_${mentor.handle}"),
        onClick = onOpenMentor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                GfgAvatar(
                    imageUrl = mentor.profileImageUrl,
                    name = mentor.name,
                    size = 54.dp,
                )
                if (mentor.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0B1210))
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E)),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = mentor.name.ifBlank { mentor.handle },
                        style = MaterialTheme.typography.titleMedium,
                        color = GfgTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (mentor.isVerified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified mentor",
                            tint = GfgGreenBright,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                if (!mentor.headline.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = mentor.headline,
                        style = MaterialTheme.typography.bodySmall,
                        color = GfgTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (mentor.rating != null && mentor.rating > 0.0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GfgAmberTint)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = GfgStarAmber,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", mentor.rating),
                                style = TabularNumberStyle.copy(fontSize = 11.sp),
                                color = GfgStarAmber,
                            )
                        }
                    }
                    if (mentor.sessionCount > 0) {
                        Text(
                            text = "${mentor.sessionCount} sessions",
                            style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                            color = GfgTextMuted,
                        )
                    }
                    mentor.formattedExperience?.let { exp ->
                        Text(
                            text = "• $exp",
                            style = MaterialTheme.typography.labelSmall,
                            color = GfgTextMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_mentor_${mentor.handle}"),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark mentor",
                    tint = if (isBookmarked) GfgGreenMint else GfgTextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        val chips = remember(mentor.expertise, mentor.offering) {
            (mentor.expertise.take(3).map { it.name to true } +
                mentor.offering.take(2).map { it.name to false })
                .filter { it.first.isNotBlank() }
        }
        if (chips.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                chips.forEach { (label, isSkill) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSkill) GfgGreenTint else GfgSurfaceElevated)
                            .border(
                                1.dp,
                                if (isSkill) GfgGreenPrimary.copy(alpha = 0.35f) else GfgBorderHairline,
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (isSkill) GfgGreenMint else GfgTextSecondary,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "@${mentor.handle}",
                style = MaterialTheme.typography.labelSmall,
                color = GfgTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = mentor.formattedInrPrice,
                    style = TabularNumberStyle.copy(fontSize = 14.sp),
                    color = GfgGreenMint,
                )
                mentor.formattedUsdPrice?.let { usd ->
                    Text(
                        text = "/ $usd",
                        style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal),
                        color = GfgTextMuted,
                    )
                }
            }
        }
    }
}

private val GfgGreenBright = Color(0xFF3EB45B)
