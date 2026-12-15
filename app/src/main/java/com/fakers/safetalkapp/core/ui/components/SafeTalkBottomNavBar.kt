package com.fakers.safetalkapp.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme

@Composable
fun SafeTalkBottomNavBar(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onCenterAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    // 1. Exact dimensions so FAB and cutout share the exact same center point
    val fabSize = 56.dp
    val fabRadius = fabSize / 2
    val cradleGap = 8.dp
    val cutoutRadius = fabRadius + cradleGap // 36.dp
    val cornerFillet = 8.dp // Smooths the sharp corners where cutout meets the top edge
    val pillHeight = 64.dp

    val cutoutRadiusPx = with(density) { cutoutRadius.toPx() }
    val filletPx = with(density) { cornerFillet.toPx() }

    val cradledBarShape = GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val pillCornerRadius = h / 2f
        val centerX = w / 2f

        val R = cutoutRadiusPx
        val r = filletPx

        // Exact horizontal offset and tangent angle so fillet meets both y=0 and the circle smoothly
        val dx = kotlin.math.sqrt(R * R + 2f * R * r)
        val thetaRad = kotlin.math.asin(r / (R + r))
        val thetaDeg = Math.toDegrees(thetaRad.toDouble()).toFloat()

        val pillPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, w, h),
                    cornerRadius = CornerRadius(pillCornerRadius, pillCornerRadius),
                )
            )
        }

        val cutoutPath = Path().apply {
            moveTo(centerX - dx, -10f)
            lineTo(centerX - dx, 0f)

            // 1. Left tangent fillet (curves smoothly from y=0 down onto the cutout circle)
            arcTo(
                rect = Rect(
                    left = centerX - dx - r,
                    top = 0f,
                    right = centerX - dx + r,
                    bottom = 2f * r,
                ),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f - thetaDeg,
                forceMoveTo = false,
            )

            // 2. Main circular cradle (starts and ends at exact tangent points)
            arcTo(
                rect = Rect(
                    left = centerX - R,
                    top = -R,
                    right = centerX + R,
                    bottom = R,
                ),
                startAngleDegrees = 180f - thetaDeg,
                sweepAngleDegrees = -(180f - 2f * thetaDeg),
                forceMoveTo = false,
            )

            // 3. Right tangent fillet (curves smoothly from the cutout circle back up to y=0)
            arcTo(
                rect = Rect(
                    left = centerX + dx - r,
                    top = 0f,
                    right = centerX + dx + r,
                    bottom = 2f * r,
                ),
                startAngleDegrees = 180f + thetaDeg,
                sweepAngleDegrees = 90f - thetaDeg,
                forceMoveTo = false,
            )

            lineTo(centerX + dx, -10f)
            close()
        }

        op(pillPath, cutoutPath, PathOperation.Difference)
    }

    // Total height = fabRadius (top half of FAB sticking out) + pillHeight
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(fabRadius + pillHeight), // 28.dp + 64.dp = 92.dp
        contentAlignment = Alignment.BottomCenter,
    ) {
        // White Bottom Navigation Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(pillHeight)
                .shadow(elevation = 8.dp, shape = cradledBarShape)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = cradledBarShape,
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            NavTabItem(
                icon = Icons.Outlined.Home,
                contentDescription = "Home",
                isSelected = selectedTabIndex == 0,
                onClick = { onTabSelected(0) },
            )
            NavTabItem(
                icon = Icons.Outlined.ChatBubbleOutline,
                contentDescription = "Messages",
                isSelected = selectedTabIndex == 1,
                onClick = { onTabSelected(1) },
            )

            // Match spacer width to the cutout diameter so icons stay evenly spaced
            Spacer(modifier = Modifier.width(cutoutRadius * 2))

            NavTabItem(
                icon = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                isSelected = selectedTabIndex == 2,
                onClick = { onTabSelected(2) },
            )
            NavTabItem(
                icon = Icons.Outlined.PersonOutline,
                contentDescription = "Profile",
                isSelected = selectedTabIndex == 3,
                onClick = { onTabSelected(3) },
            )
        }

        // Center Sage Green FAB
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(fabSize)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.secondary,
                    spotColor = MaterialTheme.colorScheme.secondary,
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary)
                .clickable { onCenterAddClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Create New Entry",
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun NavTabItem(
    icon: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.background
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            },
            modifier = Modifier.size(22.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SafeTalkBottomNavBarPreview() {
    SafeTalkAppTheme {
        var selectedNavTab by remember { mutableIntStateOf(0) }
        SafeTalkBottomNavBar(
            selectedTabIndex = selectedNavTab,
            onTabSelected = { selectedNavTab = it },
            onCenterAddClick = {},
        )
    }
}