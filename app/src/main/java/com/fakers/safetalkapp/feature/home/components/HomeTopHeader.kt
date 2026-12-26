package com.fakers.safetalkapp.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import kotlin.math.roundToInt

@Composable
fun HomeTopHeader(
    userName: String,
    dateText: String,
    unreadCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNotificationClick: () -> Unit,
    collapseProgress: Float = 0f,
) {
    val progress = collapseProgress.coerceIn(0f, 1f)
    val contentAlpha = (1f - progress * 1.4f).coerceIn(0f, 1f)

    // Smoothly interpolate sizes and corners between expanded and pinned states
    val avatarSize = lerp(56.dp, 38.dp, progress)
    val greetingFontSize = lerp(26f, 18f, progress).sp
    val avatarFontSize = lerp(22f, 15f, progress).sp
    val cornerRadius = lerp(32.dp, 22.dp, progress)
    val topPadding = lerp(4.dp, 2.dp, progress)
    val bottomPadding = lerp(14.dp, 10.dp, progress)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
        shadowElevation = lerp(2.dp, 6.dp, progress),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = topPadding,
                    bottom = bottomPadding,
                ),
        ) {
            // Top Pinned Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier,
                    contentAlignment = Alignment.CenterStart,
                ) {
                    // Date Row
                    if (progress < 0.7f) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.graphicsLayer { alpha = contentAlpha },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dateText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Sticky Compact Profile Avatar + Name (fades in next to Notification Bell on scroll)
                    if (progress > 0.3f) {
                        val pinnedAlpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.graphicsLayer { alpha = pinnedAlpha },
                        ) {
                            AvatarCircle(
                                userName = userName,
                                size = avatarSize,
                                fontSize = avatarFontSize,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Hi, $userName!",
                                fontSize = greetingFontSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Circular Bell Button & Unread Badge
                NotificationBellButton(
                    unreadCount = unreadCount,
                    onClick = onNotificationClick,
                )
            }

            // Collapsible Middle & Bottom Section
            if (progress < 1f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = contentAlpha }
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val collapsedHeight = (placeable.height * (1f - progress)).roundToInt()
                            layout(placeable.width, collapsedHeight) {
                                placeable.placeRelative(0, 0)
                            }
                        },
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Middle Row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(
                            userName = userName,
                            size = 56.dp,
                            fontSize = 22.sp,
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = "Hi, $userName!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Search Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.background,
                                shape = CircleShape,
                            )
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search anything...",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )

                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarCircle(
    userName: String,
    size: Dp,
    fontSize: TextUnit,
) {
    // TODO: Replace with Image(painter = painterResource(R.drawable.your_avatar), ...)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SafeTalkAppTheme.semanticColors.green.container)
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = userName.take(1).uppercase(),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BadgedBox(
            badge = {
                if (unreadCount > 0) {
                    Badge (
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ) {
                        Text(
                            text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        )
                    }
                }
            },
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}