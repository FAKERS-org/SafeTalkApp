package com.fakers.safetalkapp.feature.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.community.components.CommunityPostCard
import com.fakers.safetalkapp.feature.community.components.CommunityPostUiModel

@Composable
fun CommunityFeedScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val samplePosts = remember {
        listOf(
            CommunityPostUiModel(
                id = "1",
                authorName = "User",
                timeAgo = "1m ago",
                bodyText = "Everyday I thank god that I'm alive. Super Duper grateful for Safe Talk.",
                hashtags = listOf("#gratefulness", "#SafeTalkrocks"),
                hasMediaGallery = true,
                extraPhotoCount = 4,
                likesCount = 45,
                commentsCount = 5,
            ),
            CommunityPostUiModel(
                id = "2",
                authorName = "Swifty Taylor",
                timeAgo = "42m ago",
                bodyText = "I feel ABSOLUTELY HUMBLED because of Dr Freud. He is an amazing doctor, better than Dr. Lector!",
                hashtags = listOf("#lectorsux", "#gratefulness"),
                likesCount = 19,
                commentsCount = 3,
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondary), // Sage green header
    ) {
        // 1. Sage Green Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // White-outlined circular back button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)), CircleShape)
                    .clip(CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawArc(
                        color = Color.White,
                        startAngle = 115f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.28f, size.height * 0.1f),
                        size = Size(size.width * 0.6f, size.height * 0.8f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Safe Talk Community",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubble,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "5.2K Total Members",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "78K Total Posts",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // 2. White Bottom Sheet Feed
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Subtle Drag Handle Pill
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(4.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                                shape = CircleShape,
                            )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(samplePosts, key = { it.id }) { post ->
                    CommunityPostCard(post = post)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CommunityFeedScreenPreview() {
    SafeTalkAppTheme {
        CommunityFeedScreen(onBackClick = {})
    }
}