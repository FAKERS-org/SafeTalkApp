package com.fakers.safetalkapp.feature.home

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.home.components.DashboardFeatureCard
import com.fakers.safetalkapp.feature.home.components.HomeArticleCard
import com.fakers.safetalkapp.feature.home.components.HomeTopHeader
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: HomeViewModel.UiState = HomeViewModel.UiState(
        userName = "Tina",
        dateText = "Fri, 18 Jan 2026",
        unreadNotificationsCount = 8,
        articles = InMemoryArticleRepository.seedArticles().take(2).map { it.toSummaryItem() },
    ),
    onSearchQueryChange: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onDashboardFeatureClick: (String) -> Unit = {},
    onSeeAllArticlesClick: () -> Unit = {},
    onArticleClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val maxCollapsePx = with(density) { 105.dp.toPx() }
    var collapseOffsetPx by remember { mutableFloatStateOf(0f) }

    val collapseProgress by remember {
        derivedStateOf { (collapseOffsetPx / maxCollapsePx).coerceIn(0f, 1f) }
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < 0f && collapseOffsetPx < maxCollapsePx) {
                    val previous = collapseOffsetPx
                    collapseOffsetPx = (collapseOffsetPx - delta).coerceIn(0f, maxCollapsePx)
                    return Offset(0f, -(collapseOffsetPx - previous))
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = available.y
                if (delta > 0f && collapseOffsetPx > 0f) {
                    val previous = collapseOffsetPx
                    collapseOffsetPx = (collapseOffsetPx - delta).coerceIn(0f, maxCollapsePx)
                    return Offset(0f, -(collapseOffsetPx - previous))
                }
                return Offset.Zero
            }
        }
    }

    val semanticColors = SafeTalkAppTheme.semanticColors

    // Mindful Dashboard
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

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // Sticky Collapsing White Curved Top Header Card
            HomeTopHeader(
                userName = uiState.userName,
                dateText = uiState.dateText,
                unreadCount = uiState.unreadNotificationsCount,
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onNotificationClick = onNotificationClick,
                collapseProgress = collapseProgress,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = innerPadding.calculateTopPadding(),
                )
        ) {
            Spacer(modifier = Modifier.height(22.dp))

            // Mindful Dashboard Section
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

                val visibleFeatures = if (uiState.searchQuery.isBlank()) {
                    dashboardFeatures
                } else {
                    dashboardFeatures.filter {
                        it.title.contains(uiState.searchQuery, ignoreCase = true)
                    }
                }

                visibleFeatures.forEach { feature ->
                    DashboardFeatureCard(
                        item = feature,
                        onClick = { onDashboardFeatureClick(feature.id) },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mindful Articles Section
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

            if (uiState.articles.isEmpty()) {
                Text(
                    text = "No matching articles found.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(uiState.articles, key = { it.id }) { article ->
                        HomeArticleCard(
                            article = article,
                            onClick = { onArticleClick(article.id) },
                        )
                    }
                }
            }

            // Clear the floating SafeTalkBottomNavBar and system navigation bar
            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(112.dp),
            )
        }
    }
}

@Preview(
    showBackground = true,
    heightDp = 900
)
@Composable
fun HomeScreenPreview() {
    SafeTalkAppTheme {
        HomeScreen()
    }
}