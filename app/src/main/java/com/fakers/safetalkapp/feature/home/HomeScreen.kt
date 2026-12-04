package com.fakers.safetalkapp.feature.home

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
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
fun HomeScreen(
    userName: String = "Somnang",
    dateText: String = "Tue, 25 Jan 2025",
    unreadNotificationsCount: Int = 8,
    onNotificationClick: () -> Unit = {},
    onDashboardFeatureClick: (String) -> Unit = {},
    onSeeAllArticlesClick: () -> Unit = {},
    onArticleClick: (String) -> Unit = {},
    onCenterAddClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedNavTab by remember { mutableIntStateOf(0) }

    val semanticColors = SafeTalkAppTheme.semanticColors

    // 4 Mindful Dashboard items powered by SafeTalkAppTheme.semanticColors
    val dashboardFeatures = remember(semanticColors) {
        listOf(
            DashboardFeatureItem(
                id = "anonymous_sharing",
                title = "Anonymous Sharing",
                icon = Icons.Outlined.Schedule,
                colorPair = semanticColors.green,
            ),
            DashboardFeatureItem(
                id = "active_listening",
                title = "Active Listening",
                icon = Icons.Outlined.AutoAwesome,
                colorPair = semanticColors.purple,
            ),
            DashboardFeatureItem(
                id = "support_groups",
                title = "Support Groups",
                icon = Icons.Outlined.GroupAdd,
                colorPair = semanticColors.orange,
            ),
            DashboardFeatureItem(
                id = "resource_library",
                title = "Resource Library",
                icon = Icons.Outlined.Lightbulb,
                colorPair = semanticColors.yellow,
            ),
        )
    }

    val sampleArticles = remember {
        listOf(
            MindfulArticleItem(
                id = "1",
                category = "MENTAL HEALTH",
                title = "Small Steps to Better Mental Health",
                likesCount = "987 LIKES",
                viewsCount = "5K VIEWS",
            ),
            MindfulArticleItem(
                id = "2",
                category = "MENTAL HEALTH",
                title = "The Importance of Daily Well-Being",
                likesCount = "1515 LIKES",
                viewsCount = "8.2K VIEWS",
            ),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background, // Warm cream canvas
        bottomBar = {
            SafeTalkBottomNavBar(
                selectedTabIndex = selectedNavTab,
                onTabSelected = { selectedNavTab = it },
                onCenterAddClick = onCenterAddClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = innerPadding.calculateBottomPadding() + 12.dp),
        ) {
            // 1. White Curved Top Header Card
            HomeTopHeader(
                userName = userName,
                dateText = dateText,
                unreadCount = unreadNotificationsCount,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onNotificationClick = onNotificationClick,
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 2. "Mindful Dashboard" Section
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Mindful Dashboard",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Dashboard Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                dashboardFeatures.forEach { feature ->
                    DashboardFeatureCard(
                        item = feature,
                        onClick = { onDashboardFeatureClick(feature.id) },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. "Mindful Articles" Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Mindful Articles",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "See All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.clickable { onSeeAllArticlesClick() },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(sampleArticles, key = { it.id }) { article ->
                    MindfulArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    userName: String,
    dateText: String,
    unreadCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNotificationClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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

                // Circular Bell Button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                            ),
                            shape = CircleShape,
                        )
                        .clip(CircleShape)
                        .clickable { onNotificationClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-8).dp, y = 8.dp)
                                .size(15.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.tertiary,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unreadCount.toString(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Middle Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // TODO: Replace with Image(painter = painterResource(R.drawable.your_avatar), ...)
                Box(
                    modifier = Modifier
                        .size(56.dp)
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
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Hi, $userName!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Row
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

@Composable
private fun DashboardFeatureCard(
    item: DashboardFeatureItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Soft pastel square icon badge (`container` + `main`)
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(
                    color = item.colorPair.container,
                    shape = RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.colorPair.main,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = item.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun MindfulArticleCard(
    article: MindfulArticleItem,
    onClick: () -> Unit,
) {
    val greenPair = SafeTalkAppTheme.semanticColors.green
    val primaryBrown = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .width(210.dp)
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(16.dp),
    ) {
        // Circular Profile Silhouette Illustration matching mockup
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(greenPair.container),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(56.dp)) {
                val w = size.width
                val h = size.height
                // Neck / Collar
                drawRect(
                    color = primaryBrown,
                    topLeft = Offset(w * 0.42f, h * 0.72f),
                    size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.28f),
                )
                // Head silhouette facing left
                val headPath = Path().apply {
                    moveTo(w * 0.45f, h * 0.22f)
                    cubicTo(w * 0.72f, h * 0.22f, w * 0.80f, h * 0.48f, w * 0.74f, h * 0.72f)
                    lineTo(w * 0.34f, h * 0.72f)
                    lineTo(w * 0.34f, h * 0.56f)
                    lineTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.34f, h * 0.40f)
                    cubicTo(w * 0.34f, h * 0.28f, w * 0.38f, h * 0.22f, w * 0.45f, h * 0.22f)
                    close()
                }
                drawPath(path = headPath, color = greenPair.main)
                drawCircle(
                    color = primaryBrown,
                    radius = 2.dp.toPx(),
                    center = Offset(w * 0.44f, h * 0.44f),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category Pill Tag ("MENTAL HEALTH")
        Text(
            text = article.category,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.background,
                    shape = CircleShape,
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Article Title
        Text(
            text = article.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 19.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Stats Row (Likes + Views)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.likesCount,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.viewsCount,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 880)
@Composable
fun HomeScreenPreview() {
    SafeTalkAppTheme {
        HomeScreen()
    }
}