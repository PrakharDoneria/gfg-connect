package com.example.ui.profile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicUserScreen(
    handle: String,
    viewModel: UserProfileViewModel,
    onBack: () -> Unit,
    onOpenPost: (Long) -> Unit,
    onOpenMentor: (String) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("user_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GfgTextPrimary,
                        )
                    }
                },
                title = {
                    Text(
                        text = "@$handle",
                        style = MaterialTheme.typography.titleMedium,
                        color = GfgGreenMint,
                    )
                },
            )
        },
    ) { innerPadding ->
        ProfileActivityContent(
            viewModel = viewModel,
            isOwnProfile = false,
            onEditHandle = null,
            onOpenPost = onOpenPost,
            onOpenMentor = onOpenMentor,
            onOpenUser = {},
            onOpenMedia = onOpenMedia,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
