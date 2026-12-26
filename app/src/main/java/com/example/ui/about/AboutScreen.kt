package com.example.ui.about

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Work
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.R
import com.example.ui.components.GfgBadge
import com.example.ui.components.GfgCard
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenCreatorProfile: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GfgTextPrimary,
                        )
                    }
                },
                title = { Text("About", style = MaterialTheme.typography.titleMedium) },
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
                    .widthIn(max = 620.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Brand Identity Card with Official Logo
                item(key = "brand") {
                    GfgCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_gfg_official_logo),
                                contentDescription = "Official GeeksforGeeks logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .height(58.dp)
                                    .padding(vertical = 4.dp),
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "GfG Connect",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GfgTextPrimary,
                            )
                            Spacer(Modifier.height(4.dp))
                            GfgBadge(
                                text = "Unofficial Side Project",
                                containerColor = GfgAmberTint,
                                contentColor = GfgStarAmber,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "dev.prakhardoneria.gfg.unofficial.connect",
                                style = MaterialTheme.typography.labelSmall,
                                color = GfgTextMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Creator Bio Card
                item(key = "creator") {
                    GfgCard {
                        Text(
                            text = "Made by Prakhar Doneria",
                            style = MaterialTheme.typography.titleLarge,
                            color = GfgTextPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        GfgBadge(
                            text = "Intern at GeeksforGeeks",
                            containerColor = GfgGreenTint,
                            contentColor = GfgGreenMint,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Built as a fun weekend side project to explore GeeksforGeeks community feeds, interview experiences, 1:1 mentors, coding profiles, and submission heatmaps in a dark-mode, Reels-inspired Android app.",
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = GfgTextSecondary,
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onOpenCreatorProfile("prakhardoneria") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GfgGreenPrimary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GfgGreenMint),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("View @prakhardoneria on GfG Connect")
                        }
                    }
                }

                // Social Links Card
                item(key = "socials") {
                    GfgCard {
                        Text(
                            text = "Connect with Prakhar",
                            style = MaterialTheme.typography.titleMedium,
                            color = GfgTextPrimary,
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SocialLinkButton(
                                label = "Instagram",
                                handle = "@prakhardoneria",
                                icon = Icons.Rounded.CameraAlt,
                                accentColor = Color(0xFFF472B6),
                                onClick = { openUrl("https://www.instagram.com/prakhardoneria") },
                            )
                            SocialLinkButton(
                                label = "LinkedIn",
                                handle = "in/prakhar-doneria",
                                icon = Icons.Rounded.Work,
                                accentColor = GfgHashtagBlueLight,
                                onClick = { openUrl("https://www.linkedin.com/in/prakhar-doneria") },
                            )
                            SocialLinkButton(
                                label = "GitHub",
                                handle = "github.com/PrakharDoneria",
                                icon = Icons.Outlined.Code,
                                accentColor = GfgGreenMint,
                                onClick = { openUrl("https://github.com/PrakharDoneria") },
                            )
                        }
                    }
                }

                // Disclaimer Card
                item(key = "disclaimer") {
                    GfgCard(
                        borderColor = GfgStarAmber.copy(alpha = 0.45f),
                        backgroundColor = GfgSurfaceElevated.copy(alpha = 0.6f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = GfgStarAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Disclaimer",
                                style = MaterialTheme.typography.titleMedium,
                                color = GfgStarAmber,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "This application is an independent, unofficial weekend project. It is NOT affiliated with, officially sponsored by, or currently endorsed by GeeksforGeeks. All trademarks, logos, posts, mentor listings, and content belong to GeeksforGeeks and their respective authors.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = GfgTextSecondary,
                        )
                    }
                }

                item(key = "spacer") { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SocialLinkButton(
    label: String,
    handle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GfgBorderHairline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GfgSurfaceElevated,
            contentColor = GfgTextPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GfgTextPrimary)
            Text(handle, style = MaterialTheme.typography.labelSmall, color = GfgTextMuted)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "Open $label",
            tint = GfgTextMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}
