package com.example.ui.jobs

import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.CommunityPost
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgCard
import com.example.ui.components.GfgCenterTopBar
import com.example.ui.components.PostCardSkeleton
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
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    viewModel: JobsViewModel,
    onOpenJob: (Long) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= (total - 7).coerceAtLeast(0)
        }
    }

    LaunchedEffect(shouldLoadMore, state.jobs.size, state.isLoadingMore, state.nextPage) {
        if (shouldLoadMore && state.nextPage != null && !state.isLoadingMore && !state.isLoading) {
            viewModel.loadMore()
        }
    }

    Column(modifier = modifier.fillMaxSize().background(GfgCanvas)) {
        GfgCenterTopBar(
            leadingLabel = "Jobs",
            onOpenAbout = onOpenAbout,
            aboutTestTag = "jobs_about_button",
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
                    .testTag("jobs_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Jobs Update",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GfgTextPrimary,
                            )
                            Text(
                                text = "Get Hired by GfG • Fresh tech openings",
                                style = MaterialTheme.typography.bodySmall,
                                color = GfgTextSecondary,
                            )
                        }
                        if (state.totalCount > 0) {
                            Text(
                                text = "${state.totalCount}+",
                                style = TabularNumberStyle.copy(fontSize = 13.sp),
                                color = GfgGreenMint,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GfgGreenTint)
                                    .border(1.dp, GfgGreenPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                item(key = "search") {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jobs_search_input"),
                        placeholder = {
                            Text(
                                text = "Search role, company, location, skill…",
                                color = GfgTextMuted,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = GfgTextMuted)
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = GfgTextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GfgGreenPrimary,
                            unfocusedBorderColor = GfgBorderHairline,
                            focusedContainerColor = GfgSurfaceCard,
                            unfocusedContainerColor = GfgSurfaceCard,
                            focusedTextColor = GfgTextPrimary,
                            unfocusedTextColor = GfgTextPrimary,
                            cursorColor = GfgGreenMint,
                        ),
                    )
                }

                item(key = "filters") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(JobFilter.entries, key = { it.name }) { filter ->
                            val selected = state.selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) GfgGreenPrimary else GfgSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (selected) GfgGreenMint.copy(alpha = 0.45f) else GfgBorderHairline,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { viewModel.selectFilter(filter) }
                                    .padding(horizontal = 13.dp, vertical = 10.dp),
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

                when {
                    state.isLoading -> {
                        items(4, key = { "job_skel_$it" }) { PostCardSkeleton() }
                    }
                    state.error != null && state.jobs.isEmpty() -> {
                        item(key = "error") {
                            ErrorStateView(
                                title = "Unable to load jobs",
                                message = state.error ?: "Please try again.",
                                onRetry = { viewModel.loadJobs(false) },
                            )
                        }
                    }
                    state.filteredJobs.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.Outlined.WorkOutline,
                                title = "No matching openings",
                                subtitle = "Try clearing your search or switching filters.",
                                actionLabel = if (state.nextPage != null) "Load more jobs" else null,
                                onAction = if (state.nextPage != null) ({ viewModel.loadMore() }) else null,
                            )
                        }
                    }
                    else -> {
                        items(state.filteredJobs, key = { it.id }) { post ->
                            JobListingCard(
                                post = post,
                                onOpenDetail = {
                                    viewModel.cacheJob(post)
                                    onOpenJob(post.id)
                                },
                                onApply = {
                                    val link = HtmlUtils.cleanUrl(post.jobDetails?.applyLink) ?: return@JobListingCard
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, link.toUri()))
                                    }
                                },
                            )
                        }
                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        color = GfgGreenMint,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        } else if (state.nextPage != null) {
                            item(key = "load_more_jobs") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Button(
                                        onClick = { viewModel.loadMore() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GfgSurfaceElevated,
                                            contentColor = GfgGreenMint,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Load more jobs")
                                    }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobListingCard(
    post: CommunityPost,
    onOpenDetail: () -> Unit,
    onApply: () -> Unit,
) {
    val job = post.jobDetails ?: return
    val logoUrl = remember(job.organization?.logo) { HtmlUtils.cleanUrl(job.organization?.logo) }
    val hasApplyLink = !HtmlUtils.cleanUrl(job.applyLink).isNullOrBlank()

    GfgCard(
        onClick = onOpenDetail,
        modifier = Modifier.testTag("job_card_${post.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GfgSurfaceElevated)
                    .border(1.dp, GfgBorderHairline, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (!logoUrl.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(logoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "${job.companyName} logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        error = {
                            Icon(Icons.Rounded.Business, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(24.dp))
                        },
                    )
                } else {
                    Icon(Icons.Rounded.Business, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = GfgTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = job.companyName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = GfgGreenMint,
                )
                if (job.location.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = GfgTextMuted, modifier = Modifier.size(14.dp))
                        Text(
                            text = job.location.take(2).joinToString(", ") + if (job.location.size > 2) " +${job.location.size - 2}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = GfgTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            job.jobPostedOn?.takeIf { it.isNotBlank() }?.let { posted ->
                Text(
                    text = posted,
                    style = MaterialTheme.typography.labelSmall,
                    color = GfgTextMuted,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            job.locationType?.takeIf { it.isNotBlank() }?.let {
                GfgBadge(text = it, containerColor = GfgGreenTint, contentColor = GfgGreenMint)
            }
            job.experience?.takeIf { it.isNotBlank() }?.let {
                GfgBadge(text = it, containerColor = GfgHashtagBlueTint, contentColor = GfgHashtagBlueLight)
            }
            job.employmentType?.takeIf { it.isNotBlank() }?.let {
                GfgBadge(text = it, containerColor = GfgSurfaceElevated, contentColor = GfgTextSecondary)
            }
            job.skills.take(3).forEach { skill ->
                GfgBadge(text = skill, containerColor = GfgAmberTint, contentColor = GfgStarAmber)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!job.salary.isNullOrBlank()) {
                    Text(
                        text = job.salary,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = GfgTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!job.lastApplyDateDisplay.isNullOrBlank()) {
                    Text(
                        text = "Apply by ${job.lastApplyDateDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GfgTextMuted,
                    )
                }
            }
            if (hasApplyLink) {
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text("Apply", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
