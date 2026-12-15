package com.fakers.safetalkapp.feature.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.components.SafeTalkBottomNavBar

@Composable
fun FeedScreen(
    dateText: String = "Tue, 10 November 2026",
    modifier: Modifier = Modifier,
    selectedNavTab: Int = 0,
    onNavTabSelected: (Int) -> Unit = {},
    onCenterAddClick: () -> Unit = {},
    onStoryClick: (StoryItem) -> Unit = {},
    onCommentClick: (FeedPostItem) -> Unit = {},
    onShareClick: (FeedPostItem) -> Unit = {},
) {
    val stories = remember {
        listOf(
            StoryItem(id = "me", username = "My Story", isCurrentUser = true, hasUnseenStory = false, avatarInitial = "E"),
            StoryItem(id = "1", username = "Erika", hasUnseenStory = true),
            StoryItem(id = "2", username = "ufo67", hasUnseenStory = true),
            StoryItem(id = "3", username = "newS", hasUnseenStory = true),
            StoryItem(id = "4", username = "zara", hasUnseenStory = true),
        )
    }

    val posts = remember {
        mutableStateListOf(
            FeedPostItem(
                id = "post_1",
                authorName = "Erika",
                moodTag = "Just vent",
                timestamp = "2h ago | Mon, 10 Nov 2026",
                caption = "Sometimes, I wish we have reset button..",
                likesCount = "1.5K",
                commentsCount = "109",
                repostsCount = "178",
                sharesCount = "22",
                photoCount = 4,
            ),
            FeedPostItem(
                id = "post_2",
                authorName = "ufo67",
                moodTag = "Grateful",
                timestamp = "4h ago | Mon, 10 Nov 2026",
                caption = "Taking a slow walk outside really cleared my head today. Small steps count.",
                likesCount = "842",
                commentsCount = "46",
                repostsCount = "64",
                sharesCount = "11",
                photoCount = 1,
            ),
        )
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
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Top "Safetalk" Brand Header + Date
            item {
                FeedHeader(dateText = dateText)
            }

            // 2. Horizontal Stories Strip Card
            item {
                StoriesBarCard(
                    stories = stories,
                    onStoryClick = onStoryClick,
                )
            }

            // 3. Feed Post Cards
            items(posts, key = { it.id }) { post ->
                FeedPostCard(
                    post = post,
                    onLikeToggle = {
                        val index = posts.indexOfFirst { it.id == post.id }
                        if (index != -1) {
                            posts[index] = post.copy(isLiked = !post.isLiked)
                        }
                    },
                    onBookmarkToggle = {
                        val index = posts.indexOfFirst { it.id == post.id }
                        if (index != -1) {
                            posts[index] = post.copy(isBookmarked = !post.isBookmarked)
                        }
                    },
                    onCommentClick = { onCommentClick(post) },
                    onShareClick = { onShareClick(post) },
                )
            }
        }
    }
}

@Composable
private fun FeedHeader(dateText: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    ) {
        Text(
            text = "Safetalk",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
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
}

@Composable
private fun StoriesBarCard(
    stories: List<StoryItem>,
    onStoryClick: (StoryItem) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(stories, key = { it.id }) { story ->
                StoryAvatarItem(
                    story = story,
                    onClick = { onStoryClick(story) },
                )
            }
        }
    }
}

@Composable
private fun StoryAvatarItem(
    story: StoryItem,
    onClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    val ringBrush = if (story.hasUnseenStory) {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.secondary,
                semanticColors.orange.main,
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
            )
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clickable { onClick() },
    ) {
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Outer gradient story ring
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(semanticColors.green.container),
                contentAlignment = Alignment.Center,
            ) {
                // Replace with AsyncImage / Image once user avatars are wired up
                Text(
                    text = story.avatarInitial,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // '+' badge on "My Story"
            if (story.isCurrentUser) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(2.dp)
                        .background(MaterialTheme.colorScheme.secondary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Story",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = story.username,
            fontSize = 11.sp,
            fontWeight = if (story.isCurrentUser) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FeedPostCard(
    post: FeedPostItem,
    onLikeToggle: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    var currentPhotoIndex by remember { mutableIntStateOf(0) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            // 1. Author Row + Mood Pill ("Just vent") + Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(semanticColors.orange.container),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = post.authorName.take(1).uppercase(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Mood Tag Pill ("Just vent")
                        Text(
                            text = post.moodTag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = semanticColors.forestGreen,
                            modifier = Modifier
                                .background(
                                    color = semanticColors.softSageBubble,
                                    shape = CircleShape,
                                )
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = post.timestamp,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }

                IconButton(
                    onClick = {},
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Post Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Post Caption
            Text(
                text = post.caption,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Rounded Photo Container and Carousel Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(semanticColors.green.container),
                contentAlignment = Alignment.Center,
            ) {
                // Placeholder cozy illustration
                CozyPostPlaceholderArt(
                    primaryColor = MaterialTheme.colorScheme.primary,
                    accentColor = MaterialTheme.colorScheme.secondary,
                )

                // Next photo arrow button (shown when post has multiple photos)
                if (post.photoCount > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(30.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)), CircleShape)
                            .clickable {
                                currentPhotoIndex = (currentPhotoIndex + 1) % post.photoCount
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Photo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    // Bottom carousel dots
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        repeat(post.photoCount) { index ->
                            Box(
                                modifier = Modifier
                                    .size(if (index == currentPhotoIndex) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == currentPhotoIndex) Color.White
                                        else Color.White.copy(alpha = 0.5f)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Engagement Action Row (Likes, Comments, Reposts, Shares, Bookmark)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PostStatAction(
                    icon = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    count = post.likesCount,
                    tint = if (post.isLiked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                    onClick = onLikeToggle,
                )

                Spacer(modifier = Modifier.width(14.dp))

                PostStatAction(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    count = post.commentsCount,
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onCommentClick,
                )

                Spacer(modifier = Modifier.width(14.dp))

                PostStatAction(
                    icon = Icons.Outlined.Repeat,
                    count = post.repostsCount,
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {},
                )

                Spacer(modifier = Modifier.width(14.dp))

                PostStatAction(
                    icon = Icons.AutoMirrored.Outlined.Send,
                    count = post.sharesCount,
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onShareClick,
                )

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Bookmark Post",
                    tint = if (post.isBookmarked) semanticColors.forestGreen else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onBookmarkToggle() },
                )
            }
        }
    }
}

@Composable
private fun PostStatAction(
    icon: ImageVector,
    count: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onClick() },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = count,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CozyPostPlaceholderArt(
    primaryColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Soft rolling hill background
        val hillPath = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.35f, h * 0.55f, w * 0.7f, h * 0.70f)
            quadraticTo(w * 0.88f, h * 0.78f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = hillPath, color = accentColor.copy(alpha = 0.35f))
        drawCircle(
            color = primaryColor.copy(alpha = 0.14f),
            radius = w * 0.14f,
            center = Offset(w * 0.72f, h * 0.28f),
        )
    }
}

@Preview(showBackground = true, heightDp = 860)
@Composable
fun FeedScreenPreview() {
    SafeTalkAppTheme {
        FeedScreen()
    }
}