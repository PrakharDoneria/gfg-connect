package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextSecondary

@Composable
fun GfgCenterTopBar(
    modifier: Modifier = Modifier,
    leadingLabel: String? = null,
    backgroundColor: Color = GfgSurfaceNav,
    showBottomBorder: Boolean = true,
    onOpenAbout: (() -> Unit)? = null,
    aboutTestTag: String = "topbar_about_button",
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth().background(backgroundColor)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
        ) {
            if (!leadingLabel.isNullOrBlank()) {
                Text(
                    text = leadingLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = GfgGreenMint,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp),
                )
            }

            // Transparent official GeeksforGeeks logo centered in the exact middle
            Image(
                painter = painterResource(id = R.drawable.img_gfg_official_logo),
                contentDescription = "GeeksforGeeks logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(28.dp)
                    .align(Alignment.Center),
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                if (trailingContent != null) {
                    trailingContent()
                }
                if (onOpenAbout != null) {
                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier.testTag(aboutTestTag),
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
        if (showBottomBorder) {
            HorizontalDivider(color = GfgBorderHairline)
        }
    }
}
