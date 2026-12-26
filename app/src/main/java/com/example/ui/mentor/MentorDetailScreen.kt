package com.example.ui.mentor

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GfgAvatar
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgCard
import com.example.ui.components.MentorCardSkeleton
import com.example.ui.theme.GfgAmberTint
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenBright
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgHashtagBlue
import com.example.ui.theme.GfgHashtagBlueLight
import com.example.ui.theme.GfgHashtagBlueTint
import com.example.ui.theme.GfgStarAmber
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.TabularNumberStyle
import com.example.util.HtmlUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MentorDetailScreen(
    handle: String,
    viewModel: MentorDetailViewModel,
    onBack: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mentor_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = GfgTextPrimary)
                    }
                },
                title = { Text("Mentor Profile", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleBookmark() },
                        modifier = Modifier.testTag("mentor_detail_bookmark"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark mentor",
                            tint = if (isBookmarked) GfgGreenMint else GfgTextSecondary,
                        )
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
                val mentor = state.mentor
                if (state.isLoading) {
                    item { MentorCardSkeleton() }
                } else if (mentor == null) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.Person,
                            title = "@$handle",
                            subtitle = state.error ?: "Mentor metadata isn't cached, but you can still view their full GfG activity.",
                            actionLabel = "View GfG Activity",
                            onAction = { onOpenUserProfile(handle) },
                        )
                    }
                } else {
                    item(key = "hero") {
                        GfgCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                GfgAvatar(
                                    imageUrl = mentor.profileImageUrl,
                                    name = mentor.name,
                                    size = 72.dp,
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = mentor.name.ifBlank { mentor.handle },
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = GfgTextPrimary,
                                        )
                                        if (mentor.isVerified) {
                                            Icon(
                                                Icons.Rounded.Verified,
                                                contentDescription = "Verified",
                                                tint = GfgGreenBright,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "@${mentor.handle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GfgGreenMint,
                                        )
                                        if (mentor.isOnline) {
                                            GfgBadge(
                                                text = "Online",
                                                containerColor = GfgGreenTint,
                                                contentColor = GfgGreenMint,
                                            )
                                        }
                                    }
                                    if (!mentor.headline.isNullOrBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = mentor.headline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GfgTextSecondary,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            // Key metrics row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                MentorStatTile(
                                    label = "RATING",
                                    value = if (mentor.rating != null && mentor.rating > 0.0) {
                                        String.format(java.util.Locale.US, "%.1f", mentor.rating)
                                    } else "—",
                                    accent = GfgStarAmber,
                                    sub = if (mentor.totalRatedSession > 0) "${mentor.totalRatedSession} reviews" else null,
                                    modifier = Modifier.weight(1f),
                                )
                                MentorStatTile(
                                    label = "SESSIONS",
                                    value = mentor.sessionCount.toString(),
                                    accent = GfgGreenMint,
                                    sub = mentor.formattedExperience,
                                    modifier = Modifier.weight(1f),
                                )
                                MentorStatTile(
                                    label = "RATE",
                                    value = mentor.formattedInrPrice,
                                    accent = GfgTextPrimary,
                                    sub = mentor.formattedUsdPrice,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onOpenUserProfile(mentor.handle) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mentor_view_activity_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("View GfG Activity")
                                }
                                val linkedIn = HtmlUtils.cleanUrl(mentor.linkedinLink)
                                if (!linkedIn.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, linkedIn.toUri()))
                                            }
                                        },
                                        border = BorderStroke(1.dp, GfgHashtagBlue.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GfgHashtagBlueLight),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("LinkedIn")
                                    }
                                }
                            }
                        }
                    }

                    if (!mentor.bio.isNullOrBlank()) {
                        item(key = "bio") {
                            GfgCard {
                                Text("About", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = HtmlUtils.htmlToPlainText(mentor.bio),
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = GfgTextSecondary,
                                )
                            }
                        }
                    }

                    if (!mentor.usualWeekdaysOnlineTime.isNullOrBlank() || !mentor.usualWeekendOnlineTime.isNullOrBlank()) {
                        item(key = "availability") {
                            GfgCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                    Text("Usual Availability", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    mentor.usualWeekdaysOnlineTime?.takeIf { it.isNotBlank() }?.let { t ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(GfgSurfaceElevated)
                                                .padding(12.dp),
                                        ) {
                                            Text("WEEKDAYS", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                                            Spacer(Modifier.height(2.dp))
                                            Text(t, style = TabularNumberStyle.copy(fontSize = 14.sp), color = GfgTextPrimary)
                                        }
                                    }
                                    mentor.usualWeekendOnlineTime?.takeIf { it.isNotBlank() }?.let { t ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(GfgSurfaceElevated)
                                                .padding(12.dp),
                                        ) {
                                            Text("WEEKENDS", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                                            Spacer(Modifier.height(2.dp))
                                            Text(t, style = TabularNumberStyle.copy(fontSize = 14.sp), color = GfgTextPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (mentor.expertise.isNotEmpty() || mentor.offering.isNotEmpty()) {
                        item(key = "skills") {
                            GfgCard {
                                if (mentor.expertise.isNotEmpty()) {
                                    Text("Expertise", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        mentor.expertise.forEach { GfgBadge(it.name) }
                                    }
                                }
                                if (mentor.expertise.isNotEmpty() && mentor.offering.isNotEmpty()) {
                                    Spacer(Modifier.height(14.dp))
                                }
                                if (mentor.offering.isNotEmpty()) {
                                    Text("Mentorship Offerings", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        mentor.offering.forEach {
                                            GfgBadge(
                                                text = it.name,
                                                containerColor = GfgHashtagBlueTint,
                                                contentColor = GfgHashtagBlueLight,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (mentor.experienceDetail.isNotEmpty()) {
                        item(key = "experience") {
                            GfgCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.WorkOutline, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                    Text("Experience Timeline", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                }
                                Spacer(Modifier.height(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    mentor.experienceDetail.forEach { exp ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 6.dp)
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(GfgGreenMint)
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = exp.designation.orEmpty().ifBlank { "Role" },
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = GfgTextPrimary,
                                                )
                                                if (!exp.name.isNullOrBlank()) {
                                                    Text(
                                                        text = exp.name,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = GfgTextSecondary,
                                                    )
                                                }
                                                val start = HtmlUtils.formatShortDate(exp.startDate)
                                                val end = if (exp.currentWorkingHere == true || exp.endDate.isNullOrBlank()) {
                                                    "Present"
                                                } else {
                                                    HtmlUtils.formatShortDate(exp.endDate)
                                                }
                                                if (start.isNotBlank()) {
                                                    Text(
                                                        text = "$start — $end",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = GfgTextMuted,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (mentor.qualification.isNotEmpty()) {
                        item(key = "education") {
                            GfgCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.School, contentDescription = null, tint = GfgGreenMint, modifier = Modifier.size(18.dp))
                                    Text("Education", style = MaterialTheme.typography.titleMedium, color = GfgTextPrimary)
                                }
                                Spacer(Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    mentor.qualification.forEach { q ->
                                        Column {
                                            Text(
                                                text = q.displayDegree,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = GfgTextPrimary,
                                            )
                                            if (!q.institution.isNullOrBlank()) {
                                                Text(q.institution, style = MaterialTheme.typography.bodySmall, color = GfgTextSecondary)
                                            }
                                            if (!q.graduationYear.isNullOrBlank()) {
                                                Text("Class of ${q.graduationYear}", style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MentorStatTile(
    label: String,
    value: String,
    accent: Color,
    sub: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GfgSurfaceElevated)
            .border(1.dp, GfgBorderHairline, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GfgTextMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = TabularNumberStyle.copy(fontSize = 18.sp), color = accent)
        if (!sub.isNullOrBlank()) {
            Text(sub, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GfgTextSecondary, maxLines = 1)
        }
    }
}
