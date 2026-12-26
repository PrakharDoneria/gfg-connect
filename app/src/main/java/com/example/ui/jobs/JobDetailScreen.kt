package com.example.ui.jobs

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.GfgHashtagPill
import com.example.ui.theme.GfgAmberTint
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgStarAmber
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.util.HtmlUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobDetailScreen(
    viewModel: JobDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val post = state.post
    val job = post?.jobDetails
    val context = LocalContext.current
    val applyUrl = remember(job?.applyLink) { HtmlUtils.cleanUrl(job?.applyLink) }
    val websiteUrl = remember(job?.organization?.website) { HtmlUtils.cleanUrl(job?.organization?.website) }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("job_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = GfgTextPrimary)
                    }
                },
                title = { Text("Job Details", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    if (post != null) {
                        IconButton(
                            onClick = {
                                val text = if (job != null) {
                                    "${job.displayTitle} at ${job.companyName}\n${applyUrl ?: post.shareUrl}"
                                } else {
                                    "${post.title}\n${post.shareUrl}"
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, text)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(intent, "Share job"))
                            },
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share job", tint = GfgTextSecondary)
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!applyUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GfgSurfaceNav)
                        .border(1.dp, GfgBorderHairline)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, applyUrl.toUri())) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .height(50.dp)
                            .testTag("job_apply_now_button"),
                    ) {
                        Text("Apply Now", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                state.isLoading && post == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = GfgGreenMint, strokeWidth = 2.5.dp)
                            Text("Loading job details…", style = MaterialTheme.typography.bodyMedium, color = GfgTextSecondary)
                        }
                    }
                }
                job == null && post != null -> {
                    // Graceful fallback for job announcements (post_type == 7) that lack structured job_details
                    FallbackJobPostContent(post = post, isRefreshing = state.isLoading)
                }
                job == null -> {
                    if (state.error != null) {
                        ErrorStateView(
                            title = "Could not load job",
                            message = state.error ?: "Please check your connection and try again.",
                            onRetry = { viewModel.fetchJobDetails() },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        EmptyStateView(
                            icon = Icons.Outlined.WorkOutline,
                            title = "Job details unavailable",
                            subtitle = "This posting may have expired or been removed.",
                            actionLabel = "Retry",
                            onAction = { viewModel.fetchJobDetails() },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }
                else -> {
                    val logoUrl = remember(job.organization?.logo) { HtmlUtils.cleanUrl(job.organization?.logo) }
                    val descriptionAnnotated = remember(job.description) {
                        HtmlUtils.htmlToAnnotatedString(job.description.orEmpty(), headingColor = GfgTextPrimary)
                    }
                    val companyAbout = remember(job.organization?.about) {
                        HtmlUtils.htmlToPlainText(job.organization?.about.orEmpty())
                    }
                    val hashtags = remember(job.hashtags) { HtmlUtils.extractHashtags(job.hashtags.orEmpty()) }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "hero") {
                            GfgCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(GfgSurfaceElevated)
                                            .border(1.dp, GfgBorderHairline, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!logoUrl.isNullOrBlank()) {
                                            SubcomposeAsyncImage(
                                                model = ImageRequest.Builder(context).data(logoUrl).crossfade(true).build(),
                                                contentDescription = "${job.companyName} logo",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                            )
                                        } else {
                                            Icon(Icons.Rounded.Business, contentDescription = null, tint = GfgTextMuted)
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(job.displayTitle, style = MaterialTheme.typography.headlineSmall, color = GfgTextPrimary)
                                        Text(job.companyName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GfgGreenMint)
                                        job.jobType?.takeIf { it.isNotBlank() }?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = GfgTextMuted)
                                        }
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    job.locationType?.takeIf { it.isNotBlank() }?.let {
                                        GfgBadge(it, containerColor = GfgGreenTint, contentColor = GfgGreenMint)
                                    }
                                    job.employmentType?.takeIf { it.isNotBlank() }?.let {
                                        GfgBadge(it, containerColor = GfgSurfaceElevated, contentColor = GfgTextPrimary)
                                    }
                                    job.experienceLevel?.takeIf { it.isNotBlank() }?.let {
                                        GfgBadge(it.replaceFirstChar { c -> c.uppercaseChar() }, containerColor = GfgHashtagBlueTint, contentColor = GfgHashtagBlueLight)
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    job.experience?.takeIf { it.isNotBlank() }?.let {
                                        JobMetaBox("EXPERIENCE", it, Modifier.weight(1f))
                                    }
                                    job.salary?.takeIf { it.isNotBlank() }?.let {
                                        JobMetaBox("SALARY", it, Modifier.weight(1f))
                                    }
                                }
                                if (!job.lastApplyDateDisplay.isNullOrBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "Application deadline: ${job.lastApplyDateDisplay}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GfgStarAmber,
                                    )
                                }
                            }
                        }

                        if (job.location.isNotEmpty()) {
                            item(key = "locations") {
                                GfgCard {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                        Text("Locations", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        job.location.forEach { loc ->
                                            GfgBadge(loc, containerColor = GfgSurfaceElevated, contentColor = GfgTextSecondary)
                                        }
                                    }
                                }
                            }
                        }

                        if (job.skills.isNotEmpty()) {
                            item(key = "skills") {
                                GfgCard {
                                    Text("Skills Required", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        job.skills.forEach { skill ->
                                            GfgBadge(skill, containerColor = GfgAmberTint, contentColor = GfgStarAmber)
                                        }
                                    }
                                }
                            }
                        }

                        if (descriptionAnnotated.isNotBlank()) {
                            item(key = "desc") {
                                GfgCard {
                                    Text("Job Description", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = descriptionAnnotated,
                                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                        color = GfgTextSecondary,
                                    )
                                    if (hashtags.isNotEmpty()) {
                                        Spacer(Modifier.height(12.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            hashtags.forEach { GfgHashtagPill(it) }
                                        }
                                    }
                                }
                            }
                        }

                        if (companyAbout.isNotBlank() || !websiteUrl.isNullOrBlank()) {
                            item(key = "company") {
                                GfgCard {
                                    Text("About ${job.companyName}", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    if (companyAbout.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = companyAbout,
                                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                            color = GfgTextSecondary,
                                        )
                                    }
                                    if (!websiteUrl.isNullOrBlank()) {
                                        Spacer(Modifier.height(12.dp))
                                        OutlinedButton(
                                            onClick = {
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, websiteUrl.toUri())) }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GfgHashtagBlueLight.copy(alpha = 0.5f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GfgHashtagBlueLight),
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Visit Company Website")
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "spacer") { Spacer(Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FallbackJobPostContent(
    post: CommunityPost,
    isRefreshing: Boolean,
) {
    val context = LocalContext.current
    val bodyAnnotated = remember(post.content, post.postExcerpt) {
        HtmlUtils.htmlToAnnotatedString(
            post.content.ifBlank { post.postExcerpt.orEmpty() },
            headingColor = GfgTextPrimary,
        )
    }
    val hashtags = remember(post.content) { HtmlUtils.extractHashtags(post.content) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isRefreshing) {
            item(key = "refreshing_banner") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(color = GfgGreenMint, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Text("Checking for full job listing…", style = MaterialTheme.typography.labelSmall, color = GfgTextSecondary)
                }
            }
        }

        item(key = "fallback_card") {
            GfgCard {
                GfgBadge(text = "Job Update", containerColor = GfgGreenTint, contentColor = GfgGreenMint)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = post.title.ifBlank { "Job Announcement" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = GfgTextPrimary,
                )
                Spacer(Modifier.height(6.dp))
                val date = HtmlUtils.formatRelativeDate(post.displayDate)
                Text(
                    text = if (date.isNotBlank()) "${post.authorName} • $date" else post.authorName,
                    style = MaterialTheme.typography.labelMedium,
                    color = GfgTextMuted,
                )
                if (bodyAnnotated.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = bodyAnnotated,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = GfgTextSecondary,
                    )
                }
                if (hashtags.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        hashtags.forEach { GfgHashtagPill(it) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, post.shareUrl.toUri())) }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GfgGreenPrimary.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GfgGreenMint),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open on GeeksforGeeks")
                }
            }
        }
    }
}

@Composable
private fun JobMetaBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(GfgSurfaceElevated)
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GfgTextMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GfgTextPrimary)
    }
}
