package com.fakers.safetalkapp.feature.community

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.community.components.CommunityPostCard
import com.fakers.safetalkapp.feature.community.components.CommunityPostUiModel

@Composable
fun SupportGroupBrowseScreen(
    userName: String = "Shinomiya Kaguya",
    totalPostsCount: Int = 25,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semantic = SafeTalkAppTheme.semanticColors
    val colorScheme = MaterialTheme.colorScheme
    var selectedCategory by remember { mutableStateOf("Trending") }

    val categories = remember(semantic) {

        listOf(
            Triple("Trending", semantic.green.container, semantic.green.main),
            Triple("Stress", semantic.orange.container, semantic.orange.main),
            Triple("Anxiety",  colorScheme.background, colorScheme.onBackground),
            Triple("Suicide", semantic.purple.container, semantic.purple.main),
            Triple("Affirmations", semantic.yellow.container, semantic.yellow.main),
        )
    }

    val posts = remember {
        listOf(
            CommunityPostUiModel(
                id = "1",
                authorName = "User",
                timeAgo = "1m ago",
                bodyText = "Everyday I thank god that I'm alive. Super Duper grateful for Doc F.",
                hashtags = listOf("#gratefulness", "#SafeTalkrocks"),
                hasMediaGallery = true,
                extraPhotoCount = 4,
                likesCount = 45,
                commentsCount = 5,
            ),
            CommunityPostUiModel(
                id = "2",
                authorName = "Swifty Taylor",
                timeAgo = "3m ago",
                bodyText = "I feel ABSOLUTELY HUMBLED because of Dr Dalin. She is an amazing doctor, better than Dr. Lorng!",
                hashtags = listOf("#lorngsux", "#gratefulness", "#SafeTalkrocks"),
                likesCount = 31,
                commentsCount = 8,
            ),
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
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
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // User Avatar
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB39D91)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = userName.take(1),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$totalPostsCount Total Posts",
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
                    Icon(
                        imageVector = Icons.Outlined.FilterList,
                        contentDescription = "Filter",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(categories) { (label, bgColor, textColor) ->
                        val isSelected = selectedCategory == label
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
                                .clickable { selectedCategory = label }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // 3. Posts Feed
        items(posts, key = { it.id }) { post ->
            CommunityPostCard(post = post)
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