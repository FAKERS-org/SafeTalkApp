package com.fakers.safetalkapp.feature.community

import android.content.Intent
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.community.components.CommunityPostCard

@Composable
fun SupportGroupBrowseScreen(
    uiState: SupportGroupBrowseViewModel.UiState = SupportGroupBrowseViewModel.UiState(
        userName = "Shinomiya Kaguya",
        totalPostsCount = 25,
        posts = InMemoryCommunityPostRepository.seedSupportPosts().filter { it.id.startsWith("support_") },
    ),
    onCategorySelected: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onCommunityFeedClick: () -> Unit = {},
    onNewPostClick: () -> Unit = {},
    onLikeToggle: (String) -> Unit = {},
    onPostClick: (CommunityPostUiModel) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = SafeTalkAppTheme.semanticColors
    val colorScheme = MaterialTheme.colorScheme

    val categories = remember(semantic) {

        listOf(
            Triple("Trending", semantic.green.container, semantic.green.main),
            Triple("Stress", semantic.orange.container, semantic.orange.main),
            Triple("Anxiety",  colorScheme.background, colorScheme.onBackground),
            Triple("Suicide", semantic.purple.container, semantic.purple.main),
            Triple("Affirmations", semantic.yellow.container, semantic.yellow.main),
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        // 1. Dark Espresso Rounded Header (`primary`)
        item {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 14.dp, end = 20.dp, top = 8.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)), CircleShape)
                            .clip(CircleShape)
                            .clickable { onBackClick() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // User Avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB39D91)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.userName.take(1).uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.userName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${uiState.totalPostsCount} Total Posts",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "VERIFIED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .border(
                                        BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                        CircleShape,
                                    )
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }

                    // Circular Bell Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)), CircleShape)
                            .clip(CircleShape)
                            .clickable { onNotificationClick() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // 2. "Browse By" Category Filter Chips
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 20.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Browse By",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(semantic.green.container)
                                .clickable { onCommunityFeedClick() }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Groups,
                                contentDescription = null,
                                tint = semantic.forestGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Community",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = semantic.forestGreen,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onNewPostClick() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create Community Post",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(categories) { (label, bgColor, textColor) ->
                        val isSelected = uiState.selectedCategory == label
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(bgColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.5.dp, textColor, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onCategorySelected(label) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // 3. Community posts
        items(uiState.posts, key = { it.id }) { post ->
            CommunityPostCard(
                post = post,
                onLikeClick = { onLikeToggle(post.id) },
                onCommentClick = { onPostClick(post) },
                onShareClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${post.authorName} on SafeTalk: ${post.bodyText}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                },
                onPostClick = { onPostClick(post) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SupportGroupBrowseScreenPreview() {
    SafeTalkAppTheme {
        SupportGroupBrowseScreen()
    }
}