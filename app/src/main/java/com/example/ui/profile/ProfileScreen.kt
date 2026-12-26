package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GfgCenterTopBar
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgSurfaceCard
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary

@Composable
fun ProfileScreen(
    viewModel: UserProfileViewModel,
    onOpenPost: (Long) -> Unit,
    onOpenMentor: (String) -> Unit,
    onOpenUser: (String) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showHandleDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().background(GfgCanvas)) {
        GfgCenterTopBar(
            leadingLabel = "Profile",
            onOpenAbout = onOpenAbout,
            aboutTestTag = "profile_topbar_about_button",
        )
        ProfileActivityContent(
            viewModel = viewModel,
            isOwnProfile = true,
            onEditHandle = { showHandleDialog = true },
            onOpenPost = onOpenPost,
            onOpenMentor = onOpenMentor,
            onOpenUser = onOpenUser,
            onOpenMedia = onOpenMedia,
            onOpenAbout = onOpenAbout,
            modifier = Modifier.weight(1f),
        )
    }

    if (showHandleDialog) {
        var input by remember(state.handle) { mutableStateOf(state.handle) }
        AlertDialog(
            onDismissRequest = { showHandleDialog = false },
            containerColor = GfgSurfaceCard,
            titleContentColor = GfgTextPrimary,
            textContentColor = GfgTextSecondary,
            title = { Text("Change GfG Handle", style = MaterialTheme.typography.headlineSmall) },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("GeeksforGeeks Handle") },
                    placeholder = { Text("e.g. prakhardoneria", color = GfgTextMuted) },
                    prefix = { Text("@", color = GfgGreenMint) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("handle_dialog_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GfgGreenPrimary,
                        unfocusedBorderColor = GfgBorderHairline,
                        focusedContainerColor = GfgSurfaceElevated,
                        unfocusedContainerColor = GfgSurfaceElevated,
                        focusedTextColor = GfgTextPrimary,
                        unfocusedTextColor = GfgTextPrimary,
                        cursorColor = GfgGreenMint,
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSavedHandle(input)
                        showHandleDialog = false
                    },
                    enabled = input.trim().removePrefix("@").isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GfgGreenPrimary),
                    modifier = Modifier.testTag("save_handle_button"),
                ) {
                    Text("Save Handle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHandleDialog = false }) {
                    Text("Cancel", color = GfgTextSecondary)
                }
            },
        )
    }
}
