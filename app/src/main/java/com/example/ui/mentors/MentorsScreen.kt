package com.example.ui.mentors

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GfgCenterTopBar
import com.example.ui.components.MentorCardSkeleton
import com.example.ui.components.MentorListCard
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentorsScreen(
    viewModel: MentorsViewModel,
    onOpenMentor: (String) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarkedHandles by viewModel.bookmarkedHandles.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 3
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) viewModel.loadMore()
    }

    Column(modifier = modifier.fillMaxSize().background(GfgCanvas)) {
        GfgCenterTopBar(
            leadingLabel = "Mentors",
            onOpenAbout = onOpenAbout,
            aboutTestTag = "mentors_about_button",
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
                    .testTag("mentors_list"),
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
                                text = "1:1 Mentors",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GfgTextPrimary,
                            )
                            Text(
                                text = "Connect with verified engineers & career guides",
                                style = MaterialTheme.typography.bodySmall,
                                color = GfgTextSecondary,
                            )
                        }
                        if (state.totalCount > 0) {
                            val badgeText = if (state.isSearchMode) "${state.totalCount} found" else "${state.totalCount}+"
                            Text(
                                text = badgeText,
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
                            .testTag("mentor_search_input"),
                        placeholder = {
                            Text(
                                text = "Search mentors, skills, or offerings…",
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

                if (state.availableExpertise.isNotEmpty()) {
                    item(key = "expertise_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "EXPERTISE",
                                style = MaterialTheme.typography.labelSmall,
                                color = GfgTextMuted,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.availableExpertise, key = { "exp_$it" }) { skill ->
                                    val selected = state.selectedExpertise == skill
                                    FilterChipPill(
                                        label = skill,
                                        selected = selected,
                                        onClick = { viewModel.toggleExpertise(skill) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.availableOfferings.isNotEmpty()) {
                    item(key = "offering_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "OFFERINGS",
                                style = MaterialTheme.typography.labelSmall,
                                color = GfgTextMuted,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.availableOfferings, key = { "off_$it" }) { offering ->
                                    val selected = state.selectedOffering == offering
                                    FilterChipPill(
                                        label = offering,
                                        selected = selected,
                                        onClick = { viewModel.toggleOffering(offering) },
                                    )
                                }
                            }
                        }
                    }
                }

                when {
                    state.isLoading || state.isSearching -> {
                        items(4, key = { "mentor_skel_$it" }) {
                            MentorCardSkeleton()
                        }
                    }
                    state.error != null && state.mentors.isEmpty() -> {
                        item(key = "error") {
                            ErrorStateView(
                                title = "Unable to load mentors",
                                message = state.error ?: "Please try again.",
                                onRetry = { viewModel.loadMentors(false) },
                            )
                        }
                    }
                    state.filteredMentors.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.Rounded.Group,
                                title = "No matching mentors",
                                subtitle = "Try clearing your search or skill filters.",
                                actionLabel = "Clear Filters",
                                onAction = { viewModel.clearFilters() },
                            )
                        }
                    }
                    else -> {
                        items(state.filteredMentors, key = { it.handle }) { mentor ->
                            MentorListCard(
                                mentor = mentor,
                                isBookmarked = mentor.handle.lowercase() in bookmarkedHandles,
                                onOpenMentor = { onOpenMentor(mentor.handle) },
                                onToggleBookmark = { viewModel.toggleBookmark(mentor) },
                            )
                        }
                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        color = GfgGreenMint,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(26.dp),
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
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) GfgGreenPrimary else GfgSurfaceElevated)
            .border(
                1.dp,
                if (selected) GfgGreenMint.copy(alpha = 0.45f) else GfgBorderHairline,
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = if (selected) Color.White else GfgTextSecondary,
            maxLines = 1,
        )
    }
}
