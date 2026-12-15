package com.fakers.safetalkapp.feature.chat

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.components.SafeTalkBottomNavBar

@Composable
fun ChatListScreen(
    selectedNavTab: Int = 1,
    onNavTabSelected: (Int) -> Unit = {},
    onCenterAddClick: () -> Unit = {},
    onNewMessageClick: () -> Unit = {},
    onRequestsClick: () -> Unit = {},
    onThreadClick: (ChatThreadItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    var searchQuery by remember { mutableStateOf("") }

    val activeFriends = remember {
        listOf(
            ActiveFriendItem(id = "1", name = "Erika", isOnline = true),
            ActiveFriendItem(id = "2", name = "ufo67", isOnline = true),
            ActiveFriendItem(id = "3", name = "newS", isOnline = true),
            ActiveFriendItem(id = "4", name = "zara", isOnline = true),
            ActiveFriendItem(id = "5", name = "You", isOnline = false),
        )
    }

    val threads = remember {
        listOf(
            ChatThreadItem(
                id = "1",
                name = "Erika",
                lastMessage = "You: That face! 💚",
                timeLabel = "9:35",
                unreadCount = 0,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "2",
                name = "ufo67",
                lastMessage = "Did you see the post I sent?",
                timeLabel = "12m",
                unreadCount = 1,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "3",
                name = "newS",
                lastMessage = "That made my whole day.",
                timeLabel = "1h",
                unreadCount = 0,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "4",
                name = "zara",
                lastMessage = "You: Definitely joining next time!",
                timeLabel = "2h",
                unreadCount = 0,
                isOnline = false,
            ),
            ChatThreadItem(
                id = "5",
                name = "Cat people",
                lastMessage = "Erika: This is our kind of chaos.",
                timeLabel = "Yesterday",
                unreadCount = 0,
                isOnline = false,
            ),
        )
    }

    val filteredThreads = remember(searchQuery, threads) {
        if (searchQuery.isBlank()) threads
        else threads.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.lastMessage.contains(searchQuery, ignoreCase = true)
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Header ("STAY CLOSE" + "Chats" + Compose Button)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "STAY CLOSE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = semanticColors.forestGreen,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Chats",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(semanticColors.softSageBubble)
                            .clickable { onNewMessageClick() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "New Chat",
                            tint = semanticColors.forestGreen,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            // 2. White Pill Search Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(semanticColors.forestGreen),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search your conversations",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3. Active Friends Horizontal Strip
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(activeFriends, key = { it.id }) { friend ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(56.dp),
                        ) {
                            Box(modifier = Modifier.size(52.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(semanticColors.green.container)
                                        .border(
                                            width = 1.5.dp,
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = friend.name.take(1).uppercase(),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                if (friend.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(13.dp)
                                            .background(MaterialTheme.colorScheme.background, CircleShape)
                                            .padding(2.dp)
                                            .background(semanticColors.forestGreen, CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = friend.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 4. "Messages" + "Requests (2)" Subheader
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Messages",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Requests (2)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = semanticColors.forestGreen,
                        modifier = Modifier.clickable { onRequestsClick() },
                    )
                }
            }

            // 5. Conversation Thread Rows
            items(filteredThreads, key = { it.id }) { thread ->
                ChatThreadRow(
                    thread = thread,
                    onClick = { onThreadClick(thread) },
                )
            }
        }
    }
}

@Composable
private fun ChatThreadRow(
    thread: ChatThreadItem,
    onClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Avatar + Online Dot
        Box(modifier = Modifier.size(50.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(semanticColors.orange.container),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = thread.name.take(1).uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (thread.isOnline) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(12.dp)
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .padding(2.dp)
                        .background(semanticColors.forestGreen, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name & Last Message
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = thread.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = thread.lastMessage,
                fontSize = 13.sp,
                fontWeight = if (thread.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                color = if (thread.unreadCount > 0) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Timestamp + Unread Pill
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = thread.timeLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(5.dp))

            if (thread.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(semanticColors.forestGreen),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = thread.unreadCount.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 860)
@Composable
fun ChatListScreenPreview() {
    SafeTalkAppTheme {
        ChatListScreen()
    }
}