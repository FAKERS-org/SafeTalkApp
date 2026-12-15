package com.fakers.safetalkapp.feature.notifications

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.core.ui.components.SafeTalkBottomNavBar

@Composable
fun NotificationsScreen(
    selectedNavTab: Int = 2,
    onNavTabSelected: (Int) -> Unit = {},
    onCenterAddClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onNotificationClick: (CircleNotificationItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    var selectedFilter by remember { mutableStateOf(NotificationFilter.ALL) }

    val notifications = remember {
        mutableStateListOf(
            CircleNotificationItem(
                id = "1",
                actorName = "Erika and 12 others",
                message = "liked your post.",
                timeAgo = "2 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.ALL,
                actionType = NotificationActionType.POST_THUMBNAIL,
                isUnread = true,
            ),
            CircleNotificationItem(
                id = "2",
                actorName = "ufo67",
                message = "commented: \"This is so us!\"",
                timeAgo = "18 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.MENTIONS,
                actionType = NotificationActionType.UNREAD_DOT,
                isUnread = true,
            ),
            CircleNotificationItem(
                id = "3",
                actorName = "newS",
                message = "started following you.",
                timeAgo = "42 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.REQUESTS,
                actionType = NotificationActionType.FOLLOW_BUTTON,
                isUnread = true,
                isFollowing = false,
            ),
            CircleNotificationItem(
                id = "4",
                actorName = "zara",
                message = "mentioned you in a comment.",
                timeAgo = "Yesterday · 4:32 PM",
                section = NotificationSection.YESTERDAY,
                category = NotificationFilter.MENTIONS,
                actionType = NotificationActionType.POST_THUMBNAIL,
                isUnread = false,
            ),
            CircleNotificationItem(
                id = "5",
                actorName = "Erika",
                message = "reacted to your story.",
                timeAgo = "Yesterday · 11:08 AM",
                section = NotificationSection.YESTERDAY,
                category = NotificationFilter.ALL,
                actionType = NotificationActionType.NONE,
                isUnread = false,
            ),
        )
    }

    val unreadCount = notifications.count { it.isUnread }

    val filteredItems = remember(selectedFilter, notifications.toList()) {
        when (selectedFilter) {
            NotificationFilter.ALL -> notifications.toList()
            NotificationFilter.MENTIONS -> notifications.filter { it.category == NotificationFilter.MENTIONS }
            NotificationFilter.REQUESTS -> notifications.filter { it.category == NotificationFilter.REQUESTS }
        }
    }

    val todayItems = filteredItems.filter { it.section == NotificationSection.TODAY }
    val yesterdayItems = filteredItems.filter { it.section == NotificationSection.YESTERDAY }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            SafeTalkBottomNavBar(
                selectedTabIndex = selectedNavTab,
                onTabSelected = onNavTabSelected,
                onCenterAddClick = onCenterAddClick,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 18.dp,
                end = 18.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Top Header ("YOUR CIRCLE" + "Notifications" + Settings icon)
            item {
                NotificationsHeader(onSettingsClick = onSettingsClick)
            }

            // 2. Filter Chips Row ("All activity 3", "Mentions", "Requests")
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    NotificationFilter.entries.forEach { filter ->
                        val isSelected = selectedFilter == filter
                        val chipLabel = if (filter == NotificationFilter.ALL && unreadCount > 0) {
                            "${filter.label}  $unreadCount"
                        } else {
                            filter.label
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) semanticColors.forestGreen
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        semanticColors.forestGreen
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
                                    },
                                    shape = CircleShape,
                                )
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = chipLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // 3. "Today" Section Header + "Mark all as read"
            if (todayItems.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Today",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Text(
                            text = "Mark all as read",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = semanticColors.forestGreen,
                            modifier = Modifier.clickable {
                                for (i in notifications.indices) {
                                    if (notifications[i].isUnread) {
                                        notifications[i] = notifications[i].copy(isUnread = false)
                                    }
                                }
                            },
                        )
                    }
                }

                items(todayItems, key = { it.id }) { item ->
                    NotificationActivityCard(
                        item = item,
                        onClick = {
                            val idx = notifications.indexOfFirst { it.id == item.id }
                            if (idx != -1 && notifications[idx].isUnread) {
                                notifications[idx] = notifications[idx].copy(isUnread = false)
                            }
                            onNotificationClick(item)
                        },
                        onFollowToggle = {
                            val idx = notifications.indexOfFirst { it.id == item.id }
                            if (idx != -1) {
                                notifications[idx] = notifications[idx].copy(
                                    isFollowing = !notifications[idx].isFollowing,
                                    isUnread = false,
                                )
                            }
                        },
                    )
                }
            }

            // 4. "Yesterday" Section Header + Cards
            if (yesterdayItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Yesterday",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    )
                }

                items(yesterdayItems, key = { it.id }) { item ->
                    NotificationActivityCard(
                        item = item,
                        onClick = { onNotificationClick(item) },
                        onFollowToggle = {},
                    )
                }
            }

            // 5. Yellow "Your circle is growing +8" Summary Card + Footer Note
            item {
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = semanticColors.yellow.container,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = semanticColors.yellow.main.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Your circle is growing",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "8 new connections this week",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Text(
                            text = "+8",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB8861B),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = semanticColors.forestGreen,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "A little love from your people.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsHeader(onSettingsClick: () -> Unit) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "YOUR CIRCLE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = semanticColors.forestGreen,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Notifications",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(semanticColors.green.container)
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Notification Settings",
                tint = semanticColors.forestGreen,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun NotificationActivityCard(
    item: CircleNotificationItem,
    onClick: () -> Unit,
    onFollowToggle: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    val cardBackground = if (item.isUnread) {
        semanticColors.green.container
    } else {
        MaterialTheme.colorScheme.surface
    }

    val cardBorder = if (item.isUnread) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    } else {
        null
    }

    Surface(
        color = cardBackground,
        shape = RoundedCornerShape(20.dp),
        border = cardBorder,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // User Avatar Placeholder
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(semanticColors.orange.container),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.actorName.take(1).uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Bold actor name + message + timestamp
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(item.actorName)
                        }
                        append(" ")
                        append(item.message)
                    },
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.timeAgo,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Trailing Action Element
            when (item.actionType) {
                NotificationActionType.POST_THUMBNAIL -> {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Post",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                NotificationActionType.UNREAD_DOT -> {
                    if (item.isUnread) {
                        Box(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(semanticColors.forestGreen)
                        )
                    }
                }

                NotificationActionType.FOLLOW_BUTTON -> {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (item.isFollowing) MaterialTheme.colorScheme.surface
                                else semanticColors.forestGreen
                            )
                            .border(
                                width = 1.dp,
                                color = semanticColors.forestGreen,
                                shape = CircleShape,
                            )
                            .clickable { onFollowToggle() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (item.isFollowing) "Following" else "Follow",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.isFollowing) semanticColors.forestGreen else Color.White,
                        )
                    }
                }

                NotificationActionType.NONE -> Unit
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 860)
@Composable
fun NotificationsScreenPreview() {
    SafeTalkAppTheme {
        NotificationsScreen()
    }
}